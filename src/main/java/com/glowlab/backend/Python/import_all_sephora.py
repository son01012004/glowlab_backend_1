import pandas as pd
import uuid
import glob
import os

# ================= CẤU HÌNH =================
PRODUCT_FILE = 'product_info.csv'
REVIEW_FILES_PATTERN = 'reviews_*.csv'
OUTPUT_SQL = 'insert_sephora_sample.sql' # Đổi tên file cho đỡ nhầm

# --- CẤU HÌNH GIỚI HẠN DỮ LIỆU ĐỂ TEST LOCAL ---
MAX_PRODUCTS = 300        # Chỉ import 300 sản phẩm đầu tiên
MAX_REVIEWS_PER_PROD = 3  # Tối đa 3 đánh giá cho mỗi sản phẩm
# ============================================

def escape_sql(val):
    if pd.isna(val): return "NULL"
    val_str = str(val).replace("'", "''").replace("%", "%%")
    return f"'{val_str}'"

sql_statements = []
unique_ingredients = set()
csv_id_to_db_uuid = {} 
product_ingredient_map = []
review_count_tracker = {} # Theo dõi số review của từng sản phẩm

print(" 🚀 BẮT ĐẦU QUÁ TRÌNH IMPORT DỮ LIỆU SEPHORA (CHẾ ĐỘ SAMPLING)...")

# 1. TẠO USER ẢO
sephora_user_id = '550e8400-e29b-41d4-a716-446655440000'
print(f" 🤖 Tạo User ảo ID: {sephora_user_id}")
sql_statements.append(f"INSERT INTO users (id, email, password_hash, role, status, created_at) VALUES ('{sephora_user_id}', 'sephora_bot@glowlab.com', 'dummy_hash', 'USER', 'ACTIVE', NOW()) ON CONFLICT (email) DO NOTHING;")

# 2. XỬ LÝ SẢN PHẨM (GIỚI HẠN MAX_PRODUCTS)
if os.path.exists(PRODUCT_FILE):
    print(f" 📦 Đang đọc {PRODUCT_FILE} (Lấy {MAX_PRODUCTS} sản phẩm)...")
    df_prod = pd.read_csv(PRODUCT_FILE)
    
    # CẮT DỮ LIỆU: Chỉ lấy N dòng đầu tiên
    df_prod = df_prod.head(MAX_PRODUCTS)

    for index, row in df_prod.iterrows():
        new_uuid = str(uuid.uuid4())
        old_csv_id = row.get('product_id')
        
        if pd.notna(old_csv_id):
            csv_id_to_db_uuid[str(old_csv_id)] = new_uuid
            review_count_tracker[str(old_csv_id)] = 0 # Khởi tạo đếm review = 0

        name = row.get('product_name', 'No Name')
        brand = row.get('brand_name', 'No Brand')

        try:
            price = float(str(row.get('price_usd', 0)).replace('$','').strip()) * 25000
        except:
            price = 0

        desc = str(row.get('description', ''))[:1000]
        img = row.get('image_url', '')

        # Khởi tạo tồn kho giả lập là 100 để test mua hàng
        sql = f"INSERT INTO products (id, name, brand, price, description, image_url, rating_avg, stock_quantity) VALUES ('{new_uuid}', {escape_sql(name)}, {escape_sql(brand)}, {price}, {escape_sql(desc)}, {escape_sql(img)}, 0, 100);"
        sql_statements.append(sql)

        ing_str = row.get('ingredients', '')
        if pd.notna(ing_str):
            parts = [x.strip() for x in str(ing_str).split(',')]
            for p in parts:
                if 2 < len(p) < 200:
                    unique_ingredients.add(p)
                    product_ingredient_map.append((new_uuid, p))
else:
    print(f" ❌ KHÔNG TÌM THẤY FILE {PRODUCT_FILE}")

# 3. XỬ LÝ TỪ ĐIỂN THÀNH PHẦN
print(f" 🧪 Tìm thấy {len(unique_ingredients)} thành phần. Đang tạo từ điển...")
ing_name_to_id = {}
for ing_name in unique_ingredients:
    ing_id = str(uuid.uuid4())
    ing_name_to_id[ing_name] = ing_id
    sql = f"INSERT INTO ingredient_dictionary (id, name, function_tag, risk_level) VALUES ('{ing_id}', {escape_sql(ing_name)}, 'Unknown', 'Safe') ON CONFLICT (name) DO NOTHING;"
    sql_statements.append(sql)

for p_id, ing_name in product_ingredient_map:
    if ing_name in ing_name_to_id:
        ing_id = ing_name_to_id[ing_name]
        sql_statements.append(f"INSERT INTO product_ingredients (product_id, ingredient_id) VALUES ('{p_id}', '{ing_id}') ON CONFLICT DO NOTHING;")

# 4. XỬ LÝ REVIEWS (GIỚI HẠN MAX_REVIEWS_PER_PROD)
review_files = glob.glob(REVIEW_FILES_PATTERN)
print(f" ⭐ Đang quét file reviews (Tối đa {MAX_REVIEWS_PER_PROD} review/sản phẩm)...")
count_rev = 0

for r_file in review_files:
    print(f"   -> Đang đọc {r_file}...")
    try:
        # Dùng chunksize để tránh tràn RAM khi đọc bằng Python
        for chunk in pd.read_csv(r_file, chunksize=10000):
            for index, row in chunk.iterrows():
                prod_csv_id = str(row.get('product_id'))

                # Chỉ xử lý review nếu sản phẩm đó nằm trong danh sách 300 SP đã chọn
                if prod_csv_id in csv_id_to_db_uuid:
                    # Kiểm tra xem sản phẩm này đã đủ quota review chưa
                    if review_count_tracker[prod_csv_id] >= MAX_REVIEWS_PER_PROD:
                        continue
                    
                    real_uuid = csv_id_to_db_uuid[prod_csv_id]
                    rev_id = str(uuid.uuid4())
                    rating = row.get('rating', 5)

                    raw_text = row.get('review_text', '')
                    skin = row.get('skin_type', '')
                    eye = row.get('eye_color', '')

                    comment = str(raw_text)
                    if pd.notna(skin): comment += f"\n(Da: {skin}"
                    if pd.notna(eye): comment += f", Mắt: {eye})"
                    comment = comment[:1900]

                    sql = f"INSERT INTO reviews (id, user_id, product_id, rating, comment, created_at) VALUES ('{rev_id}', '{sephora_user_id}', '{real_uuid}', {rating}, {escape_sql(comment)}, NOW());"
                    sql_statements.append(sql)
                    
                    review_count_tracker[prod_csv_id] += 1
                    count_rev += 1
    except Exception as e:
        print(f" ⚠️ Lỗi file {r_file}: {e}")

# 5. GHI FILE
print(f" 💾 Đang ghi {len(sql_statements)} câu lệnh ra {OUTPUT_SQL}...")
with open(OUTPUT_SQL, 'w', encoding='utf-8') as f:
    f.write('\n'.join(sql_statements))

print(f" 🎉 HOÀN TẤT! Đã xử lý {count_rev} reviews cho {MAX_PRODUCTS} sản phẩm.")