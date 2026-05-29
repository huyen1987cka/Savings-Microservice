# Design Document: Savings Microservices

## Overview

This design covers 4 new microservices that together provide savings account management capabilities for the banking platform. Each service is an independent Spring Boot application following the same layered architecture, technology stack, and conventions established by the existing `accountservicebank` reference project.

| Service | Responsibility | Database | Port |
|---------|---------------|----------|------|
| customerservice | Customer CRUD management | Customer_Service_DB | 8081 |
| savingscontractservice | Savings contract management (reads from Transaction_Service_DB) | Transaction_Service_DB | 8082 |
| interestcalculationservice | Interest calculation | Shared with savingscontractservice (read-only) | 8083 |
| savinglifecycleservice | Settlement/lifecycle, calls interestcalculationservice API | Lifecycle_Service_DB | 8084 |

**Technology Stack:** Java 25, Spring Boot 4.0.6, Gradle 9.4.1, PostgreSQL 16, Hibernate (Spring Data JPA), Docker, Kubernetes, Kong (API Gateway), Keycloak (Auth), Lombok, Spring Validation, Spring Actuator with Micrometer/Prometheus.

## Architecture

### High-Level Architecture

```mermaid
graph TB
    Client[Bank Operator / Client]
    Kong[Kong API Gateway]
    KC[Keycloak]
    
    CS[customerservice :8081]
    SCS[savingscontractservice :8082]
    ICS[interestcalculationservice :8083]
    SLS[savinglifecycleservice :8084]
    
    DB1[(Customer_Service_DB)]
    DB2[(Transaction_Service_DB)]
    DB3[(Lifecycle_Service_DB)]
    
    Client --> Kong
    Kong --> KC
    Kong --> CS
    Kong --> SCS
    Kong --> ICS
    Kong --> SLS
    
    CS --> DB1
    SCS --> DB2
    ICS --> DB2
    SLS --> DB3
    SLS -->|REST call| ICS
```

### Layered Architecture (per service)

Each microservice follows the same package structure:

```
com.bank.{service_name}/
├── {ServiceName}Application.java       # @SpringBootApplication entry point
├── config/
│   └── ApplicationConfig.java          # @Configuration beans (RestTemplate, etc.)
├── controller/
│   └── {Resource}Controller.java       # @RestController, request mapping
├── service/
│   ├── {Resource}Service.java          # Interface
│   └── impl/
│       └── {Resource}ServiceImpl.java  # @Service implementation
├── repository/
│   └── {Resource}Repository.java       # JpaRepository interface
├── entity/
│   ├── {Entity}.java                   # @Entity JPA class
│   └── {Enum}.java                     # Status enums
├── dto/
│   ├── request/
│   │   ├── Create{Resource}Request.java
│   │   └── Update{Resource}Request.java
│   └── response/
│       └── {Resource}Response.java
├── exception/
│   ├── {Resource}NotFoundException.java
│   ├── Invalid{Resource}StateException.java
│   ├── ErrorResponse.java
│   └── GlobalExceptionHandler.java
└── mapper/
    └── {Resource}Mapper.java           # Static mapping methods
```

### Inter-Service Communication

The `savinglifecycleservice` calls `interestcalculationservice` via synchronous REST (RestTemplate). This is the only inter-service dependency.

```mermaid
sequenceDiagram
    participant Client
    participant SLS as savinglifecycleservice
    participant ICS as interestcalculationservice
    participant DB as Lifecycle_Service_DB

    Client->>SLS: POST /api/v1/settlements
    SLS->>ICS: POST /api/v1/interest-calculations
    ICS-->>SLS: InterestCalculationResponse (Interest_Amount)
    SLS->>DB: Persist settlement transaction
    SLS->>DB: Update payment account balance
    SLS-->>Client: SettlementResponse
```

## Components and Interfaces

### 1. Customer Service (customerservice)

**Base path:** `/api/v1/customers`

| Method | Path | Description |
|--------|------|-------------|
| POST | `/api/v1/customers` | Create new customer |
| GET | `/api/v1/customers` | List all customers |
| GET | `/api/v1/customers/{customerCode}` | Get customer by code |
| PUT | `/api/v1/customers/{customerCode}` | Update customer |
| DELETE | `/api/v1/customers/{customerCode}` | Soft delete customer |

**Request/Response DTOs:**

```java
// CreateCustomerRequest
{
  "customerName": "string (required, max 100)",
  "documentNumber": "string (required, max 20)",
  "documentType": "enum (required): CMND, CCCD, PASSPORT",
  "customerType": "enum (required): INDIVIDUAL, CORPORATE",
  "dateOfBirth": "LocalDate (required, not future)",
  "placeOfBirth": "string (optional)",
  "gender": "enum (required): MALE, FEMALE, OTHER",
  "address": "string (required, max 255)",
  "phone": "string (required, max 15, numeric only)",
  "email": "string (optional, valid email format)"
}

// CustomerResponse
{
  "customerCode": "string (9 digits)",
  "customerName": "string",
  "documentNumber": "string",
  "documentType": "enum",
  "customerType": "enum",
  "dateOfBirth": "LocalDate",
  "placeOfBirth": "string",
  "gender": "enum",
  "address": "string",
  "phone": "string",
  "email": "string",
  "status": "enum: ACTIVE, CLOSED",
  "createdDate": "LocalDate"
}
```

### 2. Savings Contract Service (savingscontractservice)

**Base path:** `/api/v1/savings-contracts`

| Method | Path | Description |
|--------|------|-------------|
| GET | `/api/v1/savings-contracts` | List all savings contracts |
| GET | `/api/v1/savings-contracts?acctId={acctId}` | Query by AcctId |
| PUT | `/api/v1/savings-contracts/{savingsAccount}` | Update savings contract |
| DELETE | `/api/v1/savings-contracts/{savingsAccount}` | Soft delete |

**Request/Response DTOs:**

```java
// UpdateSavingsContractRequest
{
  "currency": "string",
  "term": "int",
  "termType": "enum: MONTH, YEAR",
  "productType": "string",
  "interestRate": "BigDecimal",
  "interestPaymentMethod": "enum: END_OF_TERM, MONTHLY",
  "acctId": "string",
  "acctCurr": "string"
}

// SavingsContractResponse
{
  "savingsAccount": "string",
  "currency": "string",
  "term": "int",
  "termType": "enum",
  "productType": "string",
  "interestRate": "BigDecimal",
  "interestPaymentMethod": "enum",
  "acctId": "string",
  "acctCurr": "string",
  "tranDate": "LocalDate",
  "tranId": "string",
  "dueDate": "LocalDate",
  "openDate": "LocalDate",
  "status": "enum: ACTIVE, CLOSED"
}
```

### 3. Interest Calculation Service (interestcalculationservice)

**Base path:** `/api/v1/interest-calculations`

| Method | Path | Description |
|--------|------|-------------|
| POST | `/api/v1/interest-calculations` | Calculate interest |

**Request/Response DTOs:**

```java
// InterestCalculationRequest
{
  "savingsAccount": "string (required)",
  "settlementDate": "LocalDate (required, not before openDate)"
}

// InterestCalculationResponse
{
  "savingsAccount": "string",
  "principalAmount": "BigDecimal",
  "annualInterestRate": "BigDecimal",
  "openDate": "LocalDate",
  "settlementDate": "LocalDate",
  "depositMonths": "int",
  "interestAmount": "BigDecimal (rounded to 2 decimal places)"
}
```

**Calculation Formula:**
```
Interest_Amount = principalAmount × (annualInterestRate / 12) × depositMonths
depositMonths = complete calendar months between openDate and settlementDate
```

### 4. Saving Lifecycle Service (savinglifecycleservice)

**Base path:** `/api/v1/settlements`

| Method | Path | Description |
|--------|------|-------------|
| POST | `/api/v1/settlements` | Create settlement |
| GET | `/api/v1/settlements` | List all settlements |
| GET | `/api/v1/settlements/{transactionNumber}` | Get by transaction number |

**Request/Response DTOs:**

```java
// CreateSettlementRequest
{
  "savingsAccount": "string (required)",
  "settlementDate": "LocalDate (required)",
  "paymentAccountNumber": "string (required)",
  "settlementAmount": "BigDecimal (required, > 0)",
  "settlementType": "string (required)",
  "description": "string (optional, max 255)",
  "currency": "string (required)"
}

// SettlementResponse
{
  "transactionNumber": "string (generated)",
  "executionDate": "LocalDate (current date)",
  "savingsAccount": "string",
  "settlementDate": "LocalDate",
  "paymentAccountNumber": "string",
  "settlementAmount": "BigDecimal",
  "settlementType": "string",
  "description": "string",
  "currency": "string",
  "accountingDate": "LocalDate (current date)",
  "interestAmount": "BigDecimal",
  "updatedBalance": "BigDecimal"
}
```

## Data Models

### Customer Entity (Customer_Service_DB)

```sql
CREATE TABLE customers (
    customer_code VARCHAR(9) PRIMARY KEY,
    customer_name VARCHAR(100) NOT NULL,
    document_number VARCHAR(20) NOT NULL,
    document_type VARCHAR(20) NOT NULL,
    customer_type VARCHAR(20) NOT NULL,
    date_of_birth DATE NOT NULL,
    place_of_birth VARCHAR(255),
    gender VARCHAR(10) NOT NULL,
    address VARCHAR(255) NOT NULL,
    phone VARCHAR(15) NOT NULL,
    email VARCHAR(255),
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    created_date DATE NOT NULL,
    CONSTRAINT uq_document UNIQUE (document_number, document_type)
);
```

```java
@Entity
@Table(name = "customers", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"document_number", "document_type"})
})
public class Customer {
    @Id
    @Column(name = "customer_code", length = 9)
    private String customerCode;

    @Column(name = "customer_name", length = 100, nullable = false)
    private String customerName;

    @Column(name = "document_number", length = 20, nullable = false)
    private String documentNumber;

    @Enumerated(EnumType.STRING)
    @Column(name = "document_type", length = 20, nullable = false)
    private DocumentType documentType;

    @Enumerated(EnumType.STRING)
    @Column(name = "customer_type", length = 20, nullable = false)
    private CustomerType customerType;

    @Column(name = "date_of_birth", nullable = false)
    private LocalDate dateOfBirth;

    @Column(name = "place_of_birth")
    private String placeOfBirth;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Gender gender;

    @Column(nullable = false)
    private String address;

    @Column(length = 15, nullable = false)
    private String phone;

    private String email;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private CustomerStatus status;

    @Column(name = "created_date", nullable = false)
    private LocalDate createdDate;
}
```

### Savings Contract Entity (Transaction_Service_DB)

```sql
CREATE TABLE savings_contracts (
    savings_account VARCHAR(20) PRIMARY KEY,
    currency VARCHAR(10) NOT NULL,
    term INT NOT NULL,
    term_type VARCHAR(10) NOT NULL,
    product_type VARCHAR(50) NOT NULL,
    interest_rate NUMERIC(8,4) NOT NULL,
    interest_payment_method VARCHAR(20) NOT NULL,
    acct_id VARCHAR(10) NOT NULL,
    acct_curr VARCHAR(10) NOT NULL,
    tran_date DATE NOT NULL,
    tran_id VARCHAR(50) NOT NULL,
    due_date DATE NOT NULL,
    open_date DATE NOT NULL,
    principal_amount NUMERIC(18,2) NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE'
);
```

```java
@Entity
@Table(name = "savings_contracts")
public class SavingsContract {
    @Id
    @Column(name = "savings_account", length = 20)
    private String savingsAccount;

    @Column(length = 10, nullable = false)
    private String currency;

    @Column(nullable = false)
    private Integer term;

    @Enumerated(EnumType.STRING)
    @Column(name = "term_type", length = 10, nullable = false)
    private TermType termType;

    @Column(name = "product_type", length = 50, nullable = false)
    private String productType;

    @Column(name = "interest_rate", precision = 8, scale = 4, nullable = false)
    private BigDecimal interestRate;

    @Enumerated(EnumType.STRING)
    @Column(name = "interest_payment_method", length = 20, nullable = false)
    private InterestPaymentMethod interestPaymentMethod;

    @Column(name = "acct_id", length = 10, nullable = false)
    private String acctId;

    @Column(name = "acct_curr", length = 10, nullable = false)
    private String acctCurr;

    @Column(name = "tran_date", nullable = false)
    private LocalDate tranDate;

    @Column(name = "tran_id", length = 50, nullable = false)
    private String tranId;

    @Column(name = "due_date", nullable = false)
    private LocalDate dueDate;

    @Column(name = "open_date", nullable = false)
    private LocalDate openDate;

    @Column(name = "principal_amount", precision = 18, scale = 2, nullable = false)
    private BigDecimal principalAmount;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ContractStatus status;
}
```

### Settlement Transaction Entity (Lifecycle_Service_DB)

```sql
CREATE TABLE settlement_transactions (
    transaction_number VARCHAR(20) PRIMARY KEY,
    execution_date DATE NOT NULL,
    savings_account VARCHAR(20) NOT NULL,
    settlement_date DATE NOT NULL,
    payment_account_number VARCHAR(10) NOT NULL,
    settlement_amount NUMERIC(18,2) NOT NULL,
    settlement_type VARCHAR(50) NOT NULL,
    description VARCHAR(255),
    currency VARCHAR(10) NOT NULL,
    accounting_date DATE NOT NULL,
    interest_amount NUMERIC(18,2) NOT NULL
);
```

```java
@Entity
@Table(name = "settlement_transactions")
public class SettlementTransaction {
    @Id
    @Column(name = "transaction_number", length = 20)
    private String transactionNumber;

    @Column(name = "execution_date", nullable = false)
    private LocalDate executionDate;

    @Column(name = "savings_account", length = 20, nullable = false)
    private String savingsAccount;

    @Column(name = "settlement_date", nullable = false)
    private LocalDate settlementDate;

    @Column(name = "payment_account_number", length = 10, nullable = false)
    private String paymentAccountNumber;

    @Column(name = "settlement_amount", precision = 18, scale = 2, nullable = false)
    private BigDecimal settlementAmount;

    @Column(name = "settlement_type", length = 50, nullable = false)
    private String settlementType;

    @Column(length = 255)
    private String description;

    @Column(length = 10, nullable = false)
    private String currency;

    @Column(name = "accounting_date", nullable = false)
    private LocalDate accountingDate;

    @Column(name = "interest_amount", precision = 18, scale = 2, nullable = false)
    private BigDecimal interestAmount;
}
```

### Enumerations

```java
public enum CustomerStatus { ACTIVE, CLOSED }
public enum DocumentType { CMND, CCCD, PASSPORT }
public enum CustomerType { INDIVIDUAL, CORPORATE }
public enum Gender { MALE, FEMALE, OTHER }
public enum TermType { MONTH, YEAR }
public enum InterestPaymentMethod { END_OF_TERM, MONTHLY }
public enum ContractStatus { ACTIVE, CLOSED }
```



## Correctness Properties

*A property is a characteristic or behavior that should hold true across all valid executions of a system—essentially, a formal statement about what the system should do. Properties serve as the bridge between human-readable specifications and machine-verifiable correctness guarantees.*

### Property 1: Customer creation round-trip

*For any* valid customer creation request (with valid name, document number, document type, customer type, date of birth, gender, address, phone), creating the customer and then querying by the returned Customer_Code SHALL return a record where all field values match the original request, status is ACTIVE, and created date is the current date.

**Validates: Requirements 1.2, 1.3, 2.1**

### Property 2: Customer_Code format invariant

*For any* valid customer creation request, the generated Customer_Code SHALL be a string of exactly 9 numeric digits (matching pattern `[0-9]{9}`) with a numeric value in the range 000000001 to 999999999.

**Validates: Requirements 1.1**

### Property 3: Invalid input rejection

*For any* customer creation or update request containing at least one invalid field (missing required field, email not matching standard format, phone containing non-numeric characters, or date of birth in the future), the service SHALL return a validation error response and SHALL NOT persist any changes to the database.

**Validates: Requirements 1.4, 1.5, 2.3, 4.4**

### Property 4: Customer list ordering

*For any* set of customer records in the database, the list-all endpoint SHALL return them ordered by created date descending, such that for any two adjacent records in the response, the first record's created date is greater than or equal to the second record's created date.

**Validates: Requirements 3.1**

### Property 5: Customer update preserves immutable fields

*For any* valid update request on an existing customer, the resulting record SHALL have Customer_Code, status, and created date unchanged from their pre-update values, while only the explicitly provided updatable fields are modified.

**Validates: Requirements 4.1, 4.5**

### Property 6: Customer soft delete preserves data

*For any* active customer, performing a soft delete SHALL change only the status field to CLOSED while all other field values (customer name, document number, document type, customer type, date of birth, place of birth, gender, address, phone, email, created date) remain identical to their pre-deletion values.

**Validates: Requirements 5.1, 5.3**

### Property 7: Savings contract mapping completeness

*For any* savings contract entity in the database, the response DTO SHALL contain all specified fields (savings account, currency, term, term type, product type, interest rate, interest payment method, acctId, acctCurr, tranDate, tranId, dueDate, openDate, status) with values matching the entity.

**Validates: Requirements 6.2**

### Property 8: Savings contract query by AcctId filtering

*For any* AcctId that exists in the database, querying savings contracts by that AcctId SHALL return only records whose acctId field matches the queried value, and SHALL return all such matching records.

**Validates: Requirements 7.1**

### Property 9: Savings contract update modifies only specified fields

*For any* valid update request on an existing active savings contract, the resulting record SHALL have only the provided fields modified while all non-provided fields and the savings account identifier remain unchanged.

**Validates: Requirements 8.1**

### Property 10: Savings contract soft delete preserves data

*For any* active savings contract, performing a soft delete SHALL change only the status field to CLOSED while all other field values remain identical to their pre-deletion values.

**Validates: Requirements 9.1, 9.3**

### Property 11: Interest calculation formula correctness

*For any* valid savings contract with principal amount P, annual interest rate R, open date D1, and settlement date D2 (where D2 >= D1), the calculated interest amount SHALL equal P × (R / 12) × M, where M is the number of complete calendar months between D1 and D2, and the result SHALL be rounded to exactly 2 decimal places.

**Validates: Requirements 10.1, 10.2, 10.3**

### Property 12: Settlement balance calculation

*For any* valid settlement with current payment account balance B, settlement amount S, and calculated interest amount I, the updated payment account balance SHALL equal B + S + I.

**Validates: Requirements 11.4**

### Property 13: Settlement round-trip persistence

*For any* successfully created settlement transaction, querying by the generated transaction number SHALL return a record where all field values (execution date, savings account, settlement date, payment account number, settlement amount, settlement type, description, currency, accounting date, interest amount) match the original settlement operation.

**Validates: Requirements 11.7, 12.2**

## Error Handling

### Error Response Format

All services use a consistent error response structure following the `accountservicebank` pattern:

```java
@Builder
@Getter
@Setter
public class ErrorResponse {
    private String errorCode;
    private String message;
    private LocalDateTime timestamp;
    private List<FieldError> fieldErrors; // for validation errors
}

@Builder
@Getter
@Setter
public class FieldError {
    private String field;
    private String message;
}
```

### Error Categories and HTTP Status Codes

| Error Type | HTTP Status | Error Code Pattern | Example |
|-----------|-------------|-------------------|---------|
| Resource not found | 404 | `{RESOURCE}_NOT_FOUND` | `CUSTOMER_NOT_FOUND` |
| Validation failure | 400 | `VALIDATION_ERROR` | Missing required field |
| Invalid state | 400 | `INVALID_{RESOURCE}_STATE` | Already closed |
| Duplicate resource | 409 | `DUPLICATE_{RESOURCE}` | Same document number/type |
| Code generation failure | 500 | `CODE_GENERATION_FAILED` | Customer code collision |
| External service failure | 502 | `SERVICE_UNAVAILABLE` | Interest service down |
| Database unavailable | 503 | `DATABASE_UNAVAILABLE` | Connection failure |

### Global Exception Handler (per service)

```java
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleNotFound(ResourceNotFoundException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
            .body(ErrorResponse.builder()
                .errorCode(ex.getErrorCode())
                .message(ex.getMessage())
                .timestamp(LocalDateTime.now())
                .build());
    }

    @ExceptionHandler(InvalidResourceStateException.class)
    public ResponseEntity<ErrorResponse> handleInvalidState(InvalidResourceStateException ex) {
        return ResponseEntity.badRequest()
            .body(ErrorResponse.builder()
                .errorCode(ex.getErrorCode())
                .message(ex.getMessage())
                .timestamp(LocalDateTime.now())
                .build());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidation(MethodArgumentNotValidException ex) {
        List<FieldError> fieldErrors = ex.getBindingResult().getFieldErrors().stream()
            .map(e -> FieldError.builder()
                .field(e.getField())
                .message(e.getDefaultMessage())
                .build())
            .toList();
        return ResponseEntity.badRequest()
            .body(ErrorResponse.builder()
                .errorCode("VALIDATION_ERROR")
                .message("Request validation failed")
                .timestamp(LocalDateTime.now())
                .fieldErrors(fieldErrors)
                .build());
    }

    @ExceptionHandler(DuplicateResourceException.class)
    public ResponseEntity<ErrorResponse> handleDuplicate(DuplicateResourceException ex) {
        return ResponseEntity.status(HttpStatus.CONFLICT)
            .body(ErrorResponse.builder()
                .errorCode(ex.getErrorCode())
                .message(ex.getMessage())
                .timestamp(LocalDateTime.now())
                .build());
    }

    @ExceptionHandler(ExternalServiceException.class)
    public ResponseEntity<ErrorResponse> handleExternalService(ExternalServiceException ex) {
        return ResponseEntity.status(HttpStatus.BAD_GATEWAY)
            .body(ErrorResponse.builder()
                .errorCode("SERVICE_UNAVAILABLE")
                .message(ex.getMessage())
                .timestamp(LocalDateTime.now())
                .build());
    }
}
```

### Inter-Service Error Handling (savinglifecycleservice)

When calling `interestcalculationservice`:
- Wrap RestTemplate calls in try-catch for `RestClientException`
- On failure: return 502 with `SERVICE_UNAVAILABLE` error code
- Do NOT update payment account balance if interest calculation fails
- Log the failure with correlation details for debugging

## Testing Strategy

### Dual Testing Approach

**Unit Tests (JUnit 5 + Mockito):**
- Test service layer logic with mocked repositories
- Test mapper correctness
- Test validation logic
- Test error handling paths
- Test specific edge cases (empty inputs, boundary values, already-closed states)

**Property-Based Tests (jqwik):**
- Library: [jqwik](https://jqwik.net/) — the standard PBT library for JUnit 5 on the JVM
- Minimum 100 iterations per property test
- Each property test references its design document property
- Tag format: `Feature: savings-microservices, Property {number}: {property_text}`

**Property Test Configuration:**
```java
@Property(tries = 100)
@Tag("Feature: savings-microservices, Property 11: Interest calculation formula correctness")
void interestCalculationIsCorrect(@ForAll @BigRange(min = "0.01", max = "999999999.99") BigDecimal principal,
                                   @ForAll @BigRange(min = "0.0001", max = "0.50") BigDecimal rate,
                                   @ForAll @IntRange(min = 1, max = 360) int months) {
    // verify formula
}
```

**Integration Tests (Spring Boot Test + Testcontainers):**
- Test full request/response cycle through controllers
- Test database persistence with real PostgreSQL (Testcontainers)
- Test inter-service communication (savinglifecycleservice → interestcalculationservice)
- Test error scenarios (database unavailable, service unavailable)

### Test Dependencies (build.gradle addition)

```groovy
testImplementation 'net.jqwik:jqwik:1.9.2'
testImplementation 'org.testcontainers:postgresql:1.20.4'
testImplementation 'org.testcontainers:junit-jupiter:1.20.4'
```

### Property Tests by Service

| Service | Properties | Focus |
|---------|-----------|-------|
| customerservice | 1, 2, 3, 4, 5, 6 | CRUD round-trip, code generation, validation, ordering, soft delete |
| savingscontractservice | 7, 8, 9, 10 | Mapping, filtering, update, soft delete |
| interestcalculationservice | 11 | Formula correctness, rounding, month calculation |
| savinglifecycleservice | 12, 13 | Balance calculation, settlement persistence |

### Unit Test Focus Areas

- Customer code generation (9-digit format, uniqueness retry)
- Duplicate document detection
- Partial update logic (only provided fields change)
- Soft delete state transitions (ACTIVE → CLOSED, already CLOSED → error)
- Interest calculation edge cases (same-day settlement = 0 months, leap years)
- Settlement orchestration (service call ordering, rollback on failure)
