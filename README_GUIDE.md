# 📚 KhoaHocOnl - Nền Tảng Học Trực Tuyến

> Ứng dụng quản lý khóa học trực tuyến, thanh toán MoMo, quản lý học viên, và theo dõi tiến độ học tập.

## 📋 Mục Lục

- [Giới Thiệu](#giới-thiệu)
- [Tính Năng Chính](#tính-năng-chính)
- [Kiến Trúc Hệ Thống](#kiến-trúc-hệ-thống)
- [Yêu Cầu Hệ Thống](#yêu-cầu-hệ-thống)
- [Cài Đặt & Chạy](#cài-đặt--chạy)
- [Cấu Hình Database](#cấu-hình-database)
- [API Endpoints](#api-endpoints)
- [Thông Tin Bảo Mật](#thông-tin-bảo-mật)
- [Hướng Dẫn Sử Dụng](#hướng-dẫn-sử-dụng)
- [Các Vấn Đề Đã Xử Lý](#các-vấn-đề-đã-xử-lý)
- [Đội Phát Triển](#đội-phát-triển)

---

## Giới Thiệu

**KhoaHocOnl** là một nền tảng học trực tuyến toàn diện được xây dựng bằng:
- **Backend**: Spring Boot 3.x (Java)
- **Frontend**: HTML5, CSS3, JavaScript Vanilla
- **Database**: MySQL 8.0
- **Payment Gateway**: MoMo

Ứng dụng cho phép:
- 👨‍💼 **Admin** quản lý khóa học, bài học, và đơn hàng
- 👨‍🎓 **Học viên** đăng ký, thanh toán, và học các khóa học
- 💳 Tích hợp thanh toán qua MoMo
- 📊 Theo dõi tiến độ học tập chi tiết

---

## Tính Năng Chính

### 🔐 Xác Thực & Bảo Mật
- ✅ Đăng ký tài khoản mới
- ✅ Đăng nhập với email/password
- ✅ JWT Token xác thực (24 giờ)
- ✅ Mã hóa mật khẩu BCrypt
- ✅ Phân quyền Admin/Student

### 📚 Quản Lý Khóa Học
- ✅ Xem danh sách khóa học
- ✅ Tìm kiếm & lọc khóa theo danh mục
- ✅ Xem chi tiết khóa học
- ✅ Admin tạo/sửa/xóa khóa học

### 🎥 Quản Lý Bài Học
- ✅ Xem danh sách bài học trong khóa
- ✅ Phát video bài học
- ✅ Theo dõi tiến độ xem (phần trăm)
- ✅ Đánh dấu bài học hoàn thành

### 🛒 Giỏ Hàng & Thanh Toán
- ✅ Thêm khóa vào giỏ hàng
- ✅ Xem giỏ hàng
- ✅ Thanh toán qua MoMo
- ✅ Cập nhật trạng thái đơn hàng (PENDING/SUCCESS/FAILED)

### 📈 Quản Lý Học Viên
- ✅ Xem danh sách học viên
- ✅ Xem tiến độ học từng khóa
- ✅ Quản lý trạng thái ghi danh

### 💬 Tính Năng Khác
- ✅ Danh sách yêu thích (Wishlist)
- ✅ Thông báo thanh toán

---

## Kiến Trúc Hệ Thống

```
KhoaHocOnl/
├── BackEnd_SpringBoot/          # Backend Spring Boot
│   ├── src/main/java/
│   │   ├── config/              # Cấu hình (JWT, Security, MoMo)
│   │   ├── controller/          # API Endpoints
│   │   ├── service/             # Business Logic
│   │   ├── repository/          # Database Access
│   │   ├── dto/                 # Data Transfer Objects
│   │   └── model/               # Entities
│   ├── pom.xml
│   └── application.properties
├── FrontEnd/                    # Frontend Static Files
│   ├── public/                  # HTML Pages
│   ├── src/
│   │   ├── assets/
│   │   │   ├── css/             # Stylesheets (Responsive)
│   │   │   ├── img/             # Images
│   │   │   ├── font/            # Custom Fonts
│   │   │   └── videos/          # Video Assets
│   │   └── js/                  # JavaScript
│   ├── package.json
│   └── server.js
└── DataSpringBoots_BE.sql       # Database Schema
```

---

## Yêu Cầu Hệ Thống

### Backend
- **Java**: 17+
- **Maven**: 3.8+
- **Spring Boot**: 3.x

### Frontend
- **Node.js**: 14+
- **npm**: 6+ (optional, cho local development)

### Database
- **MySQL**: 8.0+

### Khác
- **Git**: Để clone repository

---

## Cài Đặt & Chạy

### 1️⃣ Clone Repository

```bash
git clone https://github.com/yourusername/KhoaHocOnl-main.git
cd KhoaHocOnl-main
```

### 2️⃣ Cài Đặt & Chạy Backend

#### Windows
```bash
cd BackEnd_SpringBoot

# Build project
mvnw.cmd clean package

# Chạy ứng dụng
mvnw.cmd spring-boot:run
```

#### Linux/Mac
```bash
cd BackEnd_SpringBoot

# Build project
./mvnw clean package

# Chạy ứng dụng
./mvnw spring-boot:run
```

**Backend sẽ chạy tại**: `http://localhost:8080`

### 3️⃣ Cài Đặt & Chạy Frontend

```bash
cd FrontEnd

# Option 1: Sử dụng Node.js local server
node server.js

# Option 2: Sử dụng build.js
npm run build
```

**Frontend sẽ chạy tại**: `http://localhost:3000`

---

## Cấu Hình Database

### 1. Tạo Database

```bash
mysql -u root -p
```

```sql
CREATE DATABASE webkhoahocon CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE webkhoahocon;
```

### 2. Import Schema

```bash
mysql -u root -p webkhoahocon < DataSpringBoots_BE.sql
```

### 3. Cấu Hình Connection

Chỉnh sửa `BackEnd_SpringBoot/src/main/resources/application.properties`:

```properties
# Database Configuration
spring.datasource.url=jdbc:mysql://localhost:3306/webkhoahocon
spring.datasource.username=root
spring.datasource.password=your_password
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver

# JPA Configuration
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=false
spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.MySQL8Dialect

# JWT Configuration
app.jwt.secret=your-super-secret-jwt-key-change-me-to-secure-value
app.jwt.expiration-ms=86400000

# MoMo Configuration
momo.partner-code=your_momo_partner_code
momo.access-key=your_momo_access_key
momo.secret-key=your_momo_secret_key
momo.endpoint=https://test-payment.momo.vn/v2/gateway/api/create
momo.confirm-endpoint=https://test-payment.momo.vn/v2/gateway/api/confirm
```

---

## API Endpoints

### 🔐 Authentication (`/api/auth`)
```
POST   /api/auth/login          - Đăng nhập
POST   /api/auth/register       - Đăng ký tài khoản
```

### 📚 Courses (`/api/course`)
```
GET    /api/course/get-all-courses      - Lấy tất cả khóa học
GET    /api/course/get-course/{id}     - Lấy chi tiết khóa học
GET    /api/course/search              - Tìm kiếm khóa học
POST   /api/course/create              - Tạo khóa mới (Admin)
PUT    /api/course/update/{id}         - Cập nhật khóa học (Admin)
DELETE /api/course/delete/{id}         - Xóa khóa học (Admin)
```

### 🎥 Lessons (`/api/lesson`)
```
GET    /api/lesson/get-lessons/{courseId}   - Lấy danh sách bài học
POST   /api/lesson/create                   - Tạo bài học (Admin)
PUT    /api/lesson/update/{id}              - Cập nhật bài học (Admin)
DELETE /api/lesson/delete/{id}              - Xóa bài học (Admin)
```

### 📝 Categories (`/api/category`)
```
GET    /api/category/*                 - Lấy danh mục
POST   /api/category/create            - Tạo danh mục (Admin)
PUT    /api/category/update/{id}       - Cập nhật danh mục (Admin)
DELETE /api/category/delete/{id}       - Xóa danh mục (Admin)
```

### 📋 Enrollment (`/api/enrollment`)
```
GET    /api/enrollment/get-my-courses  - Lấy danh sách khóa của tôi
GET    /api/enrollment/{id}            - Lấy chi tiết ghi danh
POST   /api/enrollment/create          - Ghi danh khóa học (Student)
```

### 🛒 Cart & Orders (`/api/cart`, `/api/order`)
```
GET    /api/cart/get-cart              - Lấy giỏ hàng
POST   /api/cart/add                   - Thêm vào giỏ hàng
DELETE /api/cart/remove/{courseId}     - Xóa khỏi giỏ hàng
POST   /api/order/create               - Tạo đơn hàng
```

### ❤️ Wishlist (`/api/wishlist`)
```
GET    /api/wishlist/get-my-wishlist   - Lấy danh sách yêu thích
POST   /api/wishlist/add/{courseId}    - Thêm yêu thích
DELETE /api/wishlist/remove/{courseId} - Xóa khỏi yêu thích
```

---

## Thông Tin Bảo Mật

### JWT Token
- **Thuật toán**: HS256
- **Thời hạn**: 24 giờ
- **Chứa**: userId, email, role, access
- **Header**: `Authorization: Bearer <token>`

### Phân Quyền
- **Admin**: Quản lý toàn bộ hệ thống
- **Student**: Xem khóa, thanh toán, học bài
- **Public**: Xem danh sách khóa, tìm kiếm

### Mã Hóa
- **Mật khẩu**: BCrypt (10 rounds)
- **Dữ liệu**: HTTPS/TLS (production)

---

## Hướng Dẫn Sử Dụng

### 👨‍🎓 Cho Học Viên

#### 1. Đăng Ký Tài Khoản
1. Truy cập `http://localhost:3000/register.html`
2. Nhập email, mật khẩu, tên, số điện thoại
3. Nhấn "Đăng ký"
4. Được tạo tài khoản với role **Student**

#### 2. Đăng Nhập
1. Truy cập `http://localhost:3000/login.html`
2. Nhập email & mật khẩu
3. Nhận JWT token (lưu tại localStorage)

#### 3. Xem Khóa Học
1. Truy cập `http://localhost:3000/course.html`
2. Xem danh sách khóa, tìm kiếm, lọc
3. Nhấn "Xem Chi Tiết" để xem bài học

#### 4. Mua Khóa Học
1. Thêm khóa vào giỏ hàng
2. Truy cập `http://localhost:3000/cart.html`
3. Thanh toán qua MoMo
4. Chờ xác nhận thanh toán
5. Bắt đầu học bài

#### 5. Học Bài
1. Xem danh sách bài học
2. Phát video để xem
3. Tiến độ xem được lưu tự động
4. Đánh dấu hoàn thành khi xem hết

### 👨‍💼 Cho Admin

#### 1. Đăng Nhập Admin
1. Truy cập `http://localhost:3000/login.html`
2. Đăng nhập với tài khoản Admin
3. Chuyển đến Admin Panel

#### 2. Quản Lý Khóa Học
1. Truy cập `http://localhost:3000/admin.html`
2. Tab "Quản Lý Khóa Học"
3. Tạo/Sửa/Xóa khóa học

#### 3. Quản Lý Bài Học
1. Tab "Quản Lý Bài Học"
2. Chọn khóa học
3. Tạo/Sửa/Xóa bài học

#### 4. Quản Lý Đơn Hàng
1. Tab "Quản Lý Đơn Hàng"
2. Xem danh sách đơn
3. Cập nhật trạng thái

#### 5. Xem Thống Kê
1. Tab "Thống Kê"
2. Xem doanh thu, số học viên, khóa phổ biến

---

## Các Vấn Đề Đã Xử Lý

### 🔒 1. Bảo Mật - SecurityConfig.java
**Vấn đề**: Toàn bộ API đều public, không có xác thực
**Giải pháp**:
- ✅ Tạo `JwtAuthenticationFilter`
- ✅ Cập nhật `SecurityConfig` với JWT
- ✅ Bảo vệ admin & student endpoints
- ✅ Cho phép public cho auth & course

**File**: 
- [SecurityConfig.java](BackEnd_SpringBoot/src/main/java/SpringBootBE/BackEnd/config/SecurityConfig.java)
- [JwtAuthenticationFilter.java](BackEnd_SpringBoot/src/main/java/SpringBootBE/BackEnd/config/JwtAuthenticationFilter.java)

### 🗄️ 2. Database - Orders Table
**Vấn đề**: Cột trùng lặp `OrderDate`/`order_date`, `TotalAmount`/`total_amount`
**Giải pháp**:
- ✅ Xóa cột trùng: `order_date`, `total_amount`
- ✅ Giữ lại: `OrderDate`, `TotalAmount` (chuẩn Java naming)

**File**: 
- [DataSpringBoots_BE.sql](DataSpringBoots_BE.sql)
- [migration_cleanup_orders.sql](BackEnd_SpringBoot/src/main/resources/migration_cleanup_orders.sql)

### 📱 3. Responsive Design - Mobile
**Vấn đề**: Giao diện vỡ layout trên màn hình nhỏ
**Giải pháp**:
- ✅ Hoàn thiện `admin-responsive.css` (4 breakpoints)
- ✅ Tạo `responsive.css` cho main site
- ✅ Tạo `login-responsive.css` cho auth pages
- ✅ Tạo `course-responsive.css` cho course/lesson
- ✅ Tạo `payment-responsive.css` cho payment

**Breakpoints**:
- 1200px+ : Desktop
- 786px - 1199px : Tablet
- 480px - 785px : Mobile Landscape
- 380px - 479px : Mobile Medium
- 320px - 379px : Mobile Small

**Files**: 
- [admin-responsive.css](FrontEnd/src/assets/css/admin-responsive.css)
- [responsive.css](FrontEnd/src/assets/css/responsive.css)
- [login-responsive.css](FrontEnd/src/assets/css/login-responsive.css)
- [course-responsive.css](FrontEnd/src/assets/css/course-responsive.css)
- [payment-responsive.css](FrontEnd/src/assets/css/payment-responsive.css)

---

## Các Tính Năng Nâng Cao (Chờ Phát Triển)

🟡 **NHÓM 2 - UPSELL CƠ BẢN**:
- [ ] Profile học viên
- [ ] Social proof (số học viên)
- [ ] Search & filter nâng cao
- [ ] Hệ thống đánh giá (Rating)

🟢 **NHÓM 3 - UPSELL NÂNG CAO**:
- [ ] Dashboard biểu đồ (Chart.js)
- [ ] Chứng chỉ hoàn thành (PDF)
- [ ] Mã giảm giá (Coupon)
- [ ] Email notification
- [ ] Teacher Portal

---

## Troubleshooting

### ❌ Lỗi: "Connection refused" khi kết nối database
```
Giải pháp: Kiểm tra MySQL đang chạy
- Windows: services.msc -> MySQL 8.0
- Linux: sudo systemctl status mysql
```

### ❌ Lỗi: JWT Token hết hạn
```
Giải pháp: Đăng nhập lại để lấy token mới
- Token có thời hạn 24 giờ
- Sử dụng localStorage để lưu token
```

### ❌ Lỗi: CORS khi gọi API từ frontend
```
Giải pháp: SecurityConfig đã bật @CrossOrigin
- Kiểm tra header: Authorization: Bearer <token>
```

### ❌ Lỗi: MoMo thanh toán không thành công
```
Giải pháp: Kiểm tra cấu hình MoMo
- Verify partner code, access key, secret key
- Sử dụng MoMo Sandbox để test
- Cập nhật webhook URL
```

---

## Đội Phát Triển

- **Backend**: Spring Boot Developer
- **Frontend**: Frontend Developer
- **Database**: DBA
- **QA**: Tester

---

## Giấy Phép

Dự án này là một dự án học tập. Vui lòng liên hệ với chủ sở hữu trước khi sử dụng.

---

## Liên Hệ & Hỗ Trợ

📧 Email: support@khoahoconl.com  
📞 Hotline: 1900-xxxx  
💬 Facebook: https://facebook.com/khoahoconl

---

**Cập nhật lần cuối**: 14/05/2026  
**Phiên bản**: 1.0 - Bắt buộc hoàn thiện

