# 📊 PHÂN TÍCH CHI TIẾT DỰ ÁN GLOWLAB

## 🎯 TỔNG QUAN DỰ ÁN

**GLOWLAB** là một hệ thống thương mại điện tử tiên tiến chuyên về mỹ phẩm và chăm sóc da, tích hợp công nghệ AI để phân tích da và gợi ý sản phẩm cá nhân hóa. Dự án được xây dựng theo kiến trúc microservices với backend Java Spring Boot và frontend React TypeScript.

### 🏗️ Kiến trúc tổng thể
- **Backend**: Java 21 + Spring Boot 3.3.0 (REST API)
- **Frontend**: React 19.2.0 + TypeScript + Vite 8.0
- **Database**: PostgreSQL 
- **Authentication**: JWT (JSON Web Token)
- **Payment**: VNPay Integration
- **AI Engine**: Custom recommendation algorithm
- **Dataset**: Real Sephora products data (300+ products)

---

## 🔧 BACKEND - PHÂN TÍCH TECHNICAL STACK

### 📦 Dependencies & Technologies

#### Core Framework
```xml
<parent>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-parent</artifactId>
    <version>3.3.0</version>
</parent>
```

#### Key Dependencies
- **Spring Boot Web**: REST API development
- **Spring Data JPA**: ORM với Hibernate
- **Spring Security**: Authentication & Authorization
- **PostgreSQL Driver**: Database connectivity
- **JWT (jjwt 0.11.5)**: Token-based authentication
- **SpringDoc OpenAPI**: API documentation (Swagger)
- **Lombok**: Code generation
- **Spring Boot DevTools**: Development utilities

### 🗄️ DATABASE ARCHITECTURE

#### Connection Configuration
```properties
spring.datasource.url=jdbc:postgresql://localhost:5433/GLOWLAB_db
spring.datasource.username=postgres
spring.datasource.password=password
spring.jpa.hibernate.ddl-auto=update
```
#### 15 Core Entities (Database Tables)

**1. User Management**
- `users` - Người dùng hệ thống (UUID primary key)
- `skin_profiles` - Hồ sơ da cá nhân (1-1 với User)

**2. Product Catalog**
- `products` - Sản phẩm mỹ phẩm
- `categories` - Danh mục sản phẩm
- `ingredient_dictionary` - Từ điển thành phần
- `product_ingredients` - Liên kết sản phẩm-thành phần (Many-to-Many)

**3. AI Recommendation System**
- `product_skin_scores` - Điểm phù hợp sản phẩm theo loại da
- `skin_quizzes` - Bài quiz phân tích da
- `quiz_questions` - Câu hỏi quiz
- `quiz_answers` - Đáp án quiz
- `user_quiz_results` - Kết quả quiz của user

**4. E-commerce Core**
- `carts` - Giỏ hàng
- `cart_items` - Chi tiết giỏ hàng
- `orders` - Đơn hàng
- `order_items` - Chi tiết đơn hàng
- `reviews` - Đánh giá sản phẩm

### 🔐 SECURITY ARCHITECTURE

#### JWT Authentication Flow
```java
@Component
public class JwtUtils {
    @Value("${glowlab.app.jwtSecret}")
    private String jwtSecret;
    
    @Value("${glowlab.app.jwtExpirationMs}")
    private int jwtExpirationMs; // 24 hours
    
    public String generateToken(String email) {
        return Jwts.builder()
                .setSubject(email)
                .setIssuedAt(new Date())
                .setExpiration(new Date((new Date()).getTime() + jwtExpirationMs))
                .signWith(key(), SignatureAlgorithm.HS256)
                .compact();
    }
}
```

#### Security Configuration
- **Public Endpoints**: `/api/v1/auth/**`, `/api/v1/products/**`
- **Protected Endpoints**: Tất cả endpoints khác yêu cầu JWT
- **Admin Endpoints**: `/api/v1/admin/**` (Role-based access)
- **Password Encoding**: BCrypt
- **Session Management**: Stateless (JWT-based)

### 🎯 API ENDPOINTS STRUCTURE

#### Authentication APIs
```
POST /api/v1/auth/login     - Đăng nhập
POST /api/v1/auth/register  - Đăng ký
GET  /api/v1/auth/me        - Thông tin user hiện tại
```

#### Product APIs
```
GET /api/v1/products                    - Danh sách sản phẩm (có filter)
GET /api/v1/products/{id}               - Chi tiết sản phẩm
GET /api/v1/routines/recommendation     - Gợi ý routine chăm sóc da
```

#### Quiz & Skin Analysis APIs
```
GET  /api/v1/quiz/questions    - Lấy câu hỏi quiz
POST /api/v1/quiz/submit       - Nộp bài quiz
GET  /api/v1/quiz/my-profile   - Xem hồ sơ da
```

#### E-commerce APIs
```
GET  /api/v1/orders           - Danh sách đơn hàng của user
POST /api/v1/cart/add         - Thêm sản phẩm vào giỏ
POST /api/v1/payment/create   - Tạo thanh toán VNPay
```

### 🤖 AI RECOMMENDATION ENGINE

#### Skin Analysis Algorithm
```java
@Service
public class SkinQuizService {
    public SkinProfileResponse submitQuiz(QuizSubmitRequest request) {
        // 1. Tính điểm cho từng loại da
        Map<String, Integer> scoreMap = new HashMap<>();
        scoreMap.put("Oily", 0);
        scoreMap.put("Dry", 0);
        scoreMap.put("Combination", 0);
        scoreMap.put("Normal", 0);
        
        // 2. Phân tích đáp án và cộng điểm
        for (QuizAnswer ans : selectedAnswers) {
            String tag = ans.getScoreTag();
            if (tag != null && scoreMap.containsKey(tag)) {
                scoreMap.put(tag, scoreMap.get(tag) + 1);
            }
        }
        
        // 3. Xác định loại da có điểm cao nhất
        String finalSkinType = Collections.max(scoreMap.entrySet(), 
                                             Map.Entry.comparingByValue()).getKey();
        return finalSkinType;
    }
}
```

#### Product Recommendation Logic
```java
@Service
public class RecommendationService {
    public RoutineResponse generateRoutine() {
        // 1. Lấy skin type của user
        String skinType = profile.getSkinType();
        
        // 2. Định nghĩa routine 4 bước chuẩn
        String[] routineSteps = {"Cleanser", "Toner", "Moisturizer", "Sunscreen"};
        
        // 3. Tìm sản phẩm có điểm cao nhất cho từng bước
        for (String categoryName : routineSteps) {
            List<ProductSkinScore> topProducts = productSkinScoreRepository
                    .findTopProductBySkinTypeAndCategory(skinType, categoryName);
            // Lấy sản phẩm có score cao nhất
        }
    }
}
```

---

## 🎨 FRONTEND - PHÂN TÍCH TECHNICAL STACK

### 📦 Dependencies & Technologies

#### Core Framework
```json
{
  "react": "^19.2.0",
  "react-dom": "^19.2.0",
  "typescript": "~5.9.3",
  "vite": "^8.0.0-beta.13"
}
```

#### Key Libraries
- **UI Framework**: Ant Design 6.3.0
- **Styling**: TailwindCSS 4.2.1
- **State Management**: Redux Toolkit 2.11.2
- **Routing**: React Router DOM 7.13.1
- **Forms**: React Hook Form 7.71.2 + Yup validation
- **HTTP Client**: Axios 1.13.5
- **Animation**: Framer Motion 12.34.3
- **Charts**: Recharts 3.7.0
- **Icons**: Lucide React 0.575.0

### 🏗️ PROJECT STRUCTURE

```
src/
├── animations/         # Framer Motion variants
├── components/         # Reusable components
│   ├── AdminRoute.tsx     # Admin access guard
│   └── ProtectedRoute.tsx # Auth guard
├── hooks/             # Custom React hooks
│   └── useDebounce.ts    # Search debouncing
├── layouts/           # Layout templates
│   └── AdminLayout.tsx   # Admin dashboard layout
├── pages/             # Route components (15 pages)
├── services/          # API service layer
├── store/             # Redux state management
├── styles/            # Global CSS
└── utils/             # Utilities (Axios config)
```

### 🔄 STATE MANAGEMENT (Redux Toolkit)

#### Auth Slice
```typescript
const authSlice = createSlice({
  name: 'auth',
  initialState: {
    isAuthenticated: !!localStorage.getItem('token'),
    token: localStorage.getItem('token'),
  },
  reducers: {
    loginSuccess: (state, action) => {
      state.isAuthenticated = true;
      state.token = action.payload;
      localStorage.setItem('token', action.payload);
    },
    logout: (state) => {
      state.isAuthenticated = false;
      state.token = null;
      localStorage.removeItem('token');
    },
  },
});
```

#### Cart Slice (với LocalStorage persistence)
```typescript
const cartSlice = createSlice({
  name: 'cart',
  initialState: loadCartFromStorage(), // Load từ localStorage
  reducers: {
    addToCart: (state, action) => {
      // Logic thêm sản phẩm
      saveCartToStorage(state); // Lưu xuống localStorage
    },
    removeFromCart: (state, action) => {
      // Logic xóa sản phẩm
      saveCartToStorage(state);
    },
  },
});
```

### 🌐 HTTP CLIENT CONFIGURATION

#### Axios Instance với Interceptors
```typescript
const api = axios.create({
  baseURL: 'http://localhost:8080/api/v1',
  timeout: 10000,
});

// Request Interceptor: Tự động gắn JWT token
api.interceptors.request.use((config) => {
  const token = localStorage.getItem('token');
  if (token && config.headers) {
    config.headers.Authorization = `Bearer ${token}`;
  }
  return config;
});

// Response Interceptor: Xử lý lỗi 401 (token hết hạn)
api.interceptors.response.use(
  (response) => response.data,
  (error) => {
    if (error.response?.status === 401) {
      localStorage.removeItem('token');
      window.location.href = '/login';
    }
    return Promise.reject(error.response?.data || error);
  }
);
```

### 🛡️ ROUTE PROTECTION

#### Protected Route Component
```typescript
const ProtectedRoute: React.FC = () => {
  const isAuthenticated = useSelector((state: RootState) => state.auth.isAuthenticated);
  
  if (!isAuthenticated) {
    return <Navigate to="/login" replace />;
  }
  
  return <Outlet />;
};
```

#### Admin Route Component
```typescript
const AdminRoute: React.FC = () => {
  const { isAuthenticated, user } = useSelector((state: RootState) => state.auth);
  
  if (!isAuthenticated || user?.role !== 'ADMIN') {
    return <Navigate to="/" replace />;
  }
  
  return <Outlet />;
};
```

### 🎨 UI/UX DESIGN SYSTEM

#### Color Palette
- **Primary**: `#1E293B` (Dark slate)
- **Secondary**: `#86C2A1` (Mint green)
- **Accent**: `#64748B` (Slate gray)
- **Background**: Gradient từ `#f8fffb` đến `#eef7f1`

#### Typography
- **Headings**: Playfair Display (serif)
- **Body**: System fonts
- **Tracking**: Wide letter spacing cho luxury feel

#### Component Patterns
- **Glass morphism**: `backdrop-blur-xl` với `bg-white/40`
- **Rounded corners**: `rounded-[3rem]` cho modern look
- **Shadows**: Soft shadows với `shadow-2xl`
- **Animations**: Framer Motion cho smooth transitions

---

## 📊 DATASET - SEPHORA INTEGRATION

### 🗃️ Data Sources

#### Product Information (product_info.csv)
```csv
product_id,product_name,brand_name,price_usd,ingredients,rating,reviews,category
P473671,Fragrance Discovery Set,19-69,35,"['Alcohol Denat...']",3.6364,11,Fragrance
```

**Cấu trúc dữ liệu:**
- **300+ sản phẩm** từ Sephora
- **Thông tin đầy đủ**: Tên, brand, giá, thành phần, rating
- **Categories**: Cleanser, Moisturizer, Sunscreen, Toner, Serum
- **Ingredients**: Chi tiết thành phần hóa học

#### Reviews Data (reviews_*.csv - 5 files)
```csv
product_id,rating,review_text,skin_type,eye_color
P473671,5,"Great product for oily skin",Oily,Brown
```

**Đặc điểm:**
- **Hàng nghìn reviews** thực từ khách hàng
- **Skin type classification**: Oily, Dry, Combination, Normal
- **Detailed feedback**: Text reviews với context về da

### 🐍 Data Import Pipeline

#### Python ETL Script (import_all_sephora.py)
```python
# Giới hạn dữ liệu để test
MAX_PRODUCTS = 300
MAX_REVIEWS_PER_PROD = 3

# Xử lý sản phẩm
for index, row in df_prod.iterrows():
    new_uuid = str(uuid.uuid4())
    price = float(row.get('price_usd', 0)) * 25000  # Convert USD to VND
    
    # Parse ingredients
    ingredients = row.get('ingredients', '')
    if pd.notna(ingredients):
        parts = [x.strip() for x in str(ingredients).split(',')]
        for ingredient in parts:
            unique_ingredients.add(ingredient)
```

**Quy trình import:**
1. **Đọc CSV files** và parse dữ liệu
2. **Generate UUID** cho mỗi entity
3. **Convert currency** USD → VND (x25,000)
4. **Parse ingredients** và tạo dictionary
5. **Create SQL statements** cho bulk insert
6. **Output**: `insert_sephora_sample.sql`

### 🧪 Ingredient Analysis System

#### Ingredient Dictionary
```sql
CREATE TABLE ingredient_dictionary (
    id UUID PRIMARY KEY,
    name VARCHAR(200) NOT NULL UNIQUE,
    function_tag VARCHAR(100),  -- "Moisturizing", "Anti-aging"
    risk_level VARCHAR(50)      -- "Safe", "Moderate", "High"
);
```

#### Product-Ingredient Mapping
```sql
CREATE TABLE product_ingredients (
    product_id UUID REFERENCES products(id),
    ingredient_id UUID REFERENCES ingredient_dictionary(id),
    PRIMARY KEY (product_id, ingredient_id)
);
```

---

## 🔄 BUSINESS LOGIC FLOWS

### 👤 User Journey Flow

#### 1. Registration & Authentication
```
User Registration → Email Validation → Password Hashing (BCrypt) 
→ JWT Token Generation → Auto Login → Dashboard Access
```

#### 2. Skin Analysis Journey
```
Quiz Start → 10-15 Questions → Answer Collection → Scoring Algorithm 
→ Skin Type Determination → Profile Creation → Routine Recommendation
```

#### 3. Shopping Experience
```
Browse Products → Filter by Skin Type → View Details → Add to Cart 
→ Checkout → VNPay Payment → Order Confirmation → Delivery Tracking
```

### 🤖 AI Recommendation Algorithm

#### Skin Type Classification
```java
// Scoring system cho từng câu trả lời
Map<String, Integer> scoreMap = {
    "Oily": 0,
    "Dry": 0, 
    "Combination": 0,
    "Normal": 0
};

// Mỗi đáp án có scoreTag tương ứng
for (QuizAnswer answer : userAnswers) {
    String skinType = answer.getScoreTag();
    scoreMap.put(skinType, scoreMap.get(skinType) + 1);
}

// Loại da có điểm cao nhất
String finalSkinType = Collections.max(scoreMap.entrySet(), 
                                     Map.Entry.comparingByValue()).getKey();
```

#### Product Matching Algorithm
```java
// Tìm sản phẩm phù hợp nhất cho từng bước routine
String[] routineSteps = {"Cleanser", "Toner", "Moisturizer", "Sunscreen"};

for (String step : routineSteps) {
    // Query sản phẩm có điểm cao nhất cho skin type và category
    List<ProductSkinScore> matches = repository
        .findTopProductBySkinTypeAndCategory(userSkinType, step);
    
    ProductSkinScore bestMatch = matches.get(0); // Top 1
    routine.addStep(step, bestMatch.getProduct());
}
```

### 💳 Payment Integration (VNPay)

#### Configuration
```properties
vnpay.tmnCode=CGXZLS0Z
vnpay.hashSecret=XNBCJFAKAZQSGTARRLGCHVZWCIOIGSHN
vnpay.payUrl=https://sandbox.vnpayment.vn/paymentv2/vpcpay.html
vnpay.returnUrl=http://localhost:5173/order-success
```

#### Payment Flow
```
Cart Checkout → Order Creation → VNPay URL Generation 
→ Redirect to VNPay → User Payment → Return to App 
→ Payment Verification → Order Status Update
```

---

## 🚀 DEPLOYMENT & OPERATIONS

### 🏃‍♂️ Development Setup

#### Backend Startup
```bash
cd backend_backup
./mvnw spring-boot:run
# Server: http://localhost:8080
# Swagger: http://localhost:8080/swagger-ui.html
```

#### Frontend Startup  
```bash
cd glowlab-frontend
npm install
npm run dev
# Client: http://localhost:5173
```

#### Database Setup
```bash
# PostgreSQL on port 5433
createdb -U postgres -p 5433 GLOWLAB_db

# Import sample data
cd backend_backup/src/main/java/com/glowlab/backend/Python
python import_all_sephora.py
psql -U postgres -d GLOWLAB_db -p 5433 -f insert_sephora_sample.sql
```

### 📊 Performance Considerations

#### Backend Optimizations
- **Lazy Loading**: Entities sử dụng `FetchType.LAZY`
- **Pagination**: API products hỗ trợ pagination
- **Caching**: Spring Boot DevTools cho development
- **Connection Pooling**: HikariCP (default)

#### Frontend Optimizations
- **Code Splitting**: Vite automatic splitting
- **Debounced Search**: 500ms delay cho search input
- **LocalStorage**: Cart persistence
- **Lazy Loading**: Route-based code splitting

### 🔒 Security Best Practices

#### Backend Security
- **Password Hashing**: BCrypt với salt
- **JWT Expiration**: 24 hours
- **CORS Configuration**: Restricted origins
- **Input Validation**: Jakarta Validation
- **SQL Injection Prevention**: JPA Parameterized queries

#### Frontend Security
- **XSS Prevention**: React built-in protection
- **Token Storage**: localStorage (consider httpOnly cookies for production)
- **Route Guards**: Protected/Admin routes
- **API Error Handling**: Centralized error management

---

## 📈 SCALABILITY & FUTURE ENHANCEMENTS

### 🔮 Potential Improvements

#### Technical Enhancements
1. **Microservices Architecture**: Split monolith thành services
2. **Redis Caching**: Cache product data và user sessions
3. **CDN Integration**: Static assets delivery
4. **Database Optimization**: Indexing và query optimization
5. **API Rate Limiting**: Prevent abuse
6. **Monitoring**: APM tools (New Relic, DataDog)

#### Business Features
1. **Advanced AI**: Machine Learning cho better recommendations
2. **Social Features**: User reviews, ratings, sharing
3. **Subscription Model**: Monthly skincare boxes
4. **Mobile App**: React Native hoặc Flutter
5. **Multi-language**: i18n support
6. **Advanced Analytics**: User behavior tracking

#### AI/ML Enhancements
1. **Computer Vision**: Skin analysis từ photos
2. **NLP**: Sentiment analysis cho reviews
3. **Collaborative Filtering**: User-based recommendations
4. **A/B Testing**: Algorithm optimization
5. **Real-time Personalization**: Dynamic content

---

## 🎯 KẾT LUẬN

**GLOWLAB** là một dự án e-commerce hoàn chỉnh và hiện đại, kết hợp nhiều công nghệ tiên tiến:

### ✅ Điểm mạnh
- **Architecture**: Clean, scalable, maintainable
- **Technology Stack**: Modern, industry-standard
- **User Experience**: Intuitive, responsive, beautiful
- **AI Integration**: Smart recommendation system
- **Real Data**: Authentic Sephora dataset
- **Security**: Comprehensive authentication & authorization
- **Performance**: Optimized for speed và scalability

### 🚀 Giá trị kinh doanh
- **Personalization**: AI-driven product recommendations
- **User Engagement**: Interactive quiz và skin analysis
- **Conversion**: Streamlined shopping experience
- **Trust**: Professional design và real product data
- **Scalability**: Ready for business growth

Dự án này thể hiện khả năng xây dựng một hệ thống thương mại điện tử enterprise-grade với tích hợp AI, phù hợp cho việc triển khai thực tế trong ngành mỹ phẩm.