# Implementation Plan: Auth Service

## Overview

This plan implements the auth-service microservice following the same layered architecture as accountservicebank (Controller → Service → Repository → Entity). Tasks are ordered to build foundational infrastructure first, then core domain logic, then security, then deployment configuration, with tests integrated alongside implementation.

## Tasks

- [x] 1. Set up project structure and build configuration
  - [x] 1.1 Initialize Gradle project with Spring Boot 4.x and Java 25
    - Create `backend/authservice/` directory structure mirroring accountservicebank
    - Create `settings.gradle` with `rootProject.name = 'authservice'`
    - Create `build.gradle` with plugins (java, spring-boot 4.0.6, dependency-management 1.1.7), group `com.bank.auth`, Java 25 toolchain
    - Add dependencies: spring-boot-starter-webmvc, spring-boot-starter-data-jpa, spring-boot-starter-validation, spring-boot-starter-actuator, spring-security-oauth2-resource-server, postgresql, lombok, micrometer-registry-prometheus
    - Add test dependencies: spring-boot-starter-test, spring-security-test, jqwik 1.9.2, testcontainers postgresql 1.20.4, testcontainers junit-jupiter 1.20.4
    - Create Gradle wrapper files (copy from accountservicebank)
    - Create `.gitignore` and `.dockerignore`
    - _Requirements: 1.1, 1.2, 1.6_

  - [x] 1.2 Create application entry point and configuration files
    - Create `src/main/java/com/bank/auth/AuthServiceApplication.java` with `@SpringBootApplication`
    - Create `src/main/resources/application.properties` with datasource, JPA, Keycloak, and actuator configuration
    - Use environment variable placeholders with default fallback values as specified in design
    - _Requirements: 1.1, 9.3_

- [x] 2. Implement domain entity and repository layer
  - [x] 2.1 Create AuthCredential JPA entity
    - Create `src/main/java/com/bank/auth/entity/AuthCredential.java`
    - Define fields: id (UUID, GenerationType.UUID), loginCode (unique, max 50), password (not null), createdAt, updatedAt
    - Implement `@PrePersist` and `@PreUpdate` lifecycle callbacks for timestamps
    - Use Lombok annotations: @Getter, @Setter, @Builder, @NoArgsConstructor, @AllArgsConstructor
    - _Requirements: 2.1_

  - [x] 2.2 Create AuthCredentialRepository interface
    - Create `src/main/java/com/bank/auth/repository/AuthCredentialRepository.java`
    - Extend `JpaRepository<AuthCredential, UUID>`
    - Add methods: `existsByLoginCode(String)`, `existsByLoginCodeAndIdNot(String, UUID)`, `findByLoginCodeContainingIgnoreCase(String)`
    - _Requirements: 2.2, 4.3_

  - [x] 2.3 Create database initialization script
    - Create `db-init.sql` with `CREATE TABLE IF NOT EXISTS auth_credentials` and index on login_code
    - Use `gen_random_uuid()` as default for id column
    - _Requirements: 9.1, 9.2_

- [x] 3. Implement DTOs, mapper, and validation
  - [x] 3.1 Create request and response DTOs
    - Create `src/main/java/com/bank/auth/dto/request/CreateAuthCredentialRequest.java` as record with @NotBlank, @Size validations on loginCode and password
    - Create `src/main/java/com/bank/auth/dto/request/UpdateAuthCredentialRequest.java` as record with @NotBlank @Size on loginCode, nullable password with @Size
    - Create `src/main/java/com/bank/auth/dto/response/AuthCredentialResponse.java` as record with id, loginCode, createdAt, updatedAt (no password field)
    - Create `src/main/java/com/bank/auth/dto/response/ErrorResponse.java` as record with timestamp, status, error, message, path, fieldErrors
    - _Requirements: 3.1, 3.2, 3.3, 4.1, 5.2, 10.1_

  - [x] 3.2 Create custom password validator annotation
    - Create `src/main/java/com/bank/auth/validation/ValidPassword.java` annotation
    - Create `src/main/java/com/bank/auth/validation/PasswordValidator.java` implementing `ConstraintValidator`
    - Validate: min 8 chars, max 72 chars, at least one uppercase, one lowercase, one digit
    - Collect all unmet requirements and report them in the constraint violation message
    - _Requirements: 5.3, 5.5, 5.6_

  - [x] 3.3 Create AuthCredentialMapper
    - Create `src/main/java/com/bank/auth/mapper/AuthCredentialMapper.java`
    - Implement methods: `toEntity(CreateAuthCredentialRequest)`, `toResponse(AuthCredential)`, `toResponseList(List<AuthCredential>)`
    - Ensure password is never mapped to response
    - _Requirements: 5.2_

- [x] 4. Implement service layer with password encoding
  - [x] 4.1 Create ApplicationConfig with BCryptPasswordEncoder bean
    - Create `src/main/java/com/bank/auth/config/ApplicationConfig.java`
    - Define `@Bean PasswordEncoder passwordEncoder()` returning `new BCryptPasswordEncoder(10)`
    - _Requirements: 5.1_

  - [x] 4.2 Create AuthCredentialService interface and implementation
    - Create `src/main/java/com/bank/auth/service/AuthCredentialService.java` interface with methods: create, findById, findAll, update, delete
    - Create `src/main/java/com/bank/auth/service/impl/AuthCredentialServiceImpl.java`
    - Implement create: check duplicate loginCode → encode password → save → return response
    - Implement findById: find or throw AuthCredentialNotFoundException
    - Implement findAll: support optional loginCode filter with case-insensitive substring matching
    - Implement update: find or throw → check duplicate loginCode (excluding self) → encode password if provided, preserve if null → save → return response
    - Implement delete: find or throw → delete
    - _Requirements: 2.2, 2.3, 2.4, 2.5, 2.6, 3.1, 3.2, 3.3, 3.4, 4.3_

  - [ ]* 4.3 Write property test for password encoding round-trip
    - **Property 1: Password encoding round-trip**
    - Generate random valid passwords (8-72 chars, uppercase+lowercase+digit)
    - Verify BCrypt.matches(original, encoded) returns true for all generated passwords
    - **Validates: Requirements 2.3, 2.4**

  - [ ]* 4.4 Write property test for password preservation on update
    - **Property 2: Password preservation on update without password**
    - Generate credentials, perform update without password field
    - Verify stored password hash remains identical before and after update
    - **Validates: Requirements 2.5**

  - [ ]* 4.5 Write property test for login code uniqueness enforcement
    - **Property 3: Login code uniqueness enforcement**
    - Generate existing credentials, attempt create/update with duplicate loginCode
    - Verify HTTP 409 response and database state unchanged
    - **Validates: Requirements 2.2, 2.6**

- [x] 5. Checkpoint - Ensure service layer compiles and tests pass
  - Ensure all tests pass, ask the user if questions arise.

- [x] 6. Implement exception handling
  - [x] 6.1 Create custom exception classes
    - Create `src/main/java/com/bank/auth/exception/AuthCredentialNotFoundException.java` extending RuntimeException
    - Create `src/main/java/com/bank/auth/exception/DuplicateLoginCodeException.java` extending RuntimeException
    - _Requirements: 3.5, 2.6_

  - [x] 6.2 Create GlobalExceptionHandler
    - Create `src/main/java/com/bank/auth/exception/GlobalExceptionHandler.java` with @RestControllerAdvice
    - Handle MethodArgumentNotValidException → 400 with all field errors
    - Handle MethodArgumentTypeMismatchException → 400 for invalid UUID format
    - Handle HttpMessageNotReadableException → 400 for malformed JSON
    - Handle AuthCredentialNotFoundException → 404
    - Handle DuplicateLoginCodeException → 409
    - Handle DataIntegrityViolationException → 409 for unique, 400 for others
    - Handle generic Exception → 500 with generic message, log full stack trace
    - All responses use standardized ErrorResponse format with Content-Type application/json
    - Never expose class names, stack traces, SQL queries in response body
    - _Requirements: 10.1, 10.2, 10.3, 10.4, 10.5, 3.5, 3.6, 3.7_

  - [ ]* 6.3 Write property test for error response format consistency
    - **Property 9: Error response format consistency**
    - Generate various error scenarios, verify all responses contain timestamp (ISO-8601), status, error, message, path fields with correct types
    - **Validates: Requirements 10.1, 10.5**

  - [ ]* 6.4 Write property test for internal error information hiding
    - **Property 10: Internal error information hiding**
    - Generate various RuntimeExceptions, verify 500 response body does not contain class names, stack traces, SQL, or config details
    - **Validates: Requirements 10.3**

  - [ ]* 6.5 Write property test for constraint violation mapping
    - **Property 11: Constraint violation mapping**
    - Generate unique constraint violations → verify 409; generate other constraint violations → verify 400
    - **Validates: Requirements 10.4**

- [x] 7. Implement REST controller
  - [x] 7.1 Create AuthCredentialController
    - Create `src/main/java/com/bank/auth/controller/AuthCredentialController.java` with @RestController @RequestMapping("/api/v1/auth-credentials")
    - Implement POST `/` → validate @RequestBody → call service.create → return 201
    - Implement GET `/` → accept optional @RequestParam loginCode → call service.findAll → return 200
    - Implement GET `/{id}` → validate UUID format → call service.findById → return 200
    - Implement PUT `/{id}` → validate UUID + @RequestBody → call service.update → return 200
    - Implement DELETE `/{id}` → validate UUID → call service.delete → return 204
    - _Requirements: 3.1, 3.2, 3.3, 3.4, 4.1, 4.3, 4.4_

  - [ ]* 7.2 Write property test for password never exposed in responses
    - **Property 4: Password never exposed in API responses**
    - Generate credentials via create/update/list/get endpoints
    - Verify no response JSON body contains a "password" field
    - **Validates: Requirements 3.1, 3.2, 3.3, 4.1, 4.2, 5.2**

  - [ ]* 7.3 Write property test for password validation completeness
    - **Property 5: Password validation completeness**
    - Generate invalid passwords violating various combinations of rules
    - Verify HTTP 400 response lists exactly the set of unmet requirements
    - **Validates: Requirements 5.3, 5.5**

  - [ ]* 7.4 Write property test for login code filter correctness
    - **Property 6: Login code filter correctness**
    - Generate sets of credentials and filter strings
    - Verify list endpoint returns exactly those credentials whose loginCode contains filter as case-insensitive substring
    - **Validates: Requirements 4.3**

  - [ ]* 7.5 Write property test for CRUD lifecycle consistency
    - **Property 7: CRUD lifecycle consistency**
    - Generate valid credentials, perform full lifecycle: POST→201, GET→200, PUT→200, DELETE→204, GET→404
    - **Validates: Requirements 3.1, 3.2, 3.3, 3.4, 3.5**

  - [ ]* 7.6 Write property test for validation error completeness
    - **Property 8: Validation error completeness**
    - Generate request bodies with multiple invalid fields
    - Verify HTTP 400 response contains field error entries for every invalid field
    - **Validates: Requirements 3.6, 10.2**

- [x] 8. Checkpoint - Ensure all API tests pass
  - Ensure all tests pass, ask the user if questions arise.

- [x] 9. Implement security configuration
  - [x] 9.1 Create SecurityConfig for Keycloak OAuth2 Resource Server
    - Create `src/main/java/com/bank/auth/config/SecurityConfig.java` with @Configuration @EnableWebSecurity
    - Configure OAuth2 Resource Server with JWT validation (issuer-uri from properties)
    - Permit unauthenticated access to `/actuator/health`, `/actuator/readiness`
    - Require valid Bearer token for all other endpoints
    - Configure custom authentication entry point for 401 responses
    - Handle Keycloak unreachable scenario → 503 response
    - _Requirements: 6.1, 6.2, 6.3, 6.4, 6.5, 6.6_

  - [ ]* 9.2 Write unit tests for SecurityConfig
    - Test actuator endpoints are accessible without token
    - Test API endpoints return 401 without token
    - Test API endpoints return 401 with expired token
    - Use spring-security-test MockJwt for authenticated requests
    - _Requirements: 6.2, 6.3, 6.5_

- [x] 10. Implement Docker and deployment configuration
  - [x] 10.1 Create Dockerfile with multi-stage build
    - Use `eclipse-temurin:25-jdk` as builder stage: copy source, run Gradle build
    - Use `eclipse-temurin:25-jdk` as runtime stage: copy JAR, expose port 8080, set ENTRYPOINT
    - _Requirements: 1.3_

  - [x] 10.2 Create docker-compose.yml
    - Define PostgreSQL 16 service with port 5432, persistent volume, environment variables for DB name/user/password
    - Define authservice application service depending on postgres, with Spring datasource environment variables
    - Mount db-init.sql into PostgreSQL docker-entrypoint-initdb.d
    - _Requirements: 1.4, 9.2_

  - [x] 10.3 Create Kong API Gateway configuration
    - Create `kong.yml` with declarative configuration
    - Define service with upstream URL pointing to authservice container
    - Define route for `/api/v1/auth-credentials` with `strip_path: false`
    - Configure rate-limiting plugin: 100 requests/minute per client IP
    - Configure CORS plugin: allow GET, POST, PUT, DELETE, OPTIONS with credentials
    - _Requirements: 7.1, 7.2, 7.3, 7.4, 7.5_

  - [x] 10.4 Create Kubernetes manifests
    - Create `k8s/deployment.yml`: container image, 1 replica, resource requests (250m CPU, 256Mi mem), limits (500m CPU, 512Mi mem), liveness/readiness probes on actuator health (initialDelay 30s, period 10s, failureThreshold 3)
    - Create `k8s/service.yml`: ClusterIP type, port 8080 → targetPort 8080
    - Create `k8s/configmap.yml`: SPRING_DATASOURCE_URL, KEYCLOAK_REALM, KEYCLOAK_AUTH_SERVER_URL, KEYCLOAK_CLIENT_ID
    - Create `k8s/secret.yml`: base64 placeholders for SPRING_DATASOURCE_PASSWORD, KEYCLOAK_CLIENT_SECRET
    - Create `k8s/postgres.yml`: PostgreSQL Deployment + Service (port 5432) + PersistentVolumeClaim
    - All resources in `microbank` namespace
    - _Requirements: 1.5, 8.1, 8.2, 8.3, 8.4, 8.5, 8.6_

- [x] 11. Final checkpoint - Ensure full build succeeds
  - Ensure all tests pass, ask the user if questions arise.

## Notes

- Tasks marked with `*` are optional and can be skipped for faster MVP
- Each task references specific requirements for traceability
- Checkpoints ensure incremental validation
- Property tests validate universal correctness properties from the design document using jqwik library
- Unit tests validate specific examples and edge cases
- The project structure mirrors accountservicebank for consistency across the workspace
- All Kubernetes manifests target the `microbank` namespace

## Task Dependency Graph

```json
{
  "waves": [
    { "id": 0, "tasks": ["1.1"] },
    { "id": 1, "tasks": ["1.2", "2.3"] },
    { "id": 2, "tasks": ["2.1", "2.2"] },
    { "id": 3, "tasks": ["3.1", "3.2", "3.3"] },
    { "id": 4, "tasks": ["4.1", "4.2", "6.1"] },
    { "id": 5, "tasks": ["4.3", "4.4", "4.5", "6.2"] },
    { "id": 6, "tasks": ["6.3", "6.4", "6.5", "7.1"] },
    { "id": 7, "tasks": ["7.2", "7.3", "7.4", "7.5", "7.6"] },
    { "id": 8, "tasks": ["9.1"] },
    { "id": 9, "tasks": ["9.2", "10.1", "10.2", "10.3", "10.4"] }
  ]
}
```
