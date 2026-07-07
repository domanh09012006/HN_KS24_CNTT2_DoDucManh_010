# 📋 SRS – Software Requirements Specification
## Hệ thống Core Banking (Ngân hàng lõi)

---

> **Phiên bản:** 1.0.0
> **Ngày tạo:** 07/07/2026
> **Tác giả:** Đỗ Đức Mạnh – PTIT-HN-214
> **Lớp:** HN-KS24-CNTT2
> **Dự án:** CoreBanking – Spring Boot REST API

---

## Mục lục

1. [Giới thiệu](#1-giới-thiệu)
2. [Tổng quan hệ thống](#2-tổng-quan-hệ-thống)
3. [Kiến trúc hệ thống](#3-kiến-trúc-hệ-thống)
4. [Mô hình dữ liệu (ERD)](#4-mô-hình-dữ-liệu-erd)
5. [Yêu cầu chức năng](#5-yêu-cầu-chức-năng)
6. [Luồng xác thực JWT](#6-luồng-xác-thực-jwt)
7. [Luồng KYC – Chuyển tiền quốc tế](#7-luồng-kyc--chuyển-tiền-quốc-tế)
8. [Đặc tả API](#8-đặc-tả-api)
9. [Xử lý ngoại lệ](#9-xử-lý-ngoại-lệ)
10. [Yêu cầu phi chức năng](#10-yêu-cầu-phi-chức-năng)
11. [Công nghệ sử dụng](#11-công-nghệ-sử-dụng)
12. [Cấu trúc dự án](#12-cấu-trúc-dự-án)

---

## 1. Giới thiệu

### 1.1 Mục đích tài liệu

Tài liệu này mô tả đầy đủ các yêu cầu phần mềm (Software Requirements Specification – SRS) cho hệ thống **Core Banking** – một ứng dụng backend ngân hàng lõi được xây dựng bằng **Spring Boot 3.2.4**.

Tài liệu bao gồm:
- Kiến trúc phân lớp hệ thống
- Mô hình dữ liệu (ERD)
- Luồng xác thực JWT
- Luồng kiểm tra KYC cho chuyển tiền quốc tế
- Đặc tả chi tiết từng API endpoint
- Quy tắc xử lý ngoại lệ toàn cục

### 1.2 Phạm vi hệ thống

Hệ thống Core Banking cung cấp:
- **Quản lý tài khoản khách hàng** (đăng ký, đăng nhập)
- **Quản lý tài khoản ngân hàng** (xem danh sách)
- **Chuyển tiền quốc tế** (Cross-border Transfer) với kiểm tra quy định **eKYC** chống rửa tiền (AML)

### 1.3 Định nghĩa & Từ viết tắt

| Từ viết tắt | Ý nghĩa |
|------------|---------|
| **SRS** | Software Requirements Specification |
| **KYC** | Know Your Customer – Xác minh danh tính khách hàng |
| **AML** | Anti-Money Laundering – Chống rửa tiền |
| **JWT** | JSON Web Token – Token xác thực không trạng thái |
| **API** | Application Programming Interface |
| **DTO** | Data Transfer Object |
| **JPA** | Jakarta Persistence API |
| **BCrypt** | Thuật toán mã hoá mật khẩu một chiều |
| **CCCD** | Căn cước công dân |
| **VND** | Đồng Việt Nam |
| **USD** | Đô la Mỹ |

---

## 2. Tổng quan hệ thống

### 2.1 Bối cảnh nghiệp vụ

Theo email từ Giám đốc Tuân thủ (Compliance Director):

> *"Hi Dev team, theo quy định phòng chống rửa tiền quốc tế, chúng ta cần siết chặt luồng Chuyển tiền Quốc tế (Cross-border Transfer). Mỗi khách hàng sẽ có một trạng thái KYC: UNVERIFIED, PENDING, VERIFIED. Logic bắt buộc: Khách hàng chỉ được phép thực hiện giao dịch chuyển khoản quốc tế trên $1.000 nếu trạng thái KYC của họ đã là VERIFIED."*

### 2.2 Actors (Tác nhân)

| Tác nhân | Mô tả |
|---------|-------|
| **Khách hàng (Customer)** | Người dùng cuối, đăng ký và sử dụng dịch vụ ngân hàng |
| **Hệ thống Backend** | Spring Boot API server xử lý logic nghiệp vụ |
| **Cơ sở dữ liệu** | MySQL lưu trữ dữ liệu khách hàng và tài khoản |
| **Compliance Team** | Đội ngũ tuân thủ quy định, đặt ra quy tắc KYC |

---

## 3. Kiến trúc hệ thống

### 3.1 Sơ đồ kiến trúc phân lớp

![Kiến trúc hệ thống CoreBanking](docs/images/architecture_diagram.png)

*Hình 1: Kiến trúc phân lớp của hệ thống CoreBanking*

### 3.2 Mô tả các lớp

Hệ thống được tổ chức theo kiến trúc **MVC + Layered Architecture**:

```
[CLIENT] → [SECURITY: JwtFilter + Spring Security]
         → [CONTROLLER: Auth / BankAccount / CrossBorderTransfer]
         → [SERVICE: AuthService / CrossBorderTransferService]
         → [REPOSITORY: CustomerRepository / BankAccountRepository]
         → [DATABASE: MySQL core_banking]

[CROSS-CUTTING] GlobalExceptionHandler:
  → 400 Validation Error
  → 401 Auth Error
  → 403 KYC Blocked
  → 404 Not Found
  → 500 Server Error
```

---

## 4. Mô hình dữ liệu (ERD)

### 4.1 Entity Relationship Diagram

![ERD – Mô hình quan hệ thực thể](docs/images/erd_diagram.png)

*Hình 2: ERD – Quan hệ giữa các bảng trong cơ sở dữ liệu*

### 4.2 Bảng `customers`

| Cột | Kiểu dữ liệu | Ràng buộc | Mô tả |
|-----|-------------|-----------|-------|
| `id` | BIGINT | PK, AUTO_INCREMENT | Định danh duy nhất |
| `full_name` | VARCHAR(100) | NOT NULL | Họ và tên đầy đủ |
| `email` | VARCHAR(100) | UNIQUE | Địa chỉ email (dùng để đăng nhập) |
| `password` | VARCHAR(100) | — | Mật khẩu đã mã hoá BCrypt |
| `phone_number` | VARCHAR(20) | UNIQUE, NOT NULL | Số điện thoại |
| `identity_number` | VARCHAR(20) | UNIQUE, NOT NULL | Số CMND/CCCD |
| `date_of_birth` | DATE | — | Ngày sinh |
| `address` | VARCHAR(255) | — | Địa chỉ thường trú |
| `status` | ENUM | NOT NULL | ACTIVE, INACTIVE, BLOCKED |
| **`kyc_status`** | **ENUM** | **NOT NULL, DEFAULT UNVERIFIED** | **UNVERIFIED, PENDING, VERIFIED** |
| `role` | VARCHAR(50) | — | CUSTOMER, ADMIN |

### 4.3 Bảng `bank_accounts`

| Cột | Kiểu dữ liệu | Ràng buộc | Mô tả |
|-----|-------------|-----------|-------|
| `id` | BIGINT | PK, AUTO_INCREMENT | Định danh duy nhất |
| `account_number` | VARCHAR(50) | UNIQUE, NOT NULL | Số tài khoản ngân hàng |
| `balance` | DECIMAL(19,4) | NOT NULL, DEFAULT 0 | Số dư tài khoản |
| `currency` | VARCHAR(10) | NOT NULL, DEFAULT VND | Đơn vị tiền tệ |
| `account_type` | ENUM | NOT NULL | CHECKING, SAVINGS, CREDIT |
| `status` | ENUM | NOT NULL | ACTIVE, LOCKED, CLOSED |
| `created_at` | DATETIME | AUTO | Thời gian tạo tài khoản |
| `customer_id` | BIGINT | FK → customers.id | Khách hàng sở hữu tài khoản |

### 4.4 Quan hệ

```
Customer (1) ──────────── (N) BankAccount
@ManyToOne(FetchType.LAZY)
FK: bank_accounts.customer_id → customers.id
```

### 4.5 Enum KycStatus

```
KycStatus:
  UNVERIFIED → Chưa xác minh. Mặc định khi đăng ký. Chuyển tiền QT > $1000 bị từ chối.
  PENDING    → Đã nộp hồ sơ, chờ duyệt. Chuyển tiền QT > $1000 vẫn bị từ chối.
  VERIFIED   → Đã xác minh. Được phép mọi giao dịch chuyển tiền quốc tế.
```

---

## 5. Yêu cầu chức năng

### UC-01: Đăng ký tài khoản khách hàng

| Mục | Chi tiết |
|-----|---------|
| **ID** | UC-01 |
| **Endpoint** | POST /api/v1/auth/register |
| **Actor** | Khách hàng chưa có tài khoản |
| **Luồng chính** | 1. Client gửi thông tin → 2. Validate → 3. BCrypt mật khẩu → 4. Tạo Customer với kycStatus=UNVERIFIED → 5. Lưu DB |
| **Exception** | Email đã tồn tại → 400 Bad Request |
| **Kết quả** | Customer mới với KYC = UNVERIFIED |

### UC-02: Đăng nhập nhận JWT Token

| Mục | Chi tiết |
|-----|---------|
| **ID** | UC-02 |
| **Endpoint** | POST /api/v1/auth/login |
| **Actor** | Khách hàng đã đăng ký |
| **Luồng chính** | 1. Gửi email + password → 2. AuthenticationManager xác thực → 3. Tạo JWT (10 giờ) → 4. Trả về token |
| **Exception** | Sai thông tin → 401 Unauthorized |

### UC-03: Xem danh sách tài khoản ngân hàng

| Mục | Chi tiết |
|-----|---------|
| **ID** | UC-03 |
| **Endpoint** | GET /api/v1/bankAccounts |
| **Authorization** | Bearer Token bắt buộc |
| **Exception** | Token không hợp lệ → 401 Unauthorized |

### UC-04: Chuyển tiền quốc tế (KYC)

| Mục | Chi tiết |
|-----|---------|
| **ID** | UC-04 |
| **Endpoint** | POST /api/v1/transfers/cross-border |
| **Authorization** | Bearer Token bắt buộc |
| **Business Rule** | amount (quy đổi USD) > $1.000 → bắt buộc KYC = VERIFIED |
| **Exception KYC** | UNVERIFIED/PENDING + amount > $1000 → 403 Forbidden |
| **Exception 404** | Tài khoản nguồn không tồn tại → 404 Not Found |

---

## 6. Luồng xác thực JWT

### 6.1 Sequence Diagram

![Sequence Diagram – Luồng xác thực JWT](docs/images/auth_sequence_diagram.png)

*Hình 3: Luồng xác thực JWT – từ Login đến Protected Request*

### 6.2 Cấu hình JWT

| Thông số | Giá trị |
|---------|--------|
| Thuật toán ký | HMAC-SHA256 (HS256) |
| Thời gian hiệu lực | 10 giờ (36.000.000 ms) |
| Payload | sub (email), roles, iat, exp |
| Header | Authorization: Bearer token |

### 6.3 Luồng chi tiết

```
LOGIN:
  POST /api/v1/auth/login {email, password}
  → AuthService xác thực qua AuthenticationManager
  → JwtUtil.generateToken(userDetails)
  → Response: {token: "eyJhbGci..."}

PROTECTED REQUEST:
  Request + Header: "Authorization: Bearer eyJhbGci..."
  → JwtAuthenticationFilter.doFilterInternal()
    ├─ Extract token
    ├─ JwtUtil.extractUsername(token) → email
    ├─ Load UserDetails từ DB
    └─ JwtUtil.validateToken() → true/false
  → Hợp lệ: SecurityContext.setAuthentication() → vào Controller
  → Không hợp lệ: HTTP 401 Unauthorized
```

### 6.4 Route Authorization

| Route | Yêu cầu |
|-------|---------|
| /api/v1/auth/** | Public – Không cần Token |
| Mọi route còn lại | Authenticated – Cần Bearer Token |

---

## 7. Luồng KYC – Chuyển tiền quốc tế

### 7.1 Flowchart KYC

![Flowchart KYC](docs/images/kyc_flowchart.png)

*Hình 4: Flowchart kiểm tra KYC khi thực hiện lệnh chuyển tiền quốc tế*

### 7.2 Flowchart dạng chữ

```
[BẮT ĐẦU] Yêu cầu Chuyển tiền Quốc tế
    |
    v
[Bước 1] Xác thực tài khoản nguồn (fromAccountNumber)
    |
    v
[?] Tài khoản tồn tại?
   Không --> [BusinessException 404 Not Found] --> [KẾT THÚC - LỖI]
   Có   -->
    |
    v
[Bước 2] Lấy thông tin Customer từ BankAccount
    |
    v
[Bước 3] Quy đổi amount sang USD
    - Nếu currency = USD  → amountUSD = amount
    - Nếu currency = VND  → amountUSD = amount / 25.000
    - Nếu currency = khác → BusinessException 400
    |
    v
[?] amountUSD > $1.000?
   Không --> [Cho phép giao dịch] --> [HTTP 200 OK] --> [KẾT THÚC - OK]
   Có   -->
    |
    v
[Bước 4] Kiểm tra kycStatus của Customer
    |
    v
[?] kycStatus == VERIFIED?
   Có    --> [Cho phép giao dịch] --> [HTTP 200 OK] --> [KẾT THÚC - OK]
   Không -->
    |
    v
[kycStatus = UNVERIFIED hoặc PENDING]
    |
    v
[Ném KycNotVerifiedException]
    |
    v
[GlobalExceptionHandler bắt exception]
    |
    v
[HTTP 403 FORBIDDEN]
["Giao dịch bị từ chối do tài khoản chưa hoàn tất xác minh danh tính eKYC"]
[KẾT THÚC - LỖI]
```

### 7.3 Bảng quy tắc KYC

| KYC Status | Amount <= $1.000 | Amount > $1.000 | HTTP |
|-----------|----------------|----------------|------|
| UNVERIFIED | Cho phép | Từ chối | 200 / 403 |
| PENDING | Cho phép | Từ chối | 200 / 403 |
| VERIFIED | Cho phép | Cho phép | 200 / 200 |

### 7.4 Quy tắc quy đổi tiền tệ

| Đơn vị | Công thức |
|--------|----------|
| USD | amountUSD = amount |
| VND | amountUSD = amount / 25.000 |
| Khác | 400 Bad Request |

---

## 8. Đặc tả API

**Base URL:** http://localhost:8080/api/v1

**Response Format:**
```json
{
  "code": 200,
  "message": "Success",
  "data": {}
}
```

---

### 8.1 POST /api/v1/auth/register

**Authorization:** Không cần

**Request Body:**
```json
{
  "fullName": "Nguyễn Văn A",
  "email": "nguyenvana@example.com",
  "password": "matkhau123",
  "phoneNumber": "0912345678",
  "identityNumber": "001234567890",
  "dateOfBirth": "2000-01-15",
  "address": "123 Đường ABC, Hà Nội"
}
```

**Validation:**

| Field | Rule |
|-------|------|
| fullName | Không được trống |
| email | Không trống, đúng định dạng email |
| password | Tối thiểu 6 ký tự |
| phoneNumber | Regex: ^(0 hoặc +84)[0-9]{9}$ |
| identityNumber | Regex: ^[0-9]{9,12}$ |
| dateOfBirth | Phải là ngày trong quá khứ |
| address | Không được trống |

**Response 201:**
```json
{"code": 201, "message": "Register successfully", "data": null}
```

**Response 400:**
```json
{"code": 400, "message": "Email already in use", "data": null}
```

---

### 8.2 POST /api/v1/auth/login

**Authorization:** Không cần

**Request Body:**
```json
{"email": "nguyenvana@example.com", "password": "matkhau123"}
```

**Response 200:**
```json
{
  "code": 200,
  "message": "Login successful",
  "data": {"token": "eyJhbGciOiJIUzI1NiJ9..."}
}
```

**Response 401:**
```json
{"code": 401, "message": "Incorrect username or password", "data": null}
```

---

### 8.3 GET /api/v1/bankAccounts

**Authorization:** Bearer Token bắt buộc

**Response 200:**
```json
{
  "code": 200,
  "message": "Fetched all bank account successfully",
  "data": [
    {
      "id": 1,
      "accountNumber": "VCB-001-2024",
      "balance": 50000000.0000,
      "currency": "VND",
      "accountType": "CHECKING",
      "status": "ACTIVE",
      "createdAt": "2024-01-15T08:30:00"
    }
  ]
}
```

---

### 8.4 POST /api/v1/transfers/cross-border

**Authorization:** Bearer Token bắt buộc

**Request Body:**
```json
{
  "fromAccountNumber": "VCB-001-2024",
  "toAccountNumber": "SWIFT-UK-99887766",
  "amount": 1500.00,
  "currency": "USD",
  "description": "Thanh toán hợp đồng dịch vụ"
}
```

**Response 200 (KYC VERIFIED):**
```json
{
  "code": 200,
  "message": "Lệnh chuyển tiền quốc tế đã được khởi tạo thành công",
  "data": {
    "fromAccountNumber": "VCB-001-2024",
    "toAccountNumber": "SWIFT-UK-99887766",
    "amount": 1500.00,
    "currency": "USD",
    "amountInUsd": 1500.00,
    "status": "SUCCESS"
  }
}
```

**Response 403 (Vi phạm KYC):**
```json
{
  "code": 403,
  "message": "Giao dịch bị từ chối do tài khoản chưa hoàn tất xác minh danh tính eKYC",
  "data": null
}
```

**Response 404 (Tài khoản không tồn tại):**
```json
{"code": 404, "message": "Tài khoản nguồn không tồn tại: VCB-999", "data": null}
```

**Test Cases:**

| Scenario | KycStatus | Amount | Currency | Expected |
|----------|-----------|--------|----------|---------|
| Bình thường nhỏ | UNVERIFIED | 500 | USD | 200 OK |
| VND nhỏ | PENDING | 20,000,000 | VND | 200 OK (= $800) |
| Vượt ngưỡng, chưa KYC | UNVERIFIED | 1,500 | USD | 403 |
| Vượt ngưỡng, chờ duyệt | PENDING | 50,000,000 | VND | 403 (= $2000) |
| Vượt ngưỡng, đã KYC | VERIFIED | 5,000 | USD | 200 OK |
| Tài khoản không tồn tại | bất kỳ | bất kỳ | bất kỳ | 404 |
| Tiền tệ không hỗ trợ | bất kỳ | bất kỳ | EUR | 400 |

---

## 9. Xử lý ngoại lệ

### 9.1 Luồng Exception Handler

```
Exception trong Service/Controller
    |
    v
GlobalExceptionHandler (@RestControllerAdvice)
    |
    ├── KycNotVerifiedException   → HTTP 403 Forbidden
    ├── BusinessException          → HTTP (code trong exception)
    ├── MethodArgumentNotValidException → HTTP 400
    ├── AuthenticationException    → HTTP 401 Unauthorized
    └── Exception (Generic)        → HTTP 500 Internal Server Error
                                      (Không in Stack-trace ra console)
```

### 9.2 HTTP Status Code

| Code | Tên | Trường hợp |
|------|-----|-----------|
| 200 | OK | Thao tác thành công |
| 201 | Created | Đăng ký thành công |
| 400 | Bad Request | Dữ liệu không hợp lệ |
| 401 | Unauthorized | Sai mật khẩu / Token không hợp lệ |
| **403** | **Forbidden** | **Vi phạm KYC eKYC** |
| 404 | Not Found | Tài khoản không tồn tại |
| 500 | Internal Server Error | Lỗi không xác định |

### 9.3 Exception Class Hierarchy

```
RuntimeException
├── BusinessException (code: int, message: String)
│   → Dùng cho: Email trùng, sai mật khẩu, tài khoản không tồn tại
└── KycNotVerifiedException
    → Dùng cho: Vi phạm quy định eKYC → luôn HTTP 403
```

---

## 10. Yêu cầu phi chức năng

### 10.1 Bảo mật
- Mật khẩu mã hoá BCryptPasswordEncoder trước khi lưu
- JWT Token dùng HMAC-SHA256, hiệu lực 10 giờ
- CSRF tắt (Stateless JWT)
- Session không lưu server (STATELESS)
- Mọi endpoint ngoài /api/v1/auth/** phải xác thực

### 10.2 Hiệu năng
- FetchType.LAZY cho quan hệ @ManyToOne (tránh N+1 query)
- BigDecimal thay Double cho tính toán tiền tệ (tránh sai số)

### 10.3 Khả năng bảo trì
- Exception xử lý tập trung qua GlobalExceptionHandler
- Console không in Stack-trace cho lỗi nghiệp vụ
- Hằng số nghiệp vụ khai báo static final (KYC_THRESHOLD_USD, USD_TO_VND_RATE)

### 10.4 Khả năng mở rộng
- Tỷ giá hardcode (1 USD = 25.000 VND) → có thể tích hợp API tỷ giá thực
- Hỗ trợ USD và VND → mở rộng thêm EUR, GBP, JPY
- Có thể thêm logic trừ số dư thực khi mở rộng

---

## 11. Công nghệ sử dụng

| Thành phần | Công nghệ | Phiên bản |
|-----------|-----------|----------|
| Framework | Spring Boot | 3.2.4 |
| Ngôn ngữ | Java | 17 (GraalVM) |
| Build Tool | Gradle | 8.7 |
| Cơ sở dữ liệu | MySQL | 8.x |
| ORM | Spring Data JPA / Hibernate | — |
| Bảo mật | Spring Security + JJWT | 0.11.5 |
| Validation | Jakarta Bean Validation | — |
| Boilerplate | Lombok | — |
| Mã hoá | BCrypt | — |

---

## 12. Cấu trúc dự án

```
CoreBanking-main/
├── build.gradle
├── SRS.md                                ← Tài liệu này
└── src/main/java/com/banking/
    ├── CoreBankingApplication.java
    ├── advice/
    │   ├── ApiResponse.java
    │   └── GlobalExceptionHandler.java
    ├── controllers/
    │   ├── AuthController.java           ← /api/v1/auth/**
    │   ├── BankAccountController.java    ← /api/v1/bankAccounts
    │   └── CrossBorderTransferController.java ← /api/v1/transfers ⭐
    ├── exceptions/
    │   ├── BusinessException.java
    │   └── KycNotVerifiedException.java  ⭐ NEW
    ├── models/
    │   ├── constant/
    │   │   ├── CustomerStatus.java
    │   │   └── KycStatus.java            ⭐ NEW
    │   ├── dto/
    │   │   ├── AuthRequest.java
    │   │   ├── RegisterRequest.java
    │   │   ├── CrossBorderTransferRequest.java   ⭐ NEW
    │   │   └── CrossBorderTransferResponse.java  ⭐ NEW
    │   ├── entities/
    │   │   ├── Customer.java             ⭐ MODIFIED (thêm kyc_status)
    │   │   └── BankAccount.java
    │   ├── repositories/
    │   │   ├── CustomerRepository.java
    │   │   └── BankAccountRepository.java ⭐ MODIFIED (thêm findByAccountNumber)
    │   └── services/
    │       ├── AuthService.java
    │       └── CrossBorderTransferService.java ⭐ NEW
    └── security/
        ├── SecurityConfig.java
        ├── jwt/
        │   ├── JwtUtil.java
        │   └── JwtAuthenticationFilter.java
        ├── principal/
        │   └── CustomUserDetailsService.java
        └── exceptions/
            ├── CustomAuthenticationEntryPoint.java
            └── CustomAccessDeniedHandler.java
```

> ⭐ = File mới hoặc được sửa đổi trong nhiệm vụ eKYC Compliance

---

## Phụ lục: Cấu hình Database

```properties
spring.application.name=core-banking
spring.datasource.url=jdbc:mysql://localhost:3306/core_banking?createDatabaseIfNotExist=true
spring.datasource.username=root
spring.datasource.password=12345678
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver
spring.jpa.properties.dialect=org.hibernate.dialect.MySQLDialect
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
```

> **Lưu ý:** ddl-auto=update cho phép Hibernate tự động thêm cột kyc_status vào bảng customers khi khởi động ứng dụng.

---

*Tài liệu SRS được tạo dựa trên phân tích toàn bộ source code dự án CoreBanking.*
*Phiên bản: 1.0.0 | Ngày: 07/07/2026*
