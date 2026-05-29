# Requirements Document

## Introduction

Hệ thống gồm 4 microservices mới trong thư mục backend của dự án savings-microservice, phục vụ quản lý khách hàng, hợp đồng tiết kiệm, tính lãi suất và vòng đời sổ tiết kiệm. Các service được xây dựng trên nền tảng Java 25, Spring Boot, Gradle, PostgreSQL, Hibernate, Docker, K8S, Kong và Keycloak. Mỗi service cung cấp đầy đủ API CRUD và danh sách, tuân theo cấu trúc và convention của project accountservicebank hiện có.

## Glossary

- **Customer_Service**: Microservice quản lý thông tin khách hàng (customerservice)
- **Savings_Contract_Service**: Microservice quản lý hợp đồng/sổ tiết kiệm (savingscontractservice)
- **Interest_Calculation_Service**: Microservice tính lãi suất tiết kiệm (interestcalculationservice)
- **Saving_Lifecycle_Service**: Microservice quản lý vòng đời sổ tiết kiệm và tất toán (savinglifecycleservice)
- **Customer_Code**: Mã khách hàng, chuỗi 9 chữ số ngẫu nhiên, duy nhất
- **Customer**: Thực thể khách hàng với các thuộc tính: tên, số giấy tờ, loại giấy tờ, loại khách hàng, ngày sinh, nơi sinh, giới tính, địa chỉ, điện thoại, email, trạng thái, ngày tạo
- **Savings_Account**: Sổ tài khoản tiết kiệm, định danh duy nhất cho hợp đồng tiết kiệm
- **AcctId**: Mã tài khoản thanh toán liên kết
- **Transaction_Service_DB**: Cơ sở dữ liệu của transactionservice chứa thông tin sổ tiết kiệm
- **Settlement**: Giao dịch tất toán sổ tiết kiệm
- **Interest_Amount**: Số tiền lãi = Số tiền gốc × (Lãi suất năm / 12) × Số tháng gửi
- **Status_Closed**: Trạng thái "Đóng" khi xóa mềm tài khoản/khách hàng

## Requirements

### Requirement 1: Tạo mới khách hàng

**User Story:** As a bank operator, I want to create a new customer record, so that the bank can store and manage customer information.

#### Acceptance Criteria

1. WHEN a customer creation request is received with all required fields (customer name, document number, document type, customer type, date of birth, gender, address, phone), THE Customer_Service SHALL generate a unique Customer_Code consisting of exactly 9 random digits (range 000000001 to 999999999)
2. WHEN a valid customer creation request is received, THE Customer_Service SHALL persist the customer record with fields: Customer_Code, customer name (maximum 100 characters), document number (maximum 20 characters), document type, customer type, date of birth, place of birth, gender, address (maximum 255 characters), phone (maximum 15 characters), email, status set to ACTIVE, and created date set to the current date
3. WHEN a customer record is persisted successfully, THE Customer_Service SHALL return a response containing the generated Customer_Code and the persisted customer record
4. IF the customer creation request is missing any required field (customer name, document number, document type, customer type, date of birth, gender, address, phone), THEN THE Customer_Service SHALL return a validation error response indicating which fields are missing
5. IF the customer creation request contains fields with invalid format (email not matching standard email format, phone containing non-numeric characters, date of birth in the future), THEN THE Customer_Service SHALL return a validation error response indicating which fields are invalid and the reason
6. THE Customer_Service SHALL ensure the generated Customer_Code is unique across all existing customer records by checking for collisions and regenerating up to 5 attempts before returning an error response indicating code generation failure
7. IF a customer record with the same document number and document type already exists, THEN THE Customer_Service SHALL return a validation error response indicating a duplicate customer

### Requirement 2: Truy vấn thông tin khách hàng theo mã

**User Story:** As a bank operator, I want to query customer information by Customer_Code, so that I can view detailed customer data.

#### Acceptance Criteria

1. WHEN a query request with a valid Customer_Code is received, THE Customer_Service SHALL return the full customer record including: Customer_Code, customer name, document number, document type, customer type, date of birth, place of birth, gender, address, phone, email, status, and created date
2. IF the provided Customer_Code does not exist in the database, THEN THE Customer_Service SHALL return a not-found error response containing an error code and a descriptive error message indicating the Customer_Code was not found
3. IF the provided Customer_Code does not match the 9-digit numeric format, THEN THE Customer_Service SHALL return a validation error response indicating the Customer_Code format is invalid

### Requirement 3: Danh sách toàn bộ khách hàng

**User Story:** As a bank operator, I want to load the full list of customers, so that I can browse and manage all customer records.

#### Acceptance Criteria

1. WHEN a list-all request is received, THE Customer_Service SHALL return all customer records from the database as a list ordered by created date descending
2. THE Customer_Service SHALL return each customer record with all fields: Customer_Code, customer name, document number, document type, customer type, date of birth, place of birth, gender, address, phone, email, status, and created date
3. WHEN a list-all request is received and no customer records exist in the database, THE Customer_Service SHALL return an empty list
4. THE Customer_Service SHALL include customer records in all statuses, including Status_Closed, in the list-all response
5. IF the database is unavailable when processing a list-all request, THEN THE Customer_Service SHALL return an error response indicating a service unavailability

### Requirement 4: Chỉnh sửa thông tin khách hàng

**User Story:** As a bank operator, I want to update customer information by Customer_Code, so that I can correct or modify customer data.

#### Acceptance Criteria

1. WHEN a valid update request with an existing Customer_Code is received, THE Customer_Service SHALL update only the provided fields in the customer record, where updatable fields are: customer name, document number, document type, customer type, date of birth, place of birth, gender, address, phone, and email
2. WHEN the customer record is updated successfully, THE Customer_Service SHALL return the updated customer record including all fields: Customer_Code, customer name, document number, document type, customer type, date of birth, place of birth, gender, address, phone, email, status, and created date
3. IF the provided Customer_Code does not exist in the database, THEN THE Customer_Service SHALL return a not-found error response
4. IF the update request contains invalid fields (missing required values, malformed email, or invalid document type), THEN THE Customer_Service SHALL return a validation error response indicating which fields failed validation
5. THE Customer_Service SHALL NOT allow modification of Customer_Code, status, or created date through the update request

### Requirement 5: Xóa khách hàng (soft delete)

**User Story:** As a bank operator, I want to delete a customer by Customer_Code, so that inactive customers are marked as closed without losing historical data.

#### Acceptance Criteria

1. WHEN a delete request with an existing Customer_Code is received, THE Customer_Service SHALL set the customer status to Status_Closed and return the updated customer record
2. IF the provided Customer_Code does not exist in the database, THEN THE Customer_Service SHALL return a not-found error response
3. THE Customer_Service SHALL retain the customer record and all its field values in the database after soft deletion, changing only the status field
4. IF the customer identified by Customer_Code already has status Status_Closed, THEN THE Customer_Service SHALL return an error response indicating the customer is already closed
5. IF the provided Customer_Code does not match the 9-digit format, THEN THE Customer_Service SHALL return a validation error response

### Requirement 6: Lấy danh sách sổ tiết kiệm

**User Story:** As a bank operator, I want to load all savings contract records, so that I can view the full list of savings accounts.

#### Acceptance Criteria

1. WHEN a list-all request is received, THE Savings_Contract_Service SHALL retrieve all savings contract records from the Transaction_Service_DB and return them as a list
2. THE Savings_Contract_Service SHALL return each record with fields: Savings_Account number, currency, term, term type, product type, interest rate, interest payment method, AcctId, AcctCurr, TranDate, TranId, DueDate, and OpenDate
3. IF no savings contract records exist in the Transaction_Service_DB, THEN THE Savings_Contract_Service SHALL return an empty list
4. IF the Transaction_Service_DB is unavailable or the retrieval operation fails, THEN THE Savings_Contract_Service SHALL return an error response indicating the data source is unreachable

### Requirement 7: Truy vấn sổ tiết kiệm theo AcctId

**User Story:** As a bank operator, I want to query savings contract information by AcctId, so that I can view specific savings account details.

#### Acceptance Criteria

1. WHEN a query request with a valid AcctId is received, THE Savings_Contract_Service SHALL retrieve savings contract records from the Transaction_Service_DB and return all matching records with fields: Savings_Account number, currency, term, term type, product type, interest rate, interest payment method, AcctId, AcctCurr, TranDate, TranId, DueDate, and OpenDate
2. IF the provided AcctId does not exist in the database, THEN THE Savings_Contract_Service SHALL return a not-found error response indicating that no savings contracts are associated with the given AcctId
3. IF the query request contains an empty, null, or missing AcctId, THEN THE Savings_Contract_Service SHALL return a validation error response

### Requirement 8: Chỉnh sửa sổ tiết kiệm

**User Story:** As a bank operator, I want to update savings contract information by Savings_Account number, so that I can modify savings account details.

#### Acceptance Criteria

1. WHEN a valid update request with an existing Savings_Account number is received, THE Savings_Contract_Service SHALL update the savings contract record with the provided updatable fields: currency, term, term type, product type, interest rate, interest payment method, AcctId, and AcctCurr
2. WHEN the savings contract record is updated successfully, THE Savings_Contract_Service SHALL return the updated record including all fields: Savings_Account number, currency, term, term type, product type, interest rate, interest payment method, AcctId, AcctCurr, TranDate, TranId, DueDate, and OpenDate
3. IF the provided Savings_Account number does not exist in the database, THEN THE Savings_Contract_Service SHALL return a not-found error response
4. IF the update request contains invalid fields (missing required values or values failing type/format validation), THEN THE Savings_Contract_Service SHALL return a validation error response indicating which fields failed validation
5. IF the savings contract identified by the provided Savings_Account number has status Status_Closed, THEN THE Savings_Contract_Service SHALL return an error response indicating the record cannot be modified

### Requirement 9: Xóa sổ tiết kiệm (soft delete)

**User Story:** As a bank operator, I want to delete a savings contract by Savings_Account number, so that closed accounts are marked without losing historical data.

#### Acceptance Criteria

1. WHEN a delete request with an existing Savings_Account number is received, THE Savings_Contract_Service SHALL set the savings contract status to Status_Closed and return a success response containing the updated savings contract record
2. IF the provided Savings_Account number does not exist in the database, THEN THE Savings_Contract_Service SHALL return a not-found error response
3. THE Savings_Contract_Service SHALL retain the savings contract record and all its field values in the database after soft deletion, changing only the status field to Status_Closed
4. IF the savings contract status is already Status_Closed, THEN THE Savings_Contract_Service SHALL return an error response indicating the contract is already closed

### Requirement 10: Tính lãi suất tiết kiệm

**User Story:** As a bank operator, I want to calculate interest for a savings account, so that I can determine the interest amount for settlement.

#### Acceptance Criteria

1. WHEN a valid interest calculation request with Savings_Account number and settlement date is received, THE Interest_Calculation_Service SHALL retrieve the principal amount, annual interest rate, and OpenDate from the savings contract record and calculate the Interest_Amount using the formula: principal amount × (annual interest rate / 12) × number of deposit months
2. THE Interest_Calculation_Service SHALL calculate the number of deposit months as the number of complete calendar months between OpenDate and settlement date
3. WHEN the interest is calculated successfully, THE Interest_Calculation_Service SHALL return the calculated Interest_Amount rounded to 2 decimal places
4. IF the provided Savings_Account number does not exist, THEN THE Interest_Calculation_Service SHALL return a not-found error response
5. IF the settlement date is invalid or earlier than the open date, THEN THE Interest_Calculation_Service SHALL return a validation error response
6. IF the savings contract identified by the Savings_Account number has status Status_Closed, THEN THE Interest_Calculation_Service SHALL return an error response indicating the account is already settled

### Requirement 11: Tất toán sổ tiết kiệm

**User Story:** As a bank operator, I want to settle a savings account, so that the customer receives principal plus interest into their payment account.

#### Acceptance Criteria

1. WHEN a valid settlement request is received with fields: execution date (current date), Savings_Account number, settlement date, payment account number, settlement amount (greater than 0), settlement type, description (maximum 255 characters), and currency, THE Saving_Lifecycle_Service SHALL create a settlement transaction
2. WHEN the settlement transaction is created, THE Saving_Lifecycle_Service SHALL generate a unique transaction number and set the accounting date to the current date
3. WHEN the settlement transaction is created, THE Saving_Lifecycle_Service SHALL retrieve the Interest_Amount by calling the Interest_Calculation_Service API with the Savings_Account number and settlement date
4. WHEN the Interest_Amount is retrieved, THE Saving_Lifecycle_Service SHALL calculate the new balance as: payment account current balance + settlement amount + Interest_Amount and update the payment account balance
5. WHEN the settlement is completed successfully, THE Saving_Lifecycle_Service SHALL set the Savings_Account status to Status_Closed
6. WHEN the settlement is completed successfully, THE Saving_Lifecycle_Service SHALL return: transaction number, accounting date, Interest_Amount, updated balance, and settlement amount
7. WHEN the settlement is completed successfully, THE Saving_Lifecycle_Service SHALL persist the settlement transaction record in the database
8. IF the provided Savings_Account number does not exist, THEN THE Saving_Lifecycle_Service SHALL return a not-found error response
9. IF the provided payment account number does not exist, THEN THE Saving_Lifecycle_Service SHALL return a not-found error response
10. IF the Savings_Account status is already Status_Closed, THEN THE Saving_Lifecycle_Service SHALL return a validation error response indicating the account has already been settled
11. IF the Interest_Calculation_Service API call fails or is unavailable, THEN THE Saving_Lifecycle_Service SHALL return an error response indicating that interest calculation failed and SHALL NOT update the payment account balance

### Requirement 12: Truy vấn giao dịch tất toán

**User Story:** As a bank operator, I want to query settlement transactions, so that I can review settlement history.

#### Acceptance Criteria

1. WHEN a list-all request is received, THE Saving_Lifecycle_Service SHALL return all settlement transaction records from the database, each record including: transaction number, execution date, Savings_Account number, settlement date, payment account number, settlement amount, settlement type, description, currency, accounting date, and Interest_Amount
2. WHEN a query request with a valid transaction number is received, THE Saving_Lifecycle_Service SHALL return the settlement transaction record including: transaction number, execution date, Savings_Account number, settlement date, payment account number, settlement amount, settlement type, description, currency, accounting date, and Interest_Amount
3. IF the provided transaction number does not exist in the database, THEN THE Saving_Lifecycle_Service SHALL return a not-found error response
4. IF the list-all request returns no records, THEN THE Saving_Lifecycle_Service SHALL return an empty list

### Requirement 13: Cấu trúc project và technology stack

**User Story:** As a developer, I want each microservice to follow the same project structure and technology stack as accountservicebank, so that the codebase remains consistent and maintainable.

#### Acceptance Criteria

1. THE Customer_Service SHALL use Java 25, Spring Boot, Gradle, PostgreSQL, Hibernate (via Spring Data JPA), Docker, Lombok, Spring Validation, and Spring Actuator
2. THE Savings_Contract_Service SHALL use Java 25, Spring Boot, Gradle, PostgreSQL, Hibernate (via Spring Data JPA), Docker, Lombok, Spring Validation, and Spring Actuator
3. THE Interest_Calculation_Service SHALL use Java 25, Spring Boot, Gradle, PostgreSQL, Hibernate (via Spring Data JPA), Docker, Lombok, Spring Validation, and Spring Actuator
4. THE Saving_Lifecycle_Service SHALL use Java 25, Spring Boot, Gradle, PostgreSQL, Hibernate (via Spring Data JPA), Docker, Lombok, Spring Validation, and Spring Actuator
5. THE Customer_Service SHALL follow the layered architecture pattern with these packages at the root package level: config, controller, service (with impl sub-package), repository, entity, dto (with request and response sub-packages), exception, and mapper, plus a main Application class at the root package
6. THE Savings_Contract_Service SHALL follow the layered architecture pattern with these packages at the root package level: config, controller, service (with impl sub-package), repository, entity, dto (with request and response sub-packages), exception, and mapper, plus a main Application class at the root package
7. THE Interest_Calculation_Service SHALL follow the layered architecture pattern with these packages at the root package level: config, controller, service (with impl sub-package), repository, entity, dto (with request and response sub-packages), exception, and mapper, plus a main Application class at the root package
8. THE Saving_Lifecycle_Service SHALL follow the layered architecture pattern with these packages at the root package level: config, controller, service (with impl sub-package), repository, entity, dto (with request and response sub-packages), exception, and mapper, plus a main Application class at the root package
9. THE Customer_Service SHALL include a multi-stage Dockerfile and a docker-compose.yml that defines a PostgreSQL service with environment variables (POSTGRES_DB, POSTGRES_USER, POSTGRES_PASSWORD), a persistent volume, and an app service that depends on the database service
10. THE Savings_Contract_Service SHALL include a multi-stage Dockerfile and a docker-compose.yml that defines a PostgreSQL service with environment variables (POSTGRES_DB, POSTGRES_USER, POSTGRES_PASSWORD), a persistent volume, and an app service that depends on the database service
11. THE Interest_Calculation_Service SHALL include a multi-stage Dockerfile and a docker-compose.yml that defines a PostgreSQL service with environment variables (POSTGRES_DB, POSTGRES_USER, POSTGRES_PASSWORD), a persistent volume, and an app service that depends on the database service
12. THE Saving_Lifecycle_Service SHALL include a multi-stage Dockerfile and a docker-compose.yml that defines a PostgreSQL service with environment variables (POSTGRES_DB, POSTGRES_USER, POSTGRES_PASSWORD), a persistent volume, and an app service that depends on the database service
13. THE Customer_Service SHALL define service layer interfaces with corresponding implementation classes in the impl sub-package, following the same interface-implementation separation pattern as accountservicebank
14. THE Savings_Contract_Service SHALL define service layer interfaces with corresponding implementation classes in the impl sub-package, following the same interface-implementation separation pattern as accountservicebank
15. THE Interest_Calculation_Service SHALL define service layer interfaces with corresponding implementation classes in the impl sub-package, following the same interface-implementation separation pattern as accountservicebank

### Requirement 14: API REST conventions

**User Story:** As a developer, I want all services to follow RESTful API conventions, so that the APIs are consistent and predictable.

#### Acceptance Criteria

1. THE Customer_Service SHALL expose REST endpoints under the path prefix `/api/v1/customers`
2. THE Savings_Contract_Service SHALL expose REST endpoints under the path prefix `/api/v1/savings-contracts`
3. THE Interest_Calculation_Service SHALL expose REST endpoints under the path prefix `/api/v1/interest-calculations`
4. THE Saving_Lifecycle_Service SHALL expose REST endpoints under the path prefix `/api/v1/settlements`
5. WHEN a POST request with a valid request body is received, THE service SHALL create a new resource and return the created resource in the response body
6. WHEN a GET request is received without a path parameter, THE service SHALL return a list of all resources as an array in the response body
7. WHEN a GET request is received with a resource identifier as path parameter, THE service SHALL return the single matching resource in the response body
8. WHEN a PUT request with a valid request body is received with a resource identifier as path parameter, THE service SHALL update the matching resource and return the updated resource in the response body
9. WHEN a DELETE request is received with a resource identifier as path parameter, THE service SHALL perform a soft delete on the matching resource by setting its status to Status_Closed
10. IF a GET, PUT, or DELETE request is received with a path parameter that does not match any existing resource, THEN THE service SHALL return a not-found error response
11. IF a POST or PUT request is received with an invalid or missing required fields in the request body, THEN THE service SHALL return a validation error response with descriptive messages indicating which fields failed validation
12. THE Customer_Service, Savings_Contract_Service, Interest_Calculation_Service, and Saving_Lifecycle_Service SHALL each apply criteria 5 through 11 to their respective endpoints defined in criteria 1 through 4
