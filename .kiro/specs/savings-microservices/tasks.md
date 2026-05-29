# Implementation Plan: Savings Microservices

## Overview

Implementation of 4 new microservices (customerservice, savingscontractservice, interestcalculationservice, savinglifecycleservice) following the layered architecture and conventions of the existing accountservicebank project. Each service is a standalone Spring Boot application with Gradle build, PostgreSQL database, Docker support, and full REST API.

## Tasks

- [x] 1. Set up Customer Service project structure and infrastructure
  - [x] 1.1 Create Gradle project with build.gradle, settings.gradle, and gradle wrapper
    - Create `backend/customerservice/` directory
    - Create `build.gradle` with Spring Boot 4.0.6, Java 25, dependencies (spring-boot-starter-data-jpa, spring-boot-starter-validation, spring-boot-starter-webmvc, spring-boot-starter-actuator, micrometer-registry-prometheus, lombok, postgresql, jqwik, testcontainers)
    - Create `settings.gradle` with project name `customerservice`
    - Copy gradle wrapper files from accountservicebank
    - _Requirements: 13.1_

  - [x] 1.2 Create Dockerfile and docker-compose.yml for Customer Service
    - Create multi-stage `Dockerfile` (eclipse-temurin:25-jdk builder + runtime, Gradle 9.4.1)
    - Create `docker-compose.yml` with PostgreSQL 16 service (port 5433, db: customerservicedb) and app service (port 8081)
    - Create `db-init.sql` with customers table schema including unique constraint on (document_number, document_type)
    - _Requirements: 13.9_

  - [x] 1.3 Create application configuration and main class
    - Create `src/main/java/com/bank/customer/CustomerServiceApplication.java` with @SpringBootApplication
    - Create `src/main/resources/application.yml` with datasource config, JPA/Hibernate settings, server port 8081
    - Create `src/main/java/com/bank/customer/config/ApplicationConfig.java` with @Configuration
    - _Requirements: 13.1, 13.5_

  - [x] 1.4 Create entity classes and enums for Customer Service
    - Create `entity/Customer.java` with @Entity, all fields (customerCode, customerName, documentNumber, documentType, customerType, dateOfBirth, placeOfBirth, gender, address, phone, email, status, createdDate), @PrePersist for createdDate
    - Create `entity/CustomerStatus.java` enum (ACTIVE, CLOSED)
    - Create `entity/DocumentType.java` enum (CMND, CCCD, PASSPORT)
    - Create `entity/CustomerType.java` enum (INDIVIDUAL, CORPORATE)
    - Create `entity/Gender.java` enum (MALE, FEMALE, OTHER)
    - _Requirements: 1.2, 13.5_

  - [x] 1.5 Create repository, DTOs, and mapper for Customer Service
    - Create `repository/CustomerRepository.java` extending JpaRepository with custom query methods (findByDocumentNumberAndDocumentType, existsByCustomerCode, findAllByOrderByCreatedDateDesc)
    - Create `dto/request/CreateCustomerRequest.java` with validation annotations (@NotBlank, @Size, @NotNull, @Past, @Email, @Pattern)
    - Create `dto/request/UpdateCustomerRequest.java` with optional fields
    - Create `dto/response/CustomerResponse.java`
    - Create `mapper/CustomerMapper.java` with static toResponse and toEntity methods
    - _Requirements: 1.1, 1.2, 1.4, 2.1, 4.1, 13.5_

  - [x] 1.6 Create exception classes for Customer Service
    - Create `exception/CustomerNotFoundException.java` extending RuntimeException with errorCode field
    - Create `exception/InvalidCustomerStateException.java` extending RuntimeException with errorCode field
    - Create `exception/DuplicateCustomerException.java` extending RuntimeException with errorCode field
    - Create `exception/ErrorResponse.java` with errorCode, message, timestamp, fieldErrors
    - Create `exception/FieldError.java` with field and message
    - Create `exception/GlobalExceptionHandler.java` with @RestControllerAdvice handling MethodArgumentNotValidException, CustomerNotFoundException, InvalidCustomerStateException, DuplicateCustomerException
    - _Requirements: 1.4, 1.5, 1.7, 2.2, 2.3, 3.5, 4.3, 4.4, 5.2, 5.4, 5.5_

- [x] 2. Implement Customer Service business logic
  - [x] 2.1 Implement CustomerService interface and CustomerServiceImpl
    - Create `service/CustomerService.java` interface with methods: create, findByCustomerCode, findAll, update, delete
    - Create `service/impl/CustomerServiceImpl.java` with @Service
    - Implement `create`: generate unique 9-digit Customer_Code (up to 5 retries), check duplicate document, persist with status ACTIVE and current date
    - Implement `findByCustomerCode`: query by code, throw CustomerNotFoundException if not found, validate 9-digit format
    - Implement `findAll`: return all customers ordered by createdDate descending
    - Implement `update`: partial update of allowed fields only, reject if not found, validate input
    - Implement `delete`: soft delete (set status to CLOSED), reject if already CLOSED or not found
    - _Requirements: 1.1, 1.2, 1.3, 1.6, 1.7, 2.1, 2.2, 2.3, 3.1, 3.2, 3.3, 3.4, 4.1, 4.2, 4.3, 4.4, 4.5, 5.1, 5.2, 5.3, 5.4, 5.5_

  - [x] 2.2 Implement CustomerController
    - Create `controller/CustomerController.java` with @RestController @RequestMapping("/api/v1/customers")
    - POST `/` → create customer
    - GET `/` → list all customers
    - GET `/{customerCode}` → get by customer code
    - PUT `/{customerCode}` → update customer
    - DELETE `/{customerCode}` → soft delete customer
    - Use @Valid on request bodies
    - _Requirements: 14.1, 14.5, 14.6, 14.7, 14.8, 14.9, 14.10, 14.11_

  - [ ]* 2.3 Write property tests for Customer Service (Properties 1-6)
    - **Property 1: Customer creation round-trip** — create customer then query by code, verify all fields match
    - **Property 2: Customer_Code format invariant** — verify generated code is exactly 9 numeric digits in range 000000001-999999999
    - **Property 3: Invalid input rejection** — verify invalid requests return validation error and no DB changes
    - **Property 4: Customer list ordering** — verify list-all returns records ordered by createdDate descending
    - **Property 5: Customer update preserves immutable fields** — verify customerCode, status, createdDate unchanged after update
    - **Property 6: Customer soft delete preserves data** — verify only status changes to CLOSED, all other fields unchanged
    - **Validates: Requirements 1.1, 1.2, 1.3, 1.4, 1.5, 2.1, 2.3, 3.1, 4.1, 4.5, 5.1, 5.3**

  - [ ]* 2.4 Write unit tests for Customer Service
    - Test customer code generation (9-digit format, uniqueness retry up to 5 attempts)
    - Test duplicate document detection (same documentNumber + documentType)
    - Test partial update logic (only provided fields change)
    - Test soft delete state transitions (ACTIVE → CLOSED, already CLOSED → error)
    - Test validation edge cases (empty name, future date of birth, invalid email, non-numeric phone)
    - _Requirements: 1.1, 1.4, 1.5, 1.6, 1.7, 4.1, 4.5, 5.1, 5.4_

- [x] 3. Checkpoint - Customer Service
  - Ensure all tests pass, ask the user if questions arise.

- [x] 4. Set up Savings Contract Service project structure and infrastructure
  - [x] 4.1 Create Gradle project with build.gradle, settings.gradle, and gradle wrapper
    - Create `backend/savingscontractservice/` directory
    - Create `build.gradle` with same dependencies as customerservice
    - Create `settings.gradle` with project name `savingscontractservice`
    - Copy gradle wrapper files from accountservicebank
    - _Requirements: 13.2_

  - [x] 4.2 Create Dockerfile and docker-compose.yml for Savings Contract Service
    - Create multi-stage `Dockerfile` (same pattern as customerservice)
    - Create `docker-compose.yml` with PostgreSQL 16 service (port 5434, db: transactionservicedb) and app service (port 8082)
    - Create `db-init.sql` with savings_contracts table schema including principal_amount and status columns
    - _Requirements: 13.10_

  - [x] 4.3 Create application configuration and main class
    - Create `src/main/java/com/bank/savingscontract/SavingsContractServiceApplication.java`
    - Create `src/main/resources/application.yml` with datasource config, server port 8082
    - Create `src/main/java/com/bank/savingscontract/config/ApplicationConfig.java`
    - _Requirements: 13.2, 13.6_

  - [x] 4.4 Create entity classes and enums for Savings Contract Service
    - Create `entity/SavingsContract.java` with @Entity, all fields (savingsAccount, currency, term, termType, productType, interestRate, interestPaymentMethod, acctId, acctCurr, tranDate, tranId, dueDate, openDate, principalAmount, status)
    - Create `entity/TermType.java` enum (MONTH, YEAR)
    - Create `entity/InterestPaymentMethod.java` enum (END_OF_TERM, MONTHLY)
    - Create `entity/ContractStatus.java` enum (ACTIVE, CLOSED)
    - _Requirements: 6.2, 13.6_

  - [x] 4.5 Create repository, DTOs, and mapper for Savings Contract Service
    - Create `repository/SavingsContractRepository.java` extending JpaRepository with findByAcctId method
    - Create `dto/request/UpdateSavingsContractRequest.java` with validation annotations
    - Create `dto/response/SavingsContractResponse.java`
    - Create `mapper/SavingsContractMapper.java` with static mapping methods
    - _Requirements: 6.2, 7.1, 8.1, 13.6_

  - [x] 4.6 Create exception classes for Savings Contract Service
    - Create `exception/SavingsContractNotFoundException.java`
    - Create `exception/InvalidContractStateException.java`
    - Create `exception/ErrorResponse.java` and `exception/FieldError.java`
    - Create `exception/GlobalExceptionHandler.java`
    - _Requirements: 6.4, 7.2, 7.3, 8.3, 8.4, 8.5, 9.2, 9.4_

- [x] 5. Implement Savings Contract Service business logic
  - [x] 5.1 Implement SavingsContractService interface and SavingsContractServiceImpl
    - Create `service/SavingsContractService.java` interface with methods: findAll, findByAcctId, update, delete
    - Create `service/impl/SavingsContractServiceImpl.java` with @Service
    - Implement `findAll`: return all savings contracts
    - Implement `findByAcctId`: query by acctId, throw not-found if empty, validate acctId not null/blank
    - Implement `update`: update allowed fields, reject if not found or status CLOSED
    - Implement `delete`: soft delete (set status to CLOSED), reject if already CLOSED or not found
    - _Requirements: 6.1, 6.2, 6.3, 6.4, 7.1, 7.2, 7.3, 8.1, 8.2, 8.3, 8.4, 8.5, 9.1, 9.2, 9.3, 9.4_

  - [x] 5.2 Implement SavingsContractController
    - Create `controller/SavingsContractController.java` with @RestController @RequestMapping("/api/v1/savings-contracts")
    - GET `/` → list all (optional query param acctId for filtering)
    - PUT `/{savingsAccount}` → update savings contract
    - DELETE `/{savingsAccount}` → soft delete
    - _Requirements: 14.2, 14.6, 14.7, 14.8, 14.9, 14.10, 14.11_

  - [ ]* 5.3 Write property tests for Savings Contract Service (Properties 7-10)
    - **Property 7: Savings contract mapping completeness** — verify response DTO contains all fields matching entity
    - **Property 8: Savings contract query by AcctId filtering** — verify only matching records returned
    - **Property 9: Savings contract update modifies only specified fields** — verify non-provided fields unchanged
    - **Property 10: Savings contract soft delete preserves data** — verify only status changes to CLOSED
    - **Validates: Requirements 6.2, 7.1, 8.1, 9.1, 9.3**

  - [ ]* 5.4 Write unit tests for Savings Contract Service
    - Test findAll returns all records
    - Test findByAcctId with valid/invalid/null acctId
    - Test update with valid request, not-found, and closed contract
    - Test soft delete state transitions
    - _Requirements: 6.1, 6.3, 7.1, 7.2, 7.3, 8.1, 8.3, 8.5, 9.1, 9.2, 9.4_

- [x] 6. Checkpoint - Savings Contract Service
  - Ensure all tests pass, ask the user if questions arise.

- [x] 7. Set up Interest Calculation Service project structure and infrastructure
  - [x] 7.1 Create Gradle project with build.gradle, settings.gradle, and gradle wrapper
    - Create `backend/interestcalculationservice/` directory
    - Create `build.gradle` with same dependencies as other services
    - Create `settings.gradle` with project name `interestcalculationservice`
    - Copy gradle wrapper files from accountservicebank
    - _Requirements: 13.3_

  - [x] 7.2 Create Dockerfile and docker-compose.yml for Interest Calculation Service
    - Create multi-stage `Dockerfile`
    - Create `docker-compose.yml` with PostgreSQL 16 service (port 5435, db: transactionservicedb) and app service (port 8083)
    - Create `db-init.sql` with savings_contracts table schema (shared DB with savingscontractservice, read-only access)
    - _Requirements: 13.11_

  - [x] 7.3 Create application configuration and main class
    - Create `src/main/java/com/bank/interestcalculation/InterestCalculationServiceApplication.java`
    - Create `src/main/resources/application.yml` with datasource config, server port 8083
    - Create `src/main/java/com/bank/interestcalculation/config/ApplicationConfig.java`
    - _Requirements: 13.3, 13.7_

  - [x] 7.4 Create entity classes and enums for Interest Calculation Service
    - Create `entity/SavingsContract.java` with @Entity (read-only view of savings_contracts table with fields needed for calculation: savingsAccount, principalAmount, interestRate, openDate, status)
    - Create `entity/ContractStatus.java` enum (ACTIVE, CLOSED)
    - _Requirements: 10.1, 13.7_

  - [x] 7.5 Create repository, DTOs, and mapper for Interest Calculation Service
    - Create `repository/SavingsContractRepository.java` extending JpaRepository (read-only)
    - Create `dto/request/InterestCalculationRequest.java` with @NotBlank savingsAccount, @NotNull settlementDate
    - Create `dto/response/InterestCalculationResponse.java` with savingsAccount, principalAmount, annualInterestRate, openDate, settlementDate, depositMonths, interestAmount
    - Create `mapper/InterestCalculationMapper.java`
    - _Requirements: 10.1, 10.3, 13.7_

  - [x] 7.6 Create exception classes for Interest Calculation Service
    - Create `exception/SavingsContractNotFoundException.java`
    - Create `exception/InvalidContractStateException.java`
    - Create `exception/ErrorResponse.java` and `exception/FieldError.java`
    - Create `exception/GlobalExceptionHandler.java`
    - _Requirements: 10.4, 10.5, 10.6_

- [x] 8. Implement Interest Calculation Service business logic
  - [x] 8.1 Implement InterestCalculationService interface and InterestCalculationServiceImpl
    - Create `service/InterestCalculationService.java` interface with method: calculate
    - Create `service/impl/InterestCalculationServiceImpl.java` with @Service
    - Implement `calculate`: retrieve savings contract, validate status not CLOSED, validate settlementDate >= openDate, calculate deposit months (complete calendar months between openDate and settlementDate), apply formula: principalAmount × (annualInterestRate / 12) × depositMonths, round to 2 decimal places
    - _Requirements: 10.1, 10.2, 10.3, 10.4, 10.5, 10.6_

  - [x] 8.2 Implement InterestCalculationController
    - Create `controller/InterestCalculationController.java` with @RestController @RequestMapping("/api/v1/interest-calculations")
    - POST `/` → calculate interest
    - Use @Valid on request body
    - _Requirements: 14.3, 14.5, 14.11_

  - [ ]* 8.3 Write property test for Interest Calculation Service (Property 11)
    - **Property 11: Interest calculation formula correctness** — for any valid principal P, rate R, and months M, verify result equals P × (R / 12) × M rounded to 2 decimal places
    - **Validates: Requirements 10.1, 10.2, 10.3**

  - [ ]* 8.4 Write unit tests for Interest Calculation Service
    - Test calculation with known values
    - Test deposit month calculation (same month = 0, partial months not counted)
    - Test edge cases (same-day settlement, leap year boundaries)
    - Test not-found savings account
    - Test already-closed savings account
    - Test settlement date before open date
    - _Requirements: 10.1, 10.2, 10.3, 10.4, 10.5, 10.6_

- [x] 9. Checkpoint - Interest Calculation Service
  - Ensure all tests pass, ask the user if questions arise.

- [x] 10. Set up Saving Lifecycle Service project structure and infrastructure
  - [x] 10.1 Create Gradle project with build.gradle, settings.gradle, and gradle wrapper
    - Create `backend/savinglifecycleservice/` directory
    - Create `build.gradle` with same dependencies as other services plus spring-boot-starter-web (for RestTemplate)
    - Create `settings.gradle` with project name `savinglifecycleservice`
    - Copy gradle wrapper files from accountservicebank
    - _Requirements: 13.4_

  - [x] 10.2 Create Dockerfile and docker-compose.yml for Saving Lifecycle Service
    - Create multi-stage `Dockerfile`
    - Create `docker-compose.yml` with PostgreSQL 16 service (port 5436, db: lifecycleservicedb) and app service (port 8084)
    - Create `db-init.sql` with settlement_transactions table schema
    - _Requirements: 13.12_

  - [x] 10.3 Create application configuration and main class
    - Create `src/main/java/com/bank/savinglifecycle/SavingLifecycleServiceApplication.java`
    - Create `src/main/resources/application.yml` with datasource config, server port 8084, interestcalculationservice base URL config
    - Create `src/main/java/com/bank/savinglifecycle/config/ApplicationConfig.java` with RestTemplate @Bean
    - _Requirements: 13.4, 13.8_

  - [x] 10.4 Create entity classes for Saving Lifecycle Service
    - Create `entity/SettlementTransaction.java` with @Entity, all fields (transactionNumber, executionDate, savingsAccount, settlementDate, paymentAccountNumber, settlementAmount, settlementType, description, currency, accountingDate, interestAmount)
    - _Requirements: 11.1, 11.7, 12.1_

  - [x] 10.5 Create repository, DTOs, and mapper for Saving Lifecycle Service
    - Create `repository/SettlementTransactionRepository.java` extending JpaRepository
    - Create `dto/request/CreateSettlementRequest.java` with validation annotations (@NotBlank, @NotNull, @Positive, @Size)
    - Create `dto/response/SettlementResponse.java` with all response fields including interestAmount and updatedBalance
    - Create `dto/response/InterestCalculationResponse.java` (DTO for interestcalculationservice API response)
    - Create `mapper/SettlementMapper.java`
    - _Requirements: 11.1, 11.6, 12.1, 12.2_

  - [x] 10.6 Create exception classes for Saving Lifecycle Service
    - Create `exception/SettlementNotFoundException.java`
    - Create `exception/InvalidSettlementStateException.java`
    - Create `exception/ExternalServiceException.java` for interestcalculationservice call failures
    - Create `exception/ErrorResponse.java` and `exception/FieldError.java`
    - Create `exception/GlobalExceptionHandler.java` handling all exception types including ExternalServiceException (502)
    - _Requirements: 11.8, 11.9, 11.10, 11.11, 12.3_

- [x] 11. Implement Saving Lifecycle Service business logic
  - [x] 11.1 Implement SettlementService interface and SettlementServiceImpl
    - Create `service/SettlementService.java` interface with methods: createSettlement, findAll, findByTransactionNumber
    - Create `service/impl/SettlementServiceImpl.java` with @Service
    - Implement `createSettlement`: validate savings account exists and not CLOSED, validate payment account exists, call interestcalculationservice API via RestTemplate, calculate new balance (currentBalance + settlementAmount + interestAmount), generate unique transaction number, set executionDate and accountingDate to current date, persist settlement transaction, update savings account status to CLOSED
    - Implement `findAll`: return all settlement transactions
    - Implement `findByTransactionNumber`: query by transaction number, throw not-found if missing
    - Handle RestClientException from interestcalculationservice call (return 502 error, do NOT update balance)
    - _Requirements: 11.1, 11.2, 11.3, 11.4, 11.5, 11.6, 11.7, 11.8, 11.9, 11.10, 11.11, 12.1, 12.2, 12.3, 12.4_

  - [x] 11.2 Implement SettlementController
    - Create `controller/SettlementController.java` with @RestController @RequestMapping("/api/v1/settlements")
    - POST `/` → create settlement
    - GET `/` → list all settlements
    - GET `/{transactionNumber}` → get by transaction number
    - Use @Valid on request body
    - _Requirements: 14.4, 14.5, 14.6, 14.7, 14.10, 14.11_

  - [ ]* 11.3 Write property tests for Saving Lifecycle Service (Properties 12-13)
    - **Property 12: Settlement balance calculation** — for any balance B, settlement amount S, and interest I, verify updated balance = B + S + I
    - **Property 13: Settlement round-trip persistence** — create settlement then query by transaction number, verify all fields match
    - **Validates: Requirements 11.4, 11.7, 12.2**

  - [ ]* 11.4 Write unit tests for Saving Lifecycle Service
    - Test settlement creation with valid inputs
    - Test transaction number generation (uniqueness)
    - Test balance calculation (currentBalance + settlementAmount + interestAmount)
    - Test not-found savings account
    - Test not-found payment account
    - Test already-closed savings account
    - Test interestcalculationservice unavailable (502 response, no balance update)
    - _Requirements: 11.1, 11.2, 11.3, 11.4, 11.8, 11.9, 11.10, 11.11_

- [x] 12. Final checkpoint - Ensure all services compile and tests pass
  - Ensure all tests pass, ask the user if questions arise.

## Notes

- Tasks marked with `*` are optional and can be skipped for faster MVP
- Each task references specific requirements for traceability
- Checkpoints ensure incremental validation per service
- Property tests validate universal correctness properties defined in the design document
- Unit tests validate specific examples and edge cases
- The interestcalculationservice and savingscontractservice share the same database (Transaction_Service_DB) — interestcalculationservice has read-only access
- The savinglifecycleservice depends on interestcalculationservice being available for settlement operations
- All services follow the same layered architecture pattern as accountservicebank

## Task Dependency Graph

```json
{
  "waves": [
    { "id": 0, "tasks": ["1.1", "4.1", "7.1", "10.1"] },
    { "id": 1, "tasks": ["1.2", "1.3", "4.2", "4.3", "7.2", "7.3", "10.2", "10.3"] },
    { "id": 2, "tasks": ["1.4", "1.5", "4.4", "4.5", "7.4", "7.5", "10.4", "10.5"] },
    { "id": 3, "tasks": ["1.6", "4.6", "7.6", "10.6"] },
    { "id": 4, "tasks": ["2.1", "5.1", "8.1", "11.1"] },
    { "id": 5, "tasks": ["2.2", "5.2", "8.2", "11.2"] },
    { "id": 6, "tasks": ["2.3", "2.4", "5.3", "5.4", "8.3", "8.4", "11.3", "11.4"] }
  ]
}
```
