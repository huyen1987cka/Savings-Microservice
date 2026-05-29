# 📋 Tài liệu Luồng Nghiệp vụ - Savings Microservice

> Tài liệu mô tả chi tiết các luồng nghiệp vụ chính của hệ thống microservice quản lý tiết kiệm ngân hàng.

---

## Mục lục

1. [Tổng quan hệ thống](#1-tổng-quan-hệ-thống)
2. [Danh sách services](#2-danh-sách-services)
3. [Luồng 1: Mở tài khoản thanh toán](#3-luồng-1-mở-tài-khoản-thanh-toán)
4. [Luồng 2: Mở sổ tiết kiệm](#4-luồng-2-mở-sổ-tiết-kiệm)
5. [Luồng 3: Xem danh sách sổ tiết kiệm](#5-luồng-3-xem-danh-sách-sổ-tiết-kiệm)
6. [Luồng 4: Tính lãi suất](#6-luồng-4-tính-lãi-suất)
7. [Luồng 5: Tất toán sổ tiết kiệm](#7-luồng-5-tất-toán-sổ-tiết-kiệm)
8. [Luồng 6: Quản lý khách hàng](#8-luồng-6-quản-lý-khách-hàng)
9. [Sơ đồ tổng thể liên kết giữa các services](#9-sơ-đồ-tổng-thể-liên-kết-giữa-các-services)

---

## 1. Tổng quan hệ thống

### Kiến trúc tổng thể

Hệ thống được xây dựng theo kiến trúc **Microservices**, sử dụng:
- **Kong API Gateway** làm điểm truy cập duy nhất (Single Entry Point)
- **Keycloak** để xác thực và phân quyền (OAuth2/OpenID Connect)
- **PostgreSQL** làm cơ sở dữ liệu cho từng service (Database per Service pattern)
- **Spring Boot** cho các backend services
- **React + Vite** cho frontend

```mermaid
graph TB
    subgraph "Client Layer"
        FE[🖥️ Frontend<br/>React + Vite<br/>Port 3000]
    end

    subgraph "Gateway Layer"
        KONG[🔀 Kong API Gateway<br/>Port 8000]
        KC[🔐 Keycloak<br/>Port 8084]
    end

    subgraph "Business Services Layer"
        PS[📦 Product Service<br/>Port 8081]
        AS[💳 Account Service<br/>Port 8082]
        TS[📝 Transaction Service<br/>Port 8083]
        CS[👤 Customer Service<br/>Port 8085]
        SCS[📄 Savings Contract Service<br/>Port 8086]
        ICS[📊 Interest Calculation Service<br/>Port 8087]
        SLS[⏰ Savings Lifecycle Service<br/>Port 8088]
    end

    subgraph "Data Layer"
        DB1[(product-db)]
        DB2[(account-db)]
        DB3[(transaction-db)]
        DB4[(customer-db)]
        DB5[(savings-contract-db)]
        DB6[(interest-db)]
        DB7[(lifecycle-db)]
    end

    FE -->|HTTP/REST| KONG
    KONG -->|Auth| KC
    KONG --> PS
    KONG --> AS
    KONG --> TS
    KONG --> CS
    KONG --> SCS
    KONG --> ICS
    KONG --> SLS

    PS --> DB1
    AS --> DB2
    TS --> DB3
    CS --> DB4
    SCS --> DB5
    ICS --> DB5
    SLS --> DB7

    TS -->|Trừ tiền| AS
    TS -->|Tạo hợp đồng| SCS
    SLS -->|Tính lãi| ICS
```

---

## 2. Danh sách Services

| # | Service | Port | Chức năng chính | Database | Giao tiếp với |
|---|---------|------|-----------------|----------|---------------|
| 1 | **Frontend** | 3000 | Giao diện người dùng (React + Vite) | — | Kong Gateway |
| 2 | **Kong API Gateway** | 8000 | Định tuyến API, rate limiting, logging | — | Tất cả services |
| 3 | **Keycloak** | 8084 | Xác thực, phân quyền (OAuth2/OIDC) | keycloak-db | Kong Gateway |
| 4 | **productservicebank** | 8081 | Quản lý danh mục sản phẩm tiết kiệm | product-db | — |
| 5 | **accountservicebank** | 8082 | Quản lý tài khoản thanh toán (CRUD, số dư) | account-db | — |
| 6 | **transactionservicebank** | 8083 | Tạo giao dịch mở sổ tiết kiệm | transaction-db | accountservice, savingscontractservice |
| 7 | **customerservice** | 8085 | Quản lý thông tin khách hàng (CRUD) | customer-db | — |
| 8 | **savingscontractservice** | 8086 | Quản lý hợp đồng tiết kiệm (CRUD) | savings-contract-db | — |
| 9 | **interestcalculationservice** | 8087 | Tính lãi suất cho sổ tiết kiệm | savings-contract-db (read) | — |
| 10 | **savinglifecycleservice** | 8088 | Xử lý tất toán/đáo hạn sổ tiết kiệm | lifecycle-db | interestcalculationservice |

---

## 3. Luồng 1: Mở tài khoản thanh toán

### Mô tả nghiệp vụ

Khách hàng tạo mới một tài khoản thanh toán để sử dụng cho các giao dịch tiết kiệm.
Tài khoản thanh toán là điều kiện tiên quyết để mở sổ tiết kiệm.

### Dữ liệu đầu vào
- `customerId`: Mã khách hàng
- `accountType`: Loại tài khoản
- `initialBalance`: Số dư ban đầu

### Dữ liệu đầu ra
- `accountId`: Mã tài khoản được tạo
- `accountNumber`: Số tài khoản
- `balance`: Số dư hiện tại
- `status`: Trạng thái tài khoản (ACTIVE)

### Sequence Diagram

```mermaid
sequenceDiagram
    autonumber
    actor User as 👤 Người dùng
    participant FE as 🖥️ Frontend
    participant Kong as 🔀 Kong Gateway
    participant KC as 🔐 Keycloak
    participant AS as 💳 Account Service<br/>(Port 8082)
    participant DB as 🗄️ account-db

    User->>FE: Nhập thông tin tài khoản
    FE->>Kong: POST /api/accounts
    Kong->>KC: Xác thực token
    KC-->>Kong: Token hợp lệ ✓
    Kong->>AS: POST /api/accounts
    AS->>AS: Validate dữ liệu đầu vào
    AS->>DB: INSERT INTO payment_accounts
    DB-->>AS: Account created
    AS-->>Kong: 201 Created (AccountResponse)
    Kong-->>FE: 201 Created
    FE-->>User: Hiển thị thông tin tài khoản mới
```

### Xử lý lỗi

| Mã lỗi | Nguyên nhân | Xử lý |
|---------|-------------|-------|
| 400 | Dữ liệu không hợp lệ | Trả về thông báo validation error |
| 401 | Token không hợp lệ/hết hạn | Redirect về trang đăng nhập |
| 409 | Tài khoản đã tồn tại | Thông báo trùng lặp |
| 500 | Lỗi hệ thống | Retry hoặc thông báo lỗi |

---

## 4. Luồng 2: Mở sổ tiết kiệm

### Mô tả nghiệp vụ

Đây là luồng nghiệp vụ **phức tạp nhất** trong hệ thống, liên quan đến nhiều service:

1. Khách hàng chọn sản phẩm tiết kiệm và nhập số tiền gửi
2. Hệ thống tạo giao dịch mở sổ tiết kiệm
3. Kiểm tra và trừ tiền từ tài khoản thanh toán
4. Tạo hợp đồng tiết kiệm mới

### Điều kiện tiên quyết
- Khách hàng đã có tài khoản thanh toán (ACTIVE)
- Số dư tài khoản thanh toán ≥ số tiền gửi tiết kiệm
- Sản phẩm tiết kiệm hợp lệ và đang hoạt động

### Dữ liệu đầu vào
- `accountId`: Mã tài khoản thanh toán nguồn
- `productId`: Mã sản phẩm tiết kiệm
- `depositAmount`: Số tiền gửi
- `term`: Kỳ hạn (tháng)
- `interestRate`: Lãi suất

### Sequence Diagram

```mermaid
sequenceDiagram
    autonumber
    actor User as 👤 Người dùng
    participant FE as 🖥️ Frontend
    participant Kong as 🔀 Kong Gateway
    participant KC as 🔐 Keycloak
    participant TS as 📝 Transaction Service<br/>(Port 8083)
    participant AS as 💳 Account Service<br/>(Port 8082)
    participant SCS as 📄 Savings Contract Service<br/>(Port 8086)
    participant TDB as 🗄️ transaction-db
    participant ADB as 🗄️ account-db
    participant SCDB as 🗄️ savings-contract-db

    User->>FE: Chọn sản phẩm & nhập số tiền gửi
    FE->>Kong: POST /api/transactions
    Kong->>KC: Xác thực token
    KC-->>Kong: Token hợp lệ ✓
    Kong->>TS: POST /api/transactions

    Note over TS: Bước 1: Lưu giao dịch
    TS->>TDB: INSERT INTO transactions (status=PENDING)
    TDB-->>TS: Transaction saved

    Note over TS,AS: Bước 2: Kiểm tra & trừ tiền
    TS->>AS: PUT /api/accounts/{id}/deduct<br/>body: {amount: depositAmount}
    AS->>ADB: SELECT balance FROM accounts WHERE id=?
    ADB-->>AS: balance = currentBalance

    alt Số dư không đủ
        AS-->>TS: 400 Bad Request (Insufficient balance)
        TS->>TDB: UPDATE transactions SET status=FAILED
        TS-->>Kong: 400 Bad Request
        Kong-->>FE: 400 Bad Request
        FE-->>User: ❌ Thông báo số dư không đủ
    else Số dư đủ
        AS->>ADB: UPDATE accounts SET balance = balance - depositAmount
        ADB-->>AS: Updated
        AS-->>TS: 200 OK (Trừ tiền thành công)
    end

    Note over TS,SCS: Bước 3: Tạo hợp đồng tiết kiệm
    TS->>SCS: POST /api/savings-contracts<br/>body: {accountId, amount, term, rate, openDate}
    SCS->>SCDB: INSERT INTO savings_contracts
    SCDB-->>SCS: Contract created
    SCS-->>TS: 201 Created (SavingsContract)

    Note over TS: Bước 4: Cập nhật trạng thái giao dịch
    TS->>TDB: UPDATE transactions SET status=COMPLETED
    TDB-->>TS: Updated

    TS-->>Kong: 201 Created (TransactionResponse)
    Kong-->>FE: 201 Created
    FE-->>User: ✅ Mở sổ tiết kiệm thành công
```

### Quy trình xử lý chi tiết

```mermaid
flowchart TD
    A[Người dùng gửi yêu cầu mở sổ] --> B{Validate dữ liệu}
    B -->|Không hợp lệ| C[Trả về lỗi 400]
    B -->|Hợp lệ| D[Lưu transaction - PENDING]
    D --> E[Gọi Account Service kiểm tra số dư]
    E --> F{Số dư >= depositAmount?}
    F -->|Không| G[Cập nhật transaction - FAILED]
    G --> H[Trả về lỗi: Số dư không đủ]
    F -->|Có| I[Trừ tiền từ tài khoản thanh toán]
    I --> J[Gọi Savings Contract Service]
    J --> K[Tạo hợp đồng tiết kiệm]
    K --> L[Cập nhật transaction - COMPLETED]
    L --> M[✅ Trả về kết quả thành công]
```

### Xử lý lỗi

| Mã lỗi | Nguyên nhân | Xử lý |
|---------|-------------|-------|
| 400 | Số dư không đủ | Thông báo cho người dùng nạp thêm tiền |
| 400 | Dữ liệu không hợp lệ | Hiển thị lỗi validation |
| 404 | Tài khoản không tồn tại | Yêu cầu tạo tài khoản trước |
| 500 | Lỗi tạo hợp đồng | Rollback: hoàn tiền về tài khoản |
| 503 | Service không khả dụng | Retry với exponential backoff |

---

## 5. Luồng 3: Xem danh sách sổ tiết kiệm

### Mô tả nghiệp vụ

Khách hàng xem danh sách các sổ tiết kiệm đang có. Có thể lọc theo tài khoản thanh toán (`acctId`).

### Dữ liệu đầu vào (Query Parameters)
- `acctId` (optional): Lọc theo mã tài khoản thanh toán
- `status` (optional): Lọc theo trạng thái (ACTIVE, MATURED, SETTLED)

### Dữ liệu đầu ra
- Danh sách hợp đồng tiết kiệm bao gồm:
  - `contractId`: Mã hợp đồng
  - `accountId`: Tài khoản thanh toán liên kết
  - `principal`: Số tiền gốc
  - `interestRate`: Lãi suất
  - `term`: Kỳ hạn
  - `openDate`: Ngày mở
  - `maturityDate`: Ngày đáo hạn
  - `status`: Trạng thái

### Sequence Diagram

```mermaid
sequenceDiagram
    autonumber
    actor User as 👤 Người dùng
    participant FE as 🖥️ Frontend
    participant Kong as 🔀 Kong Gateway
    participant KC as 🔐 Keycloak
    participant SCS as 📄 Savings Contract Service<br/>(Port 8086)
    participant DB as 🗄️ savings-contract-db

    User->>FE: Mở trang danh sách sổ tiết kiệm
    FE->>Kong: GET /api/savings-contracts?acctId={acctId}
    Kong->>KC: Xác thực token
    KC-->>Kong: Token hợp lệ ✓
    Kong->>SCS: GET /api/savings-contracts?acctId={acctId}
    SCS->>DB: SELECT * FROM savings_contracts<br/>WHERE account_id = ?
    DB-->>SCS: List<SavingsContract>
    SCS-->>Kong: 200 OK (List<ContractResponse>)
    Kong-->>FE: 200 OK
    FE-->>User: Hiển thị danh sách sổ tiết kiệm
```

### Xử lý lỗi

| Mã lỗi | Nguyên nhân | Xử lý |
|---------|-------------|-------|
| 401 | Token không hợp lệ | Redirect đăng nhập |
| 404 | Không tìm thấy dữ liệu | Hiển thị danh sách trống |
| 500 | Lỗi hệ thống | Hiển thị thông báo lỗi |

---

## 6. Luồng 4: Tính lãi suất

### Mô tả nghiệp vụ

Hệ thống tính lãi suất cho một sổ tiết kiệm dựa trên:
- **Số tiền gốc** (principal)
- **Lãi suất** (rate - %/năm)
- **Ngày mở sổ** (openDate)
- **Thời gian gửi** (số tháng)

### Công thức tính lãi

```
Lãi suất = Tiền gốc × (Lãi suất năm / 12) × Số tháng
interestAmount = principal × (rate / 12) × months
```

### Ví dụ
- Tiền gốc: 100,000,000 VNĐ
- Lãi suất: 6%/năm
- Kỳ hạn: 12 tháng
- **Tiền lãi = 100,000,000 × (0.06 / 12) × 12 = 6,000,000 VNĐ**

### Sequence Diagram

```mermaid
sequenceDiagram
    autonumber
    actor User as 👤 Người dùng
    participant FE as 🖥️ Frontend
    participant Kong as 🔀 Kong Gateway
    participant KC as 🔐 Keycloak
    participant ICS as 📊 Interest Calculation Service<br/>(Port 8087)
    participant DB as 🗄️ savings-contract-db

    User->>FE: Yêu cầu tính lãi cho sổ tiết kiệm
    FE->>Kong: GET /api/interest/calculate?contractId={id}
    Kong->>KC: Xác thực token
    KC-->>Kong: Token hợp lệ ✓
    Kong->>ICS: GET /api/interest/calculate?contractId={id}

    Note over ICS,DB: Đọc thông tin hợp đồng
    ICS->>DB: SELECT principal, rate, open_date<br/>FROM savings_contracts WHERE id = ?
    DB-->>ICS: {principal, rate, openDate}

    Note over ICS: Tính lãi suất
    ICS->>ICS: interestAmount = principal × (rate/12) × months
    ICS->>ICS: months = (currentDate - openDate) / 30

    ICS-->>Kong: 200 OK {contractId, principal,<br/>rate, months, interestAmount}
    Kong-->>FE: 200 OK
    FE-->>User: Hiển thị kết quả tính lãi
```

### Xử lý lỗi

| Mã lỗi | Nguyên nhân | Xử lý |
|---------|-------------|-------|
| 404 | Hợp đồng không tồn tại | Thông báo không tìm thấy |
| 400 | Hợp đồng đã tất toán | Thông báo không thể tính lãi |
| 500 | Lỗi hệ thống | Retry hoặc thông báo lỗi |

---

## 7. Luồng 5: Tất toán sổ tiết kiệm

### Mô tả nghiệp vụ

Khách hàng tất toán (rút) sổ tiết kiệm trước hoặc đúng hạn:

1. Hệ thống gọi **interestcalculationservice** để tính tiền lãi
2. Tính tổng số tiền nhận = Tiền gốc + Tiền lãi
3. Lưu giao dịch tất toán
4. Cập nhật trạng thái hợp đồng thành SETTLED
5. Trả kết quả cho người dùng

### Dữ liệu đầu vào
- `contractId`: Mã hợp đồng tiết kiệm cần tất toán

### Dữ liệu đầu ra
- `settlementAmount`: Số tiền gốc
- `interestAmount`: Tiền lãi
- `totalAmount`: Tổng tiền nhận (gốc + lãi)
- `settlementDate`: Ngày tất toán

### Sequence Diagram

```mermaid
sequenceDiagram
    autonumber
    actor User as 👤 Người dùng
    participant FE as 🖥️ Frontend
    participant Kong as 🔀 Kong Gateway
    participant KC as 🔐 Keycloak
    participant SLS as ⏰ Savings Lifecycle Service<br/>(Port 8088)
    participant ICS as 📊 Interest Calculation Service<br/>(Port 8087)
    participant DB as 🗄️ lifecycle-db
    participant SCDB as 🗄️ savings-contract-db

    User->>FE: Yêu cầu tất toán sổ tiết kiệm
    FE->>Kong: POST /api/lifecycle/settle<br/>body: {contractId}
    Kong->>KC: Xác thực token
    KC-->>Kong: Token hợp lệ ✓
    Kong->>SLS: POST /api/lifecycle/settle

    Note over SLS,ICS: Bước 1: Tính tiền lãi
    SLS->>ICS: GET /api/interest/calculate?contractId={id}
    ICS->>SCDB: SELECT principal, rate, open_date<br/>FROM savings_contracts
    SCDB-->>ICS: {principal, rate, openDate}
    ICS->>ICS: Tính: interestAmount = principal × (rate/12) × months
    ICS-->>SLS: 200 OK {interestAmount, principal}

    Note over SLS: Bước 2: Tính tổng tiền nhận
    SLS->>SLS: totalAmount = principal + interestAmount

    Note over SLS,DB: Bước 3: Lưu giao dịch tất toán
    SLS->>DB: INSERT INTO settlement_transactions<br/>{contractId, principal, interest, total, date}
    DB-->>SLS: Settlement saved

    Note over SLS: Bước 4: Trả kết quả
    SLS-->>Kong: 200 OK {settlementAmount,<br/>interestAmount, totalAmount, date}
    Kong-->>FE: 200 OK
    FE-->>User: ✅ Hiển thị kết quả tất toán
```

### Quy trình xử lý chi tiết

```mermaid
flowchart TD
    A[Người dùng yêu cầu tất toán] --> B{Hợp đồng tồn tại?}
    B -->|Không| C[Trả về lỗi 404]
    B -->|Có| D{Trạng thái = ACTIVE?}
    D -->|Không| E[Trả về lỗi: Sổ đã tất toán]
    D -->|Có| F[Gọi Interest Calculation Service]
    F --> G[Nhận interestAmount]
    G --> H[Tính totalAmount = principal + interest]
    H --> I[Lưu settlement transaction]
    I --> J[Cập nhật contract status = SETTLED]
    J --> K[✅ Trả kết quả cho người dùng]
```

### Xử lý lỗi

| Mã lỗi | Nguyên nhân | Xử lý |
|---------|-------------|-------|
| 404 | Hợp đồng không tồn tại | Thông báo không tìm thấy |
| 400 | Hợp đồng đã tất toán (status ≠ ACTIVE) | Thông báo sổ đã được tất toán |
| 503 | Interest Service không khả dụng | Retry với circuit breaker |
| 500 | Lỗi hệ thống | Rollback và thông báo lỗi |

---

## 8. Luồng 6: Quản lý khách hàng

### Mô tả nghiệp vụ

Quản lý thông tin khách hàng với đầy đủ các thao tác CRUD:
- **Create**: Tạo mới khách hàng
- **Read**: Xem thông tin khách hàng (theo ID hoặc danh sách)
- **Update**: Cập nhật thông tin khách hàng
- **Delete**: Xóa khách hàng

### Dữ liệu khách hàng
- `customerId`: Mã khách hàng (auto-generated)
- `fullName`: Họ và tên
- `dateOfBirth`: Ngày sinh
- `idNumber`: Số CMND/CCCD
- `phone`: Số điện thoại
- `email`: Email
- `address`: Địa chỉ

### Sequence Diagram — Tạo khách hàng

```mermaid
sequenceDiagram
    autonumber
    actor User as 👤 Người dùng
    participant FE as 🖥️ Frontend
    participant Kong as 🔀 Kong Gateway
    participant KC as 🔐 Keycloak
    participant CS as 👤 Customer Service<br/>(Port 8085)
    participant DB as 🗄️ customer-db

    User->>FE: Nhập thông tin khách hàng mới
    FE->>Kong: POST /api/customers
    Kong->>KC: Xác thực token
    KC-->>Kong: Token hợp lệ ✓
    Kong->>CS: POST /api/customers

    CS->>CS: Validate dữ liệu (tên, CCCD, SĐT...)
    CS->>DB: SELECT * FROM customers WHERE id_number = ?
    DB-->>CS: Không tìm thấy (OK)
    CS->>DB: INSERT INTO customers
    DB-->>CS: Customer created
    CS-->>Kong: 201 Created (CustomerResponse)
    Kong-->>FE: 201 Created
    FE-->>User: ✅ Tạo khách hàng thành công
```

### Sequence Diagram — Xem/Cập nhật/Xóa khách hàng

```mermaid
sequenceDiagram
    autonumber
    actor User as 👤 Người dùng
    participant FE as 🖥️ Frontend
    participant Kong as 🔀 Kong Gateway
    participant CS as 👤 Customer Service<br/>(Port 8085)
    participant DB as 🗄️ customer-db

    Note over User,DB: Xem danh sách khách hàng
    User->>FE: Mở trang quản lý khách hàng
    FE->>Kong: GET /api/customers
    Kong->>CS: GET /api/customers
    CS->>DB: SELECT * FROM customers
    DB-->>CS: List<Customer>
    CS-->>Kong: 200 OK
    Kong-->>FE: 200 OK
    FE-->>User: Hiển thị danh sách

    Note over User,DB: Cập nhật khách hàng
    User->>FE: Sửa thông tin khách hàng
    FE->>Kong: PUT /api/customers/{id}
    Kong->>CS: PUT /api/customers/{id}
    CS->>DB: UPDATE customers SET ... WHERE id = ?
    DB-->>CS: Updated
    CS-->>Kong: 200 OK
    Kong-->>FE: 200 OK
    FE-->>User: ✅ Cập nhật thành công

    Note over User,DB: Xóa khách hàng
    User->>FE: Xóa khách hàng
    FE->>Kong: DELETE /api/customers/{id}
    Kong->>CS: DELETE /api/customers/{id}
    CS->>DB: DELETE FROM customers WHERE id = ?
    DB-->>CS: Deleted
    CS-->>Kong: 204 No Content
    Kong-->>FE: 204 No Content
    FE-->>User: ✅ Xóa thành công
```

### API Endpoints

| Method | Endpoint | Mô tả |
|--------|----------|--------|
| `POST` | `/api/customers` | Tạo khách hàng mới |
| `GET` | `/api/customers` | Lấy danh sách khách hàng |
| `GET` | `/api/customers/{id}` | Lấy thông tin 1 khách hàng |
| `PUT` | `/api/customers/{id}` | Cập nhật thông tin khách hàng |
| `DELETE` | `/api/customers/{id}` | Xóa khách hàng |

---

## 9. Sơ đồ tổng thể liên kết giữa các Services

### Sơ đồ giao tiếp giữa các services

```mermaid
flowchart LR
    subgraph "🌐 Client"
        FE[🖥️ Frontend<br/>React + Vite<br/>:3000]
    end

    subgraph "🔀 Gateway"
        KONG[Kong API Gateway<br/>:8000]
        KC[🔐 Keycloak<br/>:8084]
    end

    subgraph "📦 Business Services"
        PS[Product Service<br/>:8081]
        AS[Account Service<br/>:8082]
        TS[Transaction Service<br/>:8083]
        CS[Customer Service<br/>:8085]
        SCS[Savings Contract<br/>Service :8086]
        ICS[Interest Calculation<br/>Service :8087]
        SLS[Savings Lifecycle<br/>Service :8088]
    end

    FE ==>|"Tất cả API calls"| KONG
    KONG -.->|"Xác thực"| KC

    KONG -->|"/api/products"| PS
    KONG -->|"/api/accounts"| AS
    KONG -->|"/api/transactions"| TS
    KONG -->|"/api/customers"| CS
    KONG -->|"/api/savings-contracts"| SCS
    KONG -->|"/api/interest"| ICS
    KONG -->|"/api/lifecycle"| SLS

    TS -->|"① Trừ tiền<br/>PUT /accounts/{id}/deduct"| AS
    TS -->|"② Tạo hợp đồng<br/>POST /savings-contracts"| SCS
    SLS -->|"③ Tính lãi<br/>GET /interest/calculate"| ICS
```

### Ma trận phụ thuộc giữa các services

| Service | Phụ thuộc vào | Được gọi bởi |
|---------|---------------|--------------|
| **productservicebank** | — | Frontend (qua Kong) |
| **accountservicebank** | — | Frontend, transactionservicebank |
| **transactionservicebank** | accountservicebank, savingscontractservice | Frontend (qua Kong) |
| **customerservice** | — | Frontend (qua Kong) |
| **savingscontractservice** | — | Frontend, transactionservicebank |
| **interestcalculationservice** | savings-contract-db (read) | Frontend, savinglifecycleservice |
| **savinglifecycleservice** | interestcalculationservice | Frontend (qua Kong) |

### Sơ đồ luồng dữ liệu tổng thể

```mermaid
flowchart TD
    subgraph "Luồng Mở sổ tiết kiệm"
        A1[Người dùng] --> A2[Tạo Transaction]
        A2 --> A3[Trừ tiền Account]
        A3 --> A4[Tạo Savings Contract]
    end

    subgraph "Luồng Tất toán"
        B1[Người dùng] --> B2[Yêu cầu tất toán]
        B2 --> B3[Tính lãi suất]
        B3 --> B4[Tổng tiền = Gốc + Lãi]
        B4 --> B5[Lưu Settlement]
    end

    subgraph "Luồng Quản lý"
        C1[Quản lý Khách hàng] --> C2[CRUD Customer]
        C3[Quản lý Tài khoản] --> C4[CRUD Account]
        C5[Xem Sổ tiết kiệm] --> C6[Query Contracts]
    end
```

---

## 📌 Ghi chú kỹ thuật

### Nguyên tắc thiết kế
1. **Database per Service**: Mỗi service có database riêng, đảm bảo loose coupling
2. **API Gateway Pattern**: Mọi request từ client đều đi qua Kong Gateway
3. **Synchronous Communication**: Các service giao tiếp qua REST API (HTTP)
4. **Single Responsibility**: Mỗi service chỉ đảm nhận một chức năng nghiệp vụ

### Bảo mật
- Tất cả API đều yêu cầu xác thực qua **Keycloak** (Bearer Token)
- Kong Gateway thực hiện token validation trước khi forward request
- Mỗi service không cần tự xác thực — đã được Gateway xử lý

### Xử lý lỗi & Resilience
- **Retry**: Tự động retry khi service tạm thời không khả dụng
- **Circuit Breaker**: Ngắt mạch khi service liên tục lỗi
- **Timeout**: Giới hạn thời gian chờ response giữa các service
- **Compensation**: Hoàn tiền (rollback) khi tạo hợp đồng thất bại sau khi đã trừ tiền

---

> 📅 **Cập nhật lần cuối**: 2024  
> 👥 **Team**: LAP Microservice Development Team
