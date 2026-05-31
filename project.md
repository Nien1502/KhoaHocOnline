# Phân Tích Project: KhoaHocOnl (Website Học Khóa Học Online)

> Được phân tích tự động vào ngày **25/05/2026**

---

## 1. Tổng Quan Dự Án

| Thuộc tính | Thông tin |
|---|---|
| **Tên dự án** | KhoaHocOnl – Nền tảng bán & học khóa học Online |
| **Tác giả** | HaSunFlower |
| **Loại ứng dụng** | Web App Full-Stack (Backend API + Frontend Static) |
| **Kiến trúc** | Client–Server (RESTful API) |
| **Ngôn ngữ Backend** | Java 17 (Spring Boot 4.0.3) |
| **Ngôn ngữ Frontend** | HTML, Vanilla CSS, Vanilla JavaScript |
| **Database** | MySQL 8.0 (tên DB: `webkhoahocon`) |
| **Cổng Backend** | 8080 |
| **Cổng Frontend** | 5000 |
| **Payment Gateway** | MoMo (tích hợp API tạo/xử lý thanh toán) |

---

## 2. Cấu Trúc Thư Mục

```
KhoaHocOnl-main/
├── BackEnd_SpringBoot/          # Backend Java Spring Boot
│   ├── src/
│   │   └── main/
│   │       ├── java/SpringBootBE/BackEnd/
│   │       │   ├── BackEndApplication.java      # Điểm khởi động
│   │       │   ├── controller/                  # 17 REST Controllers
│   │       │   ├── Service/                     # 32 files Service (Interface + Impl)
│   │       │   ├── repository/                  # 14 JPA Repositories
│   │       │   ├── model/                       # 14 Entity classes
│   │       │   ├── dto/                         # 13 DTO/Request/Response classes
│   │       │   └── config/                      # Security, JWT, MoMo config
│   │       └── resources/
│   │           ├── application.properties
│   │           └── migration_cleanup_orders.sql
│   ├── pom.xml
│   └── Dockerfile
│
├── FrontEnd/                    # Frontend Node.js + HTML/JS/CSS thuần
│   ├── public/                  # HTML pages (13 trang)
│   ├── src/
│   │   ├── assets/
│   │   │   ├── css/             # 13 file CSS (style, admin, responsive...)
│   │   │   ├── img/             # Hình ảnh khóa học
│   │   │   └── font/
│   │   └── js/                  # 14 file JavaScript
│   ├── server.js                # Express server phục vụ static files
│   ├── package.json
│   └── .env
│
├── DataSpringBoots_BE.sql       # Dump toàn bộ DB MySQL
├── README.md
├── README_GUIDE.md
└── TECHNICAL_REPORT.md
```

---

## 3. Công Nghệ Sử Dụng

### 3.1 Backend (Spring Boot)

| Thư viện / Công nghệ | Phiên bản | Mục đích |
|---|---|---|
| Spring Boot | 4.0.3 | Framework chính |
| Spring Web MVC | - | REST API |
| Spring Data JPA | - | ORM, truy vấn DB |
| Spring Security | - | Xác thực, phân quyền |
| Spring Boot DevTools | - | Hot reload khi dev |
| Hibernate | - | ORM implementation |
| MySQL Connector/J | - | Kết nối MySQL |
| Lombok | - | Tự động generate getter/setter |
| Apache Commons Lang3 | - | Tiện ích xử lý String |
| Java 17 | 17 | Runtime |
| JWT (tự implement) | - | Xác thực stateless bằng HMAC-SHA256 |

### 3.2 Frontend

| Công nghệ | Phiên bản | Mục đích |
|---|---|---|
| Node.js + Express | ^5.2.1 | Serve static files |
| Axios | ^1.13.6 | HTTP client (dự phòng) |
| Dotenv | ^16.4.7 | Load biến môi trường |
| HTML5 / CSS3 | - | Giao diện |
| Vanilla JavaScript | ES6+ | Logic phía client |
| Swiper.js | CDN | Slider/carousel |
| Font Awesome | CDN | Icon |

### 3.3 DevOps / Deployment

| Công cụ | Mục đích |
|---|---|
| Docker | Containerize backend |
| Maven Wrapper (`mvnw`) | Build backend |
| Render.com | Hosting backend (theo script.js) |

---

## 4. Kiến Trúc Hệ Thống

```
┌──────────────────────────────────────────────────────────────┐
│                         CLIENT BROWSER                        │
│  HTML Pages (menu, course, lesson, cart, admin, profile...) │
│  Vanilla JS (fetch API) → localStorage (JWT Token)          │
└──────────────────────┬───────────────────────────────────────┘
                       │ HTTP REST (port 5000 → proxy to 8080)
                       ▼
┌──────────────────────────────────────────────────────────────┐
│              FRONTEND SERVER (Express.js : 5000)             │
│  Serve static HTML/CSS/JS từ thư mục public/ và src/        │
└──────────────────────┬───────────────────────────────────────┘
                       │ fetch() call đến API
                       ▼
┌──────────────────────────────────────────────────────────────┐
│          BACKEND API (Spring Boot : 8080)                    │
│                                                              │
│  SecurityConfig → JwtAuthenticationFilter                    │
│       ↓                                                      │
│  REST Controllers (/api/*)                                   │
│       ↓                                                      │
│  Service Layer (Business Logic)                              │
│       ↓                                                      │
│  Repository Layer (Spring Data JPA)                          │
│       ↓                                                      │
└──────────────────────┬───────────────────────────────────────┘
                       │ JDBC
                       ▼
┌──────────────────────────────────────────────────────────────┐
│              MySQL DATABASE (webkhoahocon)                   │
│  12 bảng: users, roles, permissions, role_permissions,       │
│  user_role, categories, courses, lessons, enrollment,        │
│  lesson_progress, orders, order_details, wishlist            │
└──────────────────────────────────────────────────────────────┘
                       │ HTTPS API call
                       ▼
┌──────────────────────────────────────────────────────────────┐
│              MoMo Payment Gateway (External)                 │
│  - Tạo link thanh toán                                       │
│  - IPN Callback → xác nhận đơn hàng                         │
└──────────────────────────────────────────────────────────────┘
```

---

## 5. Cơ Sở Dữ Liệu

### 5.1 Danh sách bảng

| Bảng | Mô tả | Các cột chính |
|---|---|---|
| `users` | Tài khoản người dùng | UserID, UserName, password, email, status, CreateTime |
| `roles` | Vai trò hệ thống | RoleID, RoleName (Admin/Student/Teacher) |
| `permissions` | Quyền hạn | PermissionID, PermissionName, description |
| `role_permissions` | Gán quyền cho vai trò | RolePermissionID, RoleID, PermissionID |
| `user_role` | Gán vai trò cho user | UserRoleID, UserID, RoleID |
| `categories` | Danh mục khóa học | CategoryID, CategoryName, ParentID (tự tham chiếu) |
| `courses` | Khóa học | CourseID, CourseName, description, CategoryID, price, CreatedAt, imag |
| `lessons` | Bài học | LessonID, CourseID, LessonTitle, videourl, Duration, OrderIndex |
| `enrollment` | Đăng ký khóa học | EnrollmentID, UserID, CourseID, EnrollmentDate, CompletionStatus, CurrentLessonID |
| `lesson_progress` | Tiến độ xem video | ProgressID, EnrollmentID, LessonID, WatchedPercentage, IsCompleted, LastWatchedAt |
| `orders` | Đơn hàng | OrderID, UserID, OrderDate, TotalAmount, Status (PENDING/SUCCESS/FAILED), notes |
| `order_details` | Chi tiết đơn hàng | OrderDetailID, OrderID, CourseID |
| `wishlist` | Danh sách yêu thích | WishlistID, UserID, CourseID, CreatedAt |

### 5.2 Sơ đồ quan hệ (ERD đơn giản)

```
users ──< user_role >── roles ──< role_permissions >── permissions
  │
  ├──< enrollment >── courses ──< lessons
  │         │
  │         └──< lesson_progress
  │
  ├──< orders ──< order_details >── courses
  │
  └──< wishlist >── courses

categories ──< courses (CategoryID FK)
categories (tự tham chiếu qua ParentID)
```

### 5.3 Dữ liệu mẫu

| Bảng | Số bản ghi mẫu |
|---|---|
| users | 8 users (1 Admin, 7 Student) |
| roles | 3 (Admin, Student, Teacher) |
| categories | 6 (Toán học, Anh văn, Văn học, Thiết kế, Nấu ăn, Lập trình) |
| courses | 5 khóa học |
| lessons | 14 bài học (video mp4) |
| enrollment | 5 bản ghi |
| lesson_progress | 2 bản ghi |
| orders | 4 đơn hàng |

---

## 6. Backend – API Endpoints

### 6.1 Authentication (`/api/auth`)

| Method | Endpoint | Phân quyền | Chức năng |
|---|---|---|---|
| POST | `/api/auth/login` | Public | Đăng nhập, trả JWT token |
| POST | `/api/auth/register` | Public | Đăng ký tài khoản (mặc định role Student) |
| POST | `/api/auth/users/checklogin` | Public | Kiểm tra đăng nhập |
| GET | `/api/auth/users/non-admins/count` | ADMIN | Đếm số user không phải admin |

### 6.2 Courses (`/api/courses`)

| Method | Endpoint | Phân quyền | Chức năng |
|---|---|---|---|
| GET | `/api/courses` | Public | Lấy tất cả khóa học |
| GET | `/api/courses/with-enrollment-count` | Public | Khóa học kèm số học viên |
| GET | `/api/courses/search` | Public | Tìm kiếm/lọc khóa học (categoryId, keyword, minPrice, maxPrice, sortBy) |
| GET | `/api/courses/{id}` | Public | Lấy chi tiết khóa học |
| GET | `/api/courses/{id}/with-enrollment-count` | Public | Chi tiết + số học viên |
| GET | `/api/courses/category/{categoryId}` | Public | Khóa học theo danh mục |
| POST | `/api/courses` | ADMIN | Tạo khóa học mới |
| PUT | `/api/courses/{id}` | ADMIN | Cập nhật khóa học |
| DELETE | `/api/courses/{id}` | ADMIN | Xóa khóa học |

### 6.3 Categories (`/api/categories`)

| Method | Endpoint | Phân quyền | Chức năng |
|---|---|---|---|
| GET | `/api/categories` | Public | Lấy tất cả danh mục |
| GET | `/api/categories/{id}` | Public | Lấy danh mục theo ID |
| POST | `/api/categories` | ADMIN | Tạo danh mục |
| PUT | `/api/categories/{id}` | ADMIN | Cập nhật danh mục |
| DELETE | `/api/categories/{id}` | ADMIN | Xóa danh mục |

### 6.4 Lessons (`/api/lessons`)

| Method | Endpoint | Phân quyền | Chức năng |
|---|---|---|---|
| GET | `/api/lessons` | Public | Lấy tất cả bài học |
| GET | `/api/lessons/{id}` | Public | Lấy bài học theo ID |
| POST | `/api/lessons` | ADMIN | Tạo bài học |
| PUT | `/api/lessons/{id}` | ADMIN | Cập nhật bài học |
| DELETE | `/api/lessons/{id}` | ADMIN | Xóa bài học |

### 6.5 Enrollments (`/api/enrollments`)

| Method | Endpoint | Phân quyền | Chức năng |
|---|---|---|---|
| GET | `/api/enrollments` | ADMIN | Xem toàn bộ enrollment |
| GET | `/api/enrollments/{id}` | ADMIN/Chủ sở hữu | Xem enrollment theo ID |
| GET | `/api/enrollments/user/{userId}` | ADMIN/Chủ sở hữu | Enrollment của 1 user |
| GET | `/api/enrollments/course/{courseId}` | ADMIN | Enrollment theo khóa học |
| GET | `/api/enrollments/user/{userId}/course/{courseId}` | ADMIN/Chủ sở hữu | Kiểm tra đăng ký |
| POST | `/api/enrollments` | BLOCKED | Bị chặn - chỉ tạo qua thanh toán thành công |
| PUT | `/api/enrollments/{id}` | ADMIN | Cập nhật enrollment |
| DELETE | `/api/enrollments/{id}` | ADMIN | Xóa enrollment |

### 6.6 Lesson Progress (`/api/lesson-progress`)

| Method | Endpoint | Phân quyền | Chức năng |
|---|---|---|---|
| GET | `/api/lesson-progress/enrollment/{enrollmentId}` | Authenticated | Tiến độ theo enrollment |
| POST | `/api/lesson-progress` | Authenticated | Tạo/cập nhật tiến độ |

### 6.7 Payment – MoMo (`/api/payment/momo`)

| Method | Endpoint | Phân quyền | Chức năng |
|---|---|---|---|
| POST | `/api/payment/momo/create` | STUDENT | Tạo link thanh toán MoMo |
| GET | `/api/payment/momo/callback` | Public | Xử lý redirect sau thanh toán |
| POST | `/api/payment/momo/ipn` | Public | Nhận IPN callback từ MoMo |

### 6.8 Orders (`/api/orders`)

| Method | Endpoint | Phân quyền | Chức năng |
|---|---|---|---|
| GET | `/api/orders` | Authenticated | Lấy tất cả đơn hàng |
| GET | `/api/orders/{id}` | Authenticated | Lấy đơn hàng theo ID |
| GET | `/api/orders/user/{userId}` | Authenticated | Đơn hàng của user |

### 6.9 Wishlist (`/api/wishlists`)

| Method | Endpoint | Phân quyền | Chức năng |
|---|---|---|---|
| GET | `/api/wishlists` | ADMIN | Xem toàn bộ wishlist |
| GET | `/api/wishlists/{id}` | ADMIN/Chủ sở hữu | Xem wishlist theo ID |
| GET | `/api/wishlists/user/{userId}` | ADMIN/Chủ sở hữu | Wishlist của user |
| GET | `/api/wishlists/user/{userId}/course/{courseId}` | ADMIN/Chủ sở hữu | Kiểm tra yêu thích |
| POST | `/api/wishlists` | Authenticated | Thêm vào yêu thích |
| PUT | `/api/wishlists/{id}` | ADMIN/Chủ sở hữu | Cập nhật |
| DELETE | `/api/wishlists/{id}` | ADMIN/Chủ sở hữu | Xóa khỏi yêu thích |

### 6.10 Các Endpoints Admin Khác

| Nhóm | Base URL | Phân quyền |
|---|---|---|
| Users | `/api/users/**` | ADMIN |
| Roles | `/api/roles/**` | ADMIN |
| Permissions | `/api/permissions/**` | ADMIN |
| Role-Permissions | `/api/role-permissions/**` | ADMIN |
| User-Roles | `/api/user-roles/**` | ADMIN |
| Reviews | `/api/reviews/**` | Public (GET), STUDENT (POST), Authenticated (DELETE) |
| Video Assets | `/api/videos/**` | Public |

---

## 7. Backend – Phân Tích Chi Tiết Từng Layer

### 7.1 Model Layer (Entities)

| Class | Bảng DB | Quan hệ |
|---|---|---|
| `User` | users | OneToMany: UserRole, Enrollment, Order, Wishlist |
| `Course` | courses | ManyToOne: Category; OneToMany: Lesson, Enrollment, OrderDetail, Wishlist |
| `Category` | categories | Không có parent trong entity |
| `Lesson` | lessons | ManyToOne: Course; OneToMany: LessonProgress |
| `Enrollment` | enrollment | ManyToOne: User, Course, Lesson (currentLesson); OneToMany: LessonProgress |
| `LessonProgress` | lesson_progress | ManyToOne: Enrollment, Lesson |
| `Order` | orders | ManyToOne: User; OneToMany: OrderDetail; Enum: PENDING/SUCCESS/FAILED |
| `OrderDetail` | order_details | ManyToOne: Order, Course |
| `Wishlist` | wishlist | ManyToOne: User, Course |
| `Role` | roles | OneToMany: UserRole, RolePermission |
| `Permission` | permissions | OneToMany: RolePermission |
| `RolePermission` | role_permissions | ManyToOne: Role, Permission |
| `UserRole` | user_role | ManyToOne: User, Role |

### 7.2 Security Layer

**File:** `SecurityConfig.java` + `JwtAuthenticationFilter.java` + `JwtTokenService.java`

- **JWT tự triển khai** (không dùng thư viện bên ngoài): Encode/Sign bằng HMAC-SHA256, sử dụng `javax.crypto.Mac`
- **Token payload chứa:** `userId`, `email`, `role`, `access`, `iat`, `exp`
- **Thời hạn token mặc định:** 24 giờ (86400000ms, configurable qua env)
- **Phân quyền 3 cấp:** Admin, Student, Teacher
- **CORS:** Chỉ cho phép `http://localhost:5000` (configurable)
- **Password hashing:** BCrypt

**Luồng xác thực:**
```
Request → JwtAuthenticationFilter → parseAuthorizationHeader()
        → Verify signature (HMAC-SHA256)
        → Check expiry
        → Set SecurityContext
        → Controller → kiểm tra role bổ sung
```

### 7.3 Service Layer – Điểm nổi bật

**`PaymentService.java`** (file lớn nhất, 533 dòng):
- Tạo đơn hàng MoMo theo luồng chuẩn: Validate → Tạo Order DB → Gọi MoMo API → Trả payUrl
- Xử lý callback/IPN: Verify chữ ký HMAC → Cập nhật status Order → Tự động tạo Enrollment
- **Scheduled job:** Tự động expire các đơn PENDING quá 30 phút (configurable)
- **Thread-safe:** Method `createMomoPayment` được `synchronized`

**`AuthServiceImpl.java`:**
- Đăng ký: Kiểm tra email/username trùng → Hash password BCrypt → Gán role Student mặc định
- Đăng nhập: Verify password BCrypt → Sinh JWT token kèm role/access

### 7.4 Config Layer

| File | Chức năng |
|---|---|
| `SecurityConfig.java` | Cấu hình Spring Security, CORS, filter chain, phân quyền endpoint |
| `JwtTokenService.java` | Sinh/parse/verify JWT token tự implement |
| `JwtAuthenticationFilter.java` | Filter đọc header Authorization, set SecurityContext |
| `MomoConfig.java` | Đọc cấu hình MoMo (partnerCode, accessKey, secretKey, endpoint, ...) |
| `GlobalExceptionHandler.java` | Xử lý exception toàn cục, trả về response JSON chuẩn |

---

## 8. Frontend – Phân Tích Chi Tiết

### 8.1 Danh sách trang HTML

| File HTML | Chức năng |
|---|---|
| `menu.html` | Trang chủ (slider, danh mục, tiếp tục học) |
| `login.html` | Đăng nhập |
| `register.html` | Đăng ký |
| `course.html` | Danh sách khóa học đã mua |
| `course-detail.html` | Chi tiết một khóa học |
| `category.html` | Khóa học theo danh mục, tìm kiếm, lọc |
| `lesson.html` | Xem video bài học, theo dõi tiến độ |
| `cart.html` | Giỏ hàng, thanh toán MoMo |
| `wishlist.html` | Danh sách yêu thích |
| `profile.html` | Thông tin tài khoản |
| `admin.html` | Trang quản trị (Admin) |
| `payment-result.html` | Kết quả thanh toán sau callback MoMo |
| `index.html` | Redirect đến menu.html |

### 8.2 Danh sách file JavaScript

| File JS | Chức năng |
|---|---|
| `script.js` | Global: auth header, category menu, slider Swiper, continue learning |
| `login.js` | Xử lý form đăng nhập, lưu JWT vào localStorage |
| `register.js` | Xử lý form đăng ký |
| `logout.js` | Xóa session localStorage, redirect về login |
| `course.js` | Hiển thị danh sách khóa học đã mua theo user |
| `course-detail.js` | Chi tiết khóa học, kiểm tra enrollment, thêm wishlist |
| `category.js` | Lọc khóa học theo danh mục/keyword/giá/sắp xếp |
| `lesson.js` | Video player, ghi nhận tiến độ, điều hướng bài học |
| `cart.js` | Quản lý giỏ hàng, gọi API tạo thanh toán MoMo |
| `wishlist.js` | Hiển thị và xóa wishlist |
| `profile.js` | Hiển thị thông tin user, enrollment, tiến độ |
| `admin.js` | CRUD users, courses, categories, orders, enrollments (Dashboard) |
| `payment-result.js` | Đọc query params callback MoMo, hiển thị kết quả |
| `toast-message.js` | Component toast notification toàn cục |

### 8.3 Danh sách file CSS

| File CSS | Phạm vi |
|---|---|
| `style.css` | Global (23KB) |
| `admin.css` | Trang admin (25KB) |
| `admin-responsive.css` | Responsive cho admin |
| `course.css` | Trang khóa học |
| `course-responsive.css` | Responsive khóa học |
| `lesson.css` | Trang bài học |
| `login.css` | Trang đăng nhập |
| `login-responsive.css` | Responsive đăng nhập |
| `register.css` | Trang đăng ký |
| `payment-result.css` | Trang kết quả thanh toán |
| `payment-responsive.css` | Responsive thanh toán |
| `responsive.css` | Global responsive |
| `toast-message.css` | Toast notification |

### 8.4 Quản lý Authentication ở Frontend

```
Đăng nhập thành công → Lưu vào localStorage:
  - authToken       : JWT token
  - authTokenType   : "Bearer"
  - authTokenExpiresAt : timestamp hết hạn (ms)
  - authHeader      : "Bearer <token>"
  - loggedInUser    : { id, username, email, role, access }

Mỗi API call → getAuthHeader() → gắn vào header Authorization
isAuthExpired() → so sánh Date.now() với authTokenExpiresAt
Đăng xuất → xóa hết localStorage keys trên
```

### 8.5 API Base URL

- **Production:** `https://khoahoconl.onrender.com` (deploy trên Render.com)
- **Local override:** `localStorage.setItem('apiBaseUrl', 'http://localhost:8080')`

---

## 9. Luồng Nghiệp Vụ Chính

### 9.1 Luồng Đăng ký → Học khóa học

```
1. User đăng ký (POST /api/auth/register)
   → Tạo User với role=Student
   
2. User đăng nhập (POST /api/auth/login)
   → Nhận JWT token
   
3. Duyệt danh mục/tìm kiếm (GET /api/categories, /api/courses/search)
   
4. Xem chi tiết khóa học (GET /api/courses/{id}/with-enrollment-count)
   → Kiểm tra đã đăng ký chưa (GET /api/enrollments/user/{id}/course/{id})
   
5. Thêm vào giỏ hàng (localStorage)
   
6. Thanh toán qua MoMo (POST /api/payment/momo/create)
   → Tạo Order PENDING + gọi MoMo API → trả payUrl
   → Redirect user đến trang thanh toán MoMo
   
7. MoMo gọi IPN callback (POST /api/payment/momo/ipn)
   → Verify chữ ký → Cập nhật Order SUCCESS
   → Tự động tạo Enrollment
   
8. User redirect về /payment-result.html
   → Hiển thị kết quả thanh toán
   
9. User vào lesson.html → xem video
   → Ghi nhận tiến độ (POST /api/lesson-progress)
```

### 9.2 Luồng Auto-Expire Pending Orders

```
@Scheduled (mỗi 60 giây):
  → Tìm các Order PENDING tạo trước 30 phút
  → Cập nhật Status = FAILED
  → Ghi log
```

### 9.3 Luồng Quản trị Admin

```
Admin đăng nhập → /admin.html
  ├── Dashboard: thống kê user, khóa học, doanh thu
  ├── Quản lý User: xem danh sách, thay đổi role
  ├── Quản lý Khóa học: CRUD courses, lessons
  ├── Quản lý Danh mục: CRUD categories
  ├── Quản lý Đơn hàng: xem orders, order details
  └── Quản lý Enrollment: xem, cập nhật tiến độ học viên
```

---

## 10. Điểm Mạnh & Điểm Cần Cải Thiện

### ✅ Điểm Mạnh

1. **Phân tầng rõ ràng:** Controller → Service Interface → ServiceImpl → Repository, tuân thủ nguyên tắc SOLID
2. **Bảo mật tốt:** JWT tự implement không phụ thuộc thư viện, CORS cấu hình đúng, BCrypt password
3. **Phân quyền chi tiết:** Admin/Student/Teacher + kiểm tra chủ sở hữu tại controller
4. **Enrollment bảo vệ:** Không thể tạo enrollment thủ công, chỉ qua thanh toán thành công
5. **Auto-expire:** Tự động xử lý đơn hàng PENDING quá hạn
6. **Social Proof API:** Endpoint trả về số học viên kèm theo khóa học
7. **Docker hóa:** Backend có Dockerfile sẵn sàng deploy
8. **Tìm kiếm linh hoạt:** Filter theo danh mục, keyword, giá, sort

### ⚠️ Điểm Cần Cải Thiện

1. **JWT thiếu thư viện chuẩn:** Tự implement JWT có thể bỏ sót edge case, nên dùng `jjwt` hoặc `nimbus-jose-jwt`
2. **Frontend không có framework:** Vanilla JS thuần với nhiều file lớn (admin.js ~65KB) khó bảo trì
3. **Không có Pagination:** Các endpoint GET trả về toàn bộ danh sách, nguy cơ performance khi data lớn
4. **resolve Order bằng scan toàn bộ:** `PaymentService.resolveOrderByMomoOrderId()` duyệt hết toàn bộ Orders thay vì query DB
5. **Thiếu Unit Test:** Thư mục `test/` có vẻ rỗng
6. **Không có Swagger/OpenAPI:** Thiếu tài liệu API tự động
7. **Image path cứng:** URL ảnh khóa học là đường dẫn tương đối `src/assets/img/...`
8. **CORS chỉ cho localhost:** Cần cập nhật khi deploy lên production domain khác
9. **Typo trong DB:** Cột ảnh tên là `imag` (thiếu `e`)

---

## 11. Biến Môi Trường

### Backend (`application.properties` / Docker ENV)

| Biến | Mặc định | Mô tả |
|---|---|---|
| `MYSQLHOST` | localhost | Host MySQL |
| `MYSQLPORT` | 3306 | Port MySQL |
| `MYSQLDATABASE` | webkhoahocon | Tên database |
| `MYSQLUSER` | root | Username MySQL |
| `MYSQLPASSWORD` | 123456 | Password MySQL |
| `PORT` | 8080 | Port ứng dụng |
| `JWT_SECRET` | (mặc định yếu) | Secret key JWT – **BẮT BUỘC ĐỔI khi production** |
| `JWT_EXPIRATION_MS` | 86400000 | Thời hạn token (ms), mặc định 24h |
| `MOMO_PARTNER_CODE` | MOMO | Mã đối tác MoMo |
| `MOMO_ACCESS_KEY` | F8BBA842ECF85 | Access Key MoMo (sandbox) |
| `MOMO_SECRET_KEY` | K951B6PE1waDMi640xX08PD3vg6EkVlz | Secret Key MoMo (sandbox) |
| `MOMO_ENDPOINT` | https://test-payment.momo.vn/... | URL API MoMo |
| `MOMO_REDIRECT_URL` | http://localhost:5000/payment-result.html | URL redirect sau thanh toán |
| `MOMO_IPN_URL` | http://localhost:8080/api/payment/momo/ipn | URL nhận IPN từ MoMo |
| `PAYMENT_PENDING_TIMEOUT_MINUTES` | 30 | Thời gian timeout đơn hàng PENDING |

### Frontend (`.env`)

| Biến | Mặc định | Mô tả |
|---|---|---|
| `PORT` | 5000 | Port Express server |

---

## 12. Hướng Dẫn Chạy Local

### Backend
```bash
cd BackEnd_SpringBoot

# Đảm bảo MySQL đang chạy với DB "webkhoahocon"
# Import file DataSpringBoots_BE.sql để có dữ liệu mẫu

./mvnw spring-boot:run
# hoặc
./mvnw clean package && java -jar target/*.jar
```

### Frontend
```bash
cd FrontEnd
npm install
npm start
# Server chạy tại http://localhost:5000
```

### Sử dụng Docker (Backend)
```bash
cd BackEnd_SpringBoot
docker build -t khoahoc-backend .
docker run -p 8080:8080 \
  -e MYSQLHOST=host.docker.internal \
  -e MYSQLPASSWORD=123456 \
  -e JWT_SECRET=your-secret-key \
  khoahoc-backend
```

---

## 13. Tóm Tắt Số Liệu Project

| Chỉ số | Số lượng |
|---|---|
| Tổng file Java Backend | ~83 files |
| Controllers | 17 |
| Services (Interface + Impl) | 32 (16 cặp + PaymentService) |
| Repositories | 14 |
| Entity Models | 14 |
| DTO classes | 13 |
| Trang HTML | 13 |
| File JavaScript | 14 |
| File CSS | 13 |
| Bảng Database | 13 |
| API Endpoints (ước tính) | ~60+ |
| Dòng code Java (ước tính) | ~3,000+ |
| Dòng code JS (ước tính) | ~5,000+ |

---

*Phân tích được thực hiện bởi Antigravity AI – 25/05/2026*
