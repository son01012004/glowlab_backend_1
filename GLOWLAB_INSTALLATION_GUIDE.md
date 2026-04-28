# 🚀 HƯỚNG DẪN CÀI ĐẶT DỰ ÁN GLOWLAB

## 📋 MỤC LỤC
1. [Yêu cầu hệ thống](#yêu-cầu-hệ-thống)
2. [Clone dự án từ GitHub](#clone-dự-án-từ-github)
3. [Cài đặt Database PostgreSQL](#cài-đặt-database-postgresql)
4. [Cấu hình Backend](#cấu-hình-backend)
5. [Cấu hình Frontend](#cấu-hình-frontend)
6. [Import dữ liệu mẫu](#import-dữ-liệu-mẫu)
7. [Chạy ứng dụng](#chạy-ứng-dụng)
8. [Troubleshooting](#troubleshooting)

---

## 🔧 YÊU CẦU HỆ THỐNG

### Backend Requirements
- **Java**: JDK 21 hoặc cao hơn
- **Maven**: 3.8+ (hoặc sử dụng Maven Wrapper có sẵn)
- **PostgreSQL**: 13+ 
- **IDE**: IntelliJ IDEA, Eclipse, hoặc VS Code

### Frontend Requirements
- **Node.js**: 18+ (khuyến nghị 20+)
- **npm**: 9+ hoặc **yarn**: 1.22+
- **Browser**: Chrome, Firefox, Safari (modern browsers)

### System Requirements
- **RAM**: Tối thiểu 8GB (khuyến nghị 16GB)
- **Storage**: 5GB free space
- **OS**: Windows 10+, macOS 10.15+, Ubuntu 20.04+

---

## 📥 CLONE DỰ ÁN TỪ GITHUB

```bash
# Clone repository
git clone https://github.com/your-username/glowlab-project.git

# Di chuyển vào thư mục dự án
cd glowlab-project

# Kiểm tra cấu trúc thư mục
ls -la
# Bạn sẽ thấy:
# - backend_backup/     (Backend Java Spring Boot)
# - glowlab-frontend/   (Frontend React TypeScript)
```

---

## 🗄️ CÀI ĐẶT DATABASE POSTGRESQL

### Windows (sử dụng PostgreSQL Installer)

1. **Download PostgreSQL**
   ```
   https://www.postgresql.org/download/windows/
   ```

2. **Cài đặt với các thông số:**
   - Port: `5433` (quan trọng!)
   - Username: `postgres`
   - Password: `password`

3. **Tạo database**
   ```cmd
   # Mở Command Prompt
   cd "C:\Program Files\PostgreSQL\15\bin"
   
   # Tạo database
   createdb -U postgres -p 5433 GLOWLAB_db
   ```

### macOS (sử dụng Homebrew)

```bash
# Cài đặt PostgreSQL
brew install postgresql@15

# Khởi động service
brew services start postgresql@15

# Tạo database
createdb -p 5433 GLOWLAB_db
```

### Ubuntu/Linux

```bash
# Cài đặt PostgreSQL
sudo apt update
sudo apt install postgresql postgresql-contrib

# Chuyển sang user postgres
sudo -u postgres psql

# Trong PostgreSQL shell:
CREATE DATABASE "GLOWLAB_db";
CREATE USER postgres WITH PASSWORD 'password';
GRANT ALL PRIVILEGES ON DATABASE "GLOWLAB_db" TO postgres;
\q
```

### Kiểm tra kết nối Database

```bash
# Test connection
psql -U postgres -h localhost -p 5433 -d GLOWLAB_db

# Nếu thành công, bạn sẽ thấy:
# GLOWLAB_db=#
```

---

## ⚙️ CẤU HÌNH BACKEND

### 1. Di chuyển vào thư mục Backend

```bash
cd backend_backup
```

### 2. Tạo file Environment (.env)

**Tạo file `.env` trong thư mục `backend_backup/`:**

```env
# Database Configuration
DB_HOST=localhost
DB_PORT=5433
DB_NAME=GLOWLAB_db
DB_USERNAME=postgres
DB_PASSWORD=password

# JWT Configuration
JWT_SECRET=GlowLabSecretKeyGlowLabSecretKeyGlowLabSecretKey123456789
JWT_EXPIRATION_MS=86400000

# VNPay Configuration (Sandbox)
VNPAY_TMN_CODE=CGXZLS0Z
VNPAY_HASH_SECRET=XNBCJFAKAZQSGTARRLGCHVZWCIOIGSHN
VNPAY_PAY_URL=https://sandbox.vnpayment.vn/paymentv2/vpcpay.html
VNPAY_RETURN_URL=http://localhost:5173/order-success

# Server Configuration
SERVER_PORT=8080
SPRING_PROFILES_ACTIVE=dev
```

### 3. Cập nhật application.properties

**Sửa file `src/main/resources/application.properties`:**

```properties
spring.application.name=glowlab-backend
server.port=${SERVER_PORT:8080}

# Database Configuration
spring.datasource.url=jdbc:postgresql://${DB_HOST:localhost}:${DB_PORT:5433}/${DB_NAME:GLOWLAB_db}
spring.datasource.username=${DB_USERNAME:postgres}
spring.datasource.password=${DB_PASSWORD:password}
spring.datasource.driver-class-name=org.postgresql.Driver

# JPA Configuration
spring.jpa.open-in-view=false
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.format_sql=true
spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.PostgreSQLDialect
spring.jpa.hibernate.ddl-auto=update

# JWT Configuration
glowlab.app.jwtSecret=${JWT_SECRET:GlowLabSecretKeyGlowLabSecretKeyGlowLabSecretKey123456789}
glowlab.app.jwtExpirationMs=${JWT_EXPIRATION_MS:86400000}

# VNPay Configuration
vnpay.tmnCode=${VNPAY_TMN_CODE:CGXZLS0Z}
vnpay.hashSecret=${VNPAY_HASH_SECRET:XNBCJFAKAZQSGTARRLGCHVZWCIOIGSHN}
vnpay.payUrl=${VNPAY_PAY_URL:https://sandbox.vnpayment.vn/paymentv2/vpcpay.html}
vnpay.returnUrl=${VNPAY_RETURN_URL:http://localhost:5173/order-success}

# Logging
logging.level.com.glowlab.backend=DEBUG
logging.level.org.springframework.security=DEBUG
```

### 4. Cài đặt Dependencies

```bash
# Sử dụng Maven Wrapper (khuyến nghị)
./mvnw clean install

# Hoặc nếu đã cài Maven global
mvn clean install
```

---

## 🎨 CẤU HÌNH FRONTEND

### 1. Di chuyển vào thư mục Frontend

```bash
cd ../glowlab-frontend
```

### 2. Tạo file Environment (.env)

**Tạo file `.env` trong thư mục `glowlab-frontend/`:**

```env
# API Configuration
VITE_API_BASE_URL=http://localhost:8080/api/v1
VITE_API_TIMEOUT=10000

# App Configuration
VITE_APP_NAME=GLOWLAB
VITE_APP_VERSION=1.0.0
VITE_APP_DESCRIPTION=AI-Powered Skincare E-commerce Platform

# Development Configuration
VITE_DEV_PORT=5173
VITE_DEV_HOST=localhost

# VNPay Configuration (Frontend)
VITE_VNPAY_RETURN_URL=http://localhost:5173/order-success
VITE_VNPAY_CANCEL_URL=http://localhost:5173/cart

# Feature Flags
VITE_ENABLE_ANALYTICS=false
VITE_ENABLE_DEBUG=true

# Storage Configuration
VITE_STORAGE_PREFIX=glowlab_
VITE_TOKEN_KEY=token
VITE_CART_KEY=cart
```

### 3. Cập nhật Vite Configuration

**Sửa file `vite.config.ts`:**

```typescript
import { defineConfig, loadEnv } from 'vite'
import react from '@vitejs/plugin-react'

export default defineConfig(({ mode }) => {
  const env = loadEnv(mode, process.cwd(), '')
  
  return {
    plugins: [react()],
    server: {
      port: parseInt(env.VITE_DEV_PORT) || 5173,
      host: env.VITE_DEV_HOST || 'localhost',
      open: true,
      cors: true
    },
    define: {
      __APP_VERSION__: JSON.stringify(env.VITE_APP_VERSION),
    },
    build: {
      outDir: 'dist',
      sourcemap: true,
      rollupOptions: {
        output: {
          manualChunks: {
            vendor: ['react', 'react-dom'],
            ui: ['antd', '@ant-design/icons'],
            utils: ['axios', 'lodash']
          }
        }
      }
    }
  }
})
```

### 4. Cập nhật Axios Configuration

**Sửa file `src/utils/axios.ts`:**

```typescript
import axios from 'axios';

const API_BASE_URL = import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080/api/v1';
const API_TIMEOUT = parseInt(import.meta.env.VITE_API_TIMEOUT) || 10000;

const api = axios.create({
  baseURL: API_BASE_URL,
  timeout: API_TIMEOUT,
  headers: {
    'Content-Type': 'application/json',
  },
});

// Request Interceptor
api.interceptors.request.use(
  (config) => {
    const token = localStorage.getItem(import.meta.env.VITE_TOKEN_KEY || 'token');
    if (token && config.headers) {
      config.headers.Authorization = `Bearer ${token}`;
    }
    
    // Debug logging in development
    if (import.meta.env.VITE_ENABLE_DEBUG === 'true') {
      console.log('🚀 API Request:', config);
    }
    
    return config;
  },
  (error) => Promise.reject(error)
);

// Response Interceptor
api.interceptors.response.use(
  (response) => {
    if (import.meta.env.VITE_ENABLE_DEBUG === 'true') {
      console.log('✅ API Response:', response);
    }
    return response.data;
  },
  (error) => {
    if (import.meta.env.VITE_ENABLE_DEBUG === 'true') {
      console.error('❌ API Error:', error);
    }
    
    if (error.response?.status === 401) {
      console.error('Token hết hạn hoặc không hợp lệ. Vui lòng đăng nhập lại.');
      localStorage.removeItem(import.meta.env.VITE_TOKEN_KEY || 'token');
      window.location.href = '/login';
    }
    
    return Promise.reject(error.response?.data || error);
  }
);

export default api;
```

### 5. Cài đặt Dependencies

```bash
# Cài đặt packages
npm install

# Hoặc sử dụng yarn
yarn install
```

---

## 📊 IMPORT DỮ LIỆU MẪU

### 1. Cài đặt Python Dependencies

```bash
cd ../backend_backup/src/main/java/com/glowlab/backend/Python

# Cài đặt pandas (nếu chưa có)
pip install pandas
```

### 2. Chạy Script Import

```bash
# Chạy script Python để generate SQL
python import_all_sephora.py

# Script sẽ tạo file insert_sephora_sample.sql
```

### 3. Import vào Database

```bash
# Import dữ liệu vào PostgreSQL
psql -U postgres -h localhost -p 5433 -d GLOWLAB_db -f insert_sephora_sample.sql
```

### 4. Kiểm tra dữ liệu

```sql
-- Kết nối database
psql -U postgres -h localhost -p 5433 -d GLOWLAB_db

-- Kiểm tra số lượng records
SELECT 'products' as table_name, COUNT(*) as count FROM products
UNION ALL
SELECT 'reviews' as table_name, COUNT(*) as count FROM reviews
UNION ALL
SELECT 'ingredient_dictionary' as table_name, COUNT(*) as count FROM ingredient_dictionary;

-- Kết quả mong đợi:
--   table_name        | count
-- -------------------+-------
--   products          |   300
--   reviews           |   900
--   ingredient_dictionary | 1000+
```

---

## 🏃‍♂️ CHẠY ỨNG DỤNG

### 1. Khởi động Backend

```bash
# Di chuyển vào thư mục backend
cd backend_backup

# Chạy Spring Boot application
./mvnw spring-boot:run

# Hoặc sử dụng Maven global
mvn spring-boot:run

# Backend sẽ chạy tại: http://localhost:8080
# Swagger UI: http://localhost:8080/swagger-ui.html
```

### 2. Khởi động Frontend (Terminal mới)

```bash
# Di chuyển vào thư mục frontend
cd glowlab-frontend

# Chạy development server
npm run dev

# Hoặc sử dụng yarn
yarn dev

# Frontend sẽ chạy tại: http://localhost:5173
```

### 3. Kiểm tra ứng dụng

**Backend Health Check:**
```bash
curl http://localhost:8080/api/v1/products
```

**Frontend Access:**
- Mở browser: `http://localhost:5173`
- Trang chủ GLOWLAB sẽ hiển thị

---

## 🔧 TROUBLESHOOTING

### Backend Issues

#### 1. Database Connection Error
```
Error: Connection to localhost:5433 refused
```

**Giải pháp:**
```bash
# Kiểm tra PostgreSQL service
# Windows:
services.msc -> PostgreSQL

# macOS:
brew services list | grep postgresql

# Ubuntu:
sudo systemctl status postgresql

# Restart service nếu cần
sudo systemctl restart postgresql
```

#### 2. Port Already in Use
```
Error: Port 8080 is already in use
```

**Giải pháp:**
```bash
# Tìm process đang sử dụng port
# Windows:
netstat -ano | findstr :8080

# macOS/Linux:
lsof -i :8080

# Kill process hoặc đổi port trong .env
SERVER_PORT=8081
```

#### 3. Maven Build Failed
```
Error: Could not resolve dependencies
```

**Giải pháp:**
```bash
# Clear Maven cache
./mvnw dependency:purge-local-repository

# Rebuild
./mvnw clean install -U
```

### Frontend Issues

#### 1. Node Version Incompatible
```
Error: Node version 16.x is not supported
```

**Giải pháp:**
```bash
# Cài đặt Node.js 18+
# Sử dụng nvm (khuyến nghị)
nvm install 20
nvm use 20

# Hoặc download từ nodejs.org
```

#### 2. Package Installation Failed
```
Error: npm ERR! peer dep missing
```

**Giải pháp:**
```bash
# Clear npm cache
npm cache clean --force

# Delete node_modules và reinstall
rm -rf node_modules package-lock.json
npm install

# Hoặc sử dụng yarn
yarn install
```

#### 3. Vite Build Error
```
Error: Failed to resolve import
```

**Giải pháp:**
```bash
# Kiểm tra file .env
cat .env

# Restart dev server
npm run dev
```

### Database Issues

#### 1. Authentication Failed
```
Error: password authentication failed for user "postgres"
```

**Giải pháp:**
```bash
# Reset PostgreSQL password
# Windows: Sử dụng pgAdmin
# macOS/Linux:
sudo -u postgres psql
ALTER USER postgres PASSWORD 'password';
```

#### 2. Database Does Not Exist
```
Error: database "GLOWLAB_db" does not exist
```

**Giải pháp:**
```bash
# Tạo lại database
createdb -U postgres -p 5433 GLOWLAB_db
```

### Common Issues

#### 1. CORS Error
```
Error: Access to XMLHttpRequest blocked by CORS policy
```

**Giải pháp:**
- Kiểm tra backend đang chạy tại port 8080
- Kiểm tra CORS configuration trong WebSecurityConfig.java

#### 2. JWT Token Invalid
```
Error: JWT token is expired or invalid
```

**Giải pháp:**
```javascript
// Clear localStorage
localStorage.clear();
// Refresh page và login lại
```

---

## ✅ CHECKLIST CÀI ĐẶT THÀNH CÔNG

- [ ] PostgreSQL chạy tại port 5433
- [ ] Database GLOWLAB_db được tạo
- [ ] Backend chạy tại http://localhost:8080
- [ ] Frontend chạy tại http://localhost:5173
- [ ] Swagger UI accessible tại http://localhost:8080/swagger-ui.html
- [ ] Có thể đăng ký user mới
- [ ] Có thể login và nhận JWT token
- [ ] Có thể xem danh sách sản phẩm
- [ ] Có thể làm quiz phân tích da
- [ ] Có thể thêm sản phẩm vào giỏ hàng

---

## 🎉 HOÀN TẤT!

Chúc mừng! Bạn đã cài đặt thành công dự án GLOWLAB. 

**Next Steps:**
1. Tạo tài khoản admin đầu tiên
2. Làm quiz để phân tích da
3. Khám phá các tính năng AI recommendation
4. Test payment flow với VNPay sandbox

**Useful Commands:**
```bash
# Backend logs
./mvnw spring-boot:run --debug

# Frontend build for production
npm run build

# Database backup
pg_dump -U postgres -h localhost -p 5433 GLOWLAB_db > backup.sql
```