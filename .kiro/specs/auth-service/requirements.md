# Requirements Document

## Introduction

Dự án Auth Service là một microservice xác thực (authentication) mới được thêm vào thư mục `backend/` của workspace savings-microservice. Service này quản lý thông tin đăng nhập người dùng (mã đăng nhập và mật khẩu), cung cấp API CRUD và danh sách tất cả tài khoản xác thực. Service tích hợp với Keycloak làm Identity Provider và được expose qua Kong API Gateway, triển khai trên Kubernetes.

Tech stack: Java 25, Spring Boot, Gradle, PostgreSQL, Hibernate, Docker, Kubernetes, Kong, Keycloak.

## Glossary

- **Auth_Service**: Microservice xác thực chịu trách nhiệm quản lý thông tin đăng nhập người dùng và xác thực qua Keycloak
- **Auth_Credential**: Entity đại diện cho thông tin đăng nhập của người dùng, bao gồm mã đăng nhập (login code) và mật khẩu đã mã hóa
- **Login_Code**: Mã đăng nhập duy nhất định danh người dùng trong hệ thống (username)
- **Keycloak_Adapter**: Component tích hợp với Keycloak Identity Provider để xác thực và quản lý token
- **Kong_Gateway**: API Gateway quản lý routing, rate limiting và bảo mật cho Auth_Service
- **Auth_Controller**: REST Controller xử lý các HTTP request liên quan đến quản lý credential
- **Auth_Repository**: Data access layer sử dụng Hibernate/JPA để tương tác với PostgreSQL
- **Password_Encoder**: Component mã hóa mật khẩu trước khi lưu trữ vào database

## Requirements

### Requirement 1: Project Initialization

**User Story:** As a developer, I want to initialize the auth-service project with the correct structure and dependencies, so that the service can be built and deployed consistently with other microservices in the workspace.

#### Acceptance Criteria

1. THE Auth_Service SHALL use the same project structure as accountservicebank, including: Gradle wrapper (with gradle-wrapper.properties), build.gradle with Spring Boot 4.x plugin and Java 25 toolchain, settings.gradle, src/main/java and src/main/resources directories, .gitignore, and .dockerignore
2. THE Auth_Service SHALL include dependencies for spring-boot-starter-webmvc, spring-boot-starter-data-jpa, PostgreSQL driver, Lombok (compileOnly and annotationProcessor), spring-boot-starter-validation, spring-boot-starter-actuator, and Spring Security OAuth2 Resource Server
3. THE Auth_Service SHALL include a Dockerfile following the multi-stage build pattern with eclipse-temurin:25-jdk as both the builder and runtime base image, producing a runnable JAR exposed on port 8080
4. THE Auth_Service SHALL include a docker-compose.yml defining a PostgreSQL 16 service with mapped port 5432 and a persistent volume, and an application service that depends on the database service with Spring datasource environment variables configured
5. THE Auth_Service SHALL include Kubernetes manifests in the microbank namespace consisting of: a Deployment and ClusterIP Service for the application (port 8080), and a Deployment and Service for the PostgreSQL database (port 5432) with a PersistentVolumeClaim for data storage
6. WHEN a developer runs the Gradle build command, THE Auth_Service SHALL compile successfully and produce a bootJar artifact without errors

### Requirement 2: Auth Credential Entity Management

**User Story:** As a system administrator, I want to manage authentication credentials (login code and password), so that user access can be controlled and maintained.

#### Acceptance Criteria

1. THE Auth_Service SHALL store Auth_Credential entities with fields: id (UUID, auto-generated), login_code (unique, not null, maximum 50 characters), password (encoded, not null), created_at (auto-generated on creation), and updated_at (auto-updated on modification)
2. WHEN a new Auth_Credential is created, THE Auth_Service SHALL validate that the login_code is unique across all existing credentials
3. WHEN a new Auth_Credential is created, THE Auth_Service SHALL encode the password using Password_Encoder before persisting to the database
4. WHEN an Auth_Credential update request includes a password field, THE Auth_Service SHALL re-encode the new password using Password_Encoder before persisting to the database
5. WHEN an Auth_Credential update request does not include a password field, THE Auth_Service SHALL preserve the existing encoded password unchanged
6. IF a duplicate login_code is provided during creation or update, THEN THE Auth_Service SHALL return an HTTP 409 Conflict response with an error message indicating which login_code already exists
7. IF a login_code exceeds 50 characters or is empty, THEN THE Auth_Service SHALL return an HTTP 400 Bad Request response indicating the login_code length constraint

### Requirement 3: CRUD API Endpoints

**User Story:** As a system administrator, I want CRUD API endpoints for authentication credentials, so that I can create, read, update, and delete user credentials.

#### Acceptance Criteria

1. WHEN a POST request is sent to `/api/v1/auth-credentials` with a valid JSON body containing `login_code` and `password` fields, THE Auth_Controller SHALL create a new Auth_Credential, exclude the password from the response body, and return the created resource with HTTP 201 status
2. WHEN a GET request is sent to `/api/v1/auth-credentials/{id}` where id is a valid UUID, THE Auth_Controller SHALL return the Auth_Credential matching the provided id with HTTP 200 status, excluding the password field from the response
3. WHEN a PUT request is sent to `/api/v1/auth-credentials/{id}` with a valid JSON body, THE Auth_Controller SHALL perform a full replacement of the Auth_Credential matching the provided id and return the updated resource with HTTP 200 status, excluding the password field from the response
4. WHEN a DELETE request is sent to `/api/v1/auth-credentials/{id}`, THE Auth_Controller SHALL delete the Auth_Credential matching the provided id and return HTTP 204 status with no response body
5. IF the requested Auth_Credential id does not exist for a GET, PUT, or DELETE request, THEN THE Auth_Controller SHALL return an HTTP 404 Not Found response with an error message indicating which resource id was not found
6. IF a POST or PUT request body fails validation, THEN THE Auth_Controller SHALL return an HTTP 400 Bad Request response containing each invalid field name and the reason it failed validation
7. IF the `id` path parameter is not a valid UUID format, THEN THE Auth_Controller SHALL return an HTTP 400 Bad Request response with an error message indicating the id format is invalid

### Requirement 4: List All Credentials API

**User Story:** As a system administrator, I want to list all authentication credentials, so that I can view and manage all registered users.

#### Acceptance Criteria

1. WHEN a GET request is sent to `/api/v1/auth-credentials`, THE Auth_Controller SHALL return an HTTP 200 response containing a JSON array of all Auth_Credential resources, each including the fields: id, login_code, created_at, and updated_at
2. THE Auth_Controller SHALL exclude the password field from all response payloads
3. WHEN the optional query parameter `login_code` is provided, THE Auth_Controller SHALL filter results to credentials whose login_code contains the provided value using case-insensitive substring matching
4. IF no Auth_Credential resources exist or no credentials match the provided filter, THEN THE Auth_Controller SHALL return an HTTP 200 response containing an empty JSON array

### Requirement 5: Password Security

**User Story:** As a security engineer, I want passwords to be securely stored and never exposed in API responses, so that user credentials remain protected.

#### Acceptance Criteria

1. THE Password_Encoder SHALL use BCrypt algorithm with a strength factor of 10 for encoding passwords
2. THE Auth_Service SHALL exclude the password field from all API response DTOs, ensuring no endpoint returns the raw or encoded password value
3. WHEN a create or update request is received, THE Auth_Service SHALL validate that the password is between 8 and 72 characters in length and contains at least one uppercase letter, at least one lowercase letter, and at least one digit
4. IF the password is null or empty, THEN THE Auth_Service SHALL return an HTTP 400 Bad Request response with an error message indicating that the password field is required
5. IF the password does not meet length or complexity requirements, THEN THE Auth_Service SHALL return an HTTP 400 Bad Request response specifying each unmet requirement (minimum length, maximum length, missing uppercase, missing lowercase, or missing digit)
6. IF the password exceeds 72 characters, THEN THE Auth_Service SHALL reject the request with an HTTP 400 Bad Request response indicating the maximum allowed password length has been exceeded

### Requirement 6: Keycloak Integration

**User Story:** As a developer, I want the auth-service to integrate with Keycloak for token-based authentication, so that the service can validate access tokens and manage user sessions.

#### Acceptance Criteria

1. THE Keycloak_Adapter SHALL validate JWT access tokens by verifying the token signature, issuer claim matching the configured Keycloak realm URL, and audience claim matching the configured client-id
2. WHEN an API request is received without a Bearer token in the Authorization header or with a malformed token that cannot be parsed, THE Auth_Service SHALL return an HTTP 401 Unauthorized response
3. WHEN an API request is received with an expired token, THE Auth_Service SHALL return an HTTP 401 Unauthorized response with a message indicating token expiration
4. THE Auth_Service SHALL configure Keycloak realm, client-id, and auth-server-url via environment variables (KEYCLOAK_REALM, KEYCLOAK_CLIENT_ID, KEYCLOAK_AUTH_SERVER_URL)
5. THE Auth_Service SHALL permit unauthenticated access to Spring Boot Actuator health and readiness endpoints and require a valid Bearer token for all other API endpoints
6. IF the Keycloak server is unreachable during token validation, THEN THE Auth_Service SHALL return an HTTP 503 Service Unavailable response with a message indicating the authentication provider is unavailable

### Requirement 7: Kong API Gateway Configuration

**User Story:** As a DevOps engineer, I want the auth-service to be routed through Kong API Gateway, so that API traffic is managed, secured, and monitored centrally.

#### Acceptance Criteria

1. THE Auth_Service SHALL provide Kong declarative configuration (kong.yml) defining the service with upstream URL pointing to the Auth_Service container and a route for the `/api/v1/auth-credentials` path with `strip_path` set to false
2. WHEN a request with path prefix `/api/v1/auth-credentials` is received, THE Kong_Gateway SHALL route the request to the Auth_Service upstream preserving the original request path
3. THE Kong_Gateway SHALL apply a rate-limiting plugin to the Auth_Service routes limiting requests to 100 requests per minute per client IP
4. THE Kong_Gateway SHALL apply a CORS plugin to the Auth_Service routes allowing GET, POST, PUT, DELETE, and OPTIONS methods with credentials enabled
5. IF the rate limit is exceeded for a client, THEN THE Kong_Gateway SHALL reject the request with an HTTP 429 Too Many Requests response

### Requirement 8: Kubernetes Deployment

**User Story:** As a DevOps engineer, I want Kubernetes manifests for the auth-service, so that the service can be deployed and scaled in a K8S cluster.

#### Acceptance Criteria

1. THE Auth_Service SHALL provide a Kubernetes Deployment manifest that specifies the container image, a configurable replica count defaulting to 1, resource requests (CPU: 250m, memory: 256Mi), and resource limits (CPU: 500m, memory: 512Mi)
2. THE Auth_Service SHALL provide a Kubernetes Service manifest of type ClusterIP exposing port 8080 and targeting the container port 8080
3. THE Auth_Service SHALL provide a Kubernetes ConfigMap containing externalized configuration keys: SPRING_DATASOURCE_URL, KEYCLOAK_REALM, KEYCLOAK_AUTH_SERVER_URL, and KEYCLOAK_CLIENT_ID
4. THE Auth_Service SHALL provide a Kubernetes Secret manifest template with base64-encoded placeholder values for keys: SPRING_DATASOURCE_PASSWORD and KEYCLOAK_CLIENT_SECRET
5. THE Auth_Service SHALL include liveness and readiness probe configurations targeting the Spring Boot Actuator health endpoint path on port 8080, with initialDelaySeconds of 30, periodSeconds of 10, and failureThreshold of 3
6. IF the liveness probe fails for the configured failureThreshold consecutive checks, THEN the Kubernetes cluster SHALL restart the container

### Requirement 9: Database Initialization

**User Story:** As a developer, I want the database schema to be initialized automatically, so that the service can start without manual database setup.

#### Acceptance Criteria

1. THE Auth_Service SHALL use Hibernate auto-DDL with `spring.jpa.hibernate.ddl-auto=update` as the default schema management strategy, automatically creating or updating tables to match entity definitions on each startup
2. THE Auth_Service SHALL provide a db-init.sql script that is mounted into the PostgreSQL container's docker-entrypoint-initdb.d directory and uses `CREATE TABLE IF NOT EXISTS` and `ON CONFLICT DO NOTHING` statements to ensure idempotent execution on repeated container restarts
3. THE Auth_Service SHALL configure PostgreSQL connection parameters via environment variables (SPRING_DATASOURCE_URL, SPRING_DATASOURCE_USERNAME, SPRING_DATASOURCE_PASSWORD) with default fallback values of `jdbc:postgresql://localhost:5432/authservicedb`, `postgres`, and `postgres` respectively when the environment variables are not set
4. IF the Auth_Service cannot establish a connection to the PostgreSQL database within 30 seconds of startup, THEN THE Auth_Service SHALL fail to start and log an error message indicating the database connection failure

### Requirement 10: Error Handling and Validation

**User Story:** As a developer, I want consistent error handling across all endpoints, so that API consumers receive clear and actionable error messages.

#### Acceptance Criteria

1. THE Auth_Service SHALL implement a GlobalExceptionHandler that returns standardized JSON error responses with fields: timestamp (ISO-8601 format), status (HTTP status code as integer), error (HTTP reason phrase), message (human-readable description), and path (request URI that caused the error)
2. WHEN a validation error occurs, THE Auth_Service SHALL return an HTTP 400 response containing all field-level validation errors in a single response, where each field error includes the field name and the validation failure description
3. WHEN an unexpected exception occurs, THE Auth_Service SHALL log the full stack trace and return an HTTP 500 response with a generic message indicating an internal error, without exposing stack traces, class names, SQL queries, or server configuration details in the response body
4. IF a database constraint violation occurs, THEN THE Auth_Service SHALL map the violation to an appropriate HTTP status code (409 for unique constraint, 400 for other constraints) and include a message indicating which constraint was violated
5. THE Auth_Service SHALL return error responses with Content-Type `application/json` for all error scenarios handled by the GlobalExceptionHandler
