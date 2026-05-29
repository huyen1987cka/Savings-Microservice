# Design Document: Auth Service

## Overview

Auth Service là một microservice xác thực mới nằm trong thư mục `backend/authservice` của workspace savings-microservice. Service quản lý thông tin đăng nhập người dùng (login_code + password) thông qua REST API CRUD, tích hợp Keycloak để xác thực token-based, và được expose qua Kong API Gateway.

Service tuân theo cùng kiến trúc layered architecture như accountservicebank hiện tại: Controller → Service → Repository → Entity, sử dụng DTO pattern để tách biệt API contract và internal model.

### Key Design Decisions

| Decision | Choice | Rationale |
|----------|--------|-----------|
| Package structure | `com.bank.auth` | Consistent với `com.bank.account` pattern |
| ID strategy | UUID auto-generated | Phù hợp cho distributed system, tránh collision |
| Password encoding | BCrypt (strength 10) | Industry standard, configurable cost factor |
| Auth mechanism | Spring Security OAuth2 Resource Server + Keycloak | Token-based, stateless, centralized identity |
| API versioning | Path-based `/api/v1/` | Consistent với accountservicebank |
| Database | PostgreSQL 16 riêng biệt | Microservice isolation, independent scaling |

## Architecture

```mermaid
graph TB
    subgraph "External"
        Client[API Client]
        Keycloak[Keycloak IdP]
    end

    subgraph "Kong API Gateway"
        Kong[Kong Gateway<br/>Rate Limiting + CORS + Routing]
    end

    subgraph "Kubernetes - microbank namespace"
        subgraph "Auth Service Pod"
            Controller[AuthCredentialController]
            Security[Spring Security<br/>OAuth2 Resource Server]
            Service[AuthCredentialService]
            Encoder[BCryptPasswordEncoder]
            Repository[AuthCredentialRepository]
        end
        subgraph "Database Pod"
            PostgreSQL[(PostgreSQL 16<br/>authservicedb)]
        end
    end

    Client -->|HTTP + Bearer Token| Kong
    Kong -->|Route /api/v1/auth-credentials| Security
    Security -->|Validate JWT| Keycloak
    Security -->|Authenticated| Controller
    Controller --> Service
    Service --> Encoder
    Service --> Repository
    Repository -->|JPA/Hibernate| PostgreSQL
```

### Request Flow

```mermaid
sequenceDiagram
    participant C as Client
    participant K as Kong Gateway
    participant S as Spring Security
    participant KC as Keycloak
    participant Ctrl as AuthController
    participant Svc as AuthService
    participant DB as PostgreSQL

    C->>K: POST /api/v1/auth-credentials (Bearer token)
    K->>K: Rate limit check + CORS
    K->>S: Forward request
    S->>KC: Validate JWT (signature, issuer, audience)
    KC-->>S: Token valid
    S->>Ctrl: Authenticated request
    Ctrl->>Ctrl: Validate request body
    Ctrl->>Svc: createCredential(request)
    Svc->>Svc: Encode password (BCrypt)
    Svc->>DB: Save entity
    DB-->>Svc: Persisted entity
    Svc-->>Ctrl: Response DTO (no password)
    Ctrl-->>C: HTTP 201 + JSON body
```

## Components and Interfaces

### Package Structure

```
backend/authservice/
├── build.gradle
├── settings.gradle
├── Dockerfile
├── docker-compose.yml
├── db-init.sql
├── kong.yml
├── k8s/
│   ├── deployment.yml
│   ├── service.yml
│   ├── configmap.yml
│   ├── secret.yml
│   └── postgres.yml
└── src/main/java/com/bank/auth/
    ├── AuthServiceApplication.java
    ├── config/
    │   ├── SecurityConfig.java
    │   └── ApplicationConfig.java
    ├── controller/
    │   └── AuthCredentialController.java
    ├── dto/
    │   ├── request/
    │   │   ├── CreateAuthCredentialRequest.java
    │   │   └── UpdateAuthCredentialRequest.java
    │   └── response/
    │       ├── AuthCredentialResponse.java
    │       └── ErrorResponse.java
    ├── entity/
    │   └── AuthCredential.java
    ├── exception/
    │   ├── AuthCredentialNotFoundException.java
    │   ├── DuplicateLoginCodeException.java
    │   └── GlobalExceptionHandler.java
    ├── mapper/
    │   └── AuthCredentialMapper.java
    ├── repository/
    │   └── AuthCredentialRepository.java
    └── service/
        ├── AuthCredentialService.java
        └── impl/
            └── AuthCredentialServiceImpl.java
```

### Component Interfaces

#### AuthCredentialController

```java
@RestController
@RequestMapping("/api/v1/auth-credentials")
public class AuthCredentialController {
    POST   /                → AuthCredentialResponse  (201)
    GET    /                → List<AuthCredentialResponse> (200)
    GET    /{id}            → AuthCredentialResponse  (200)
    PUT    /{id}            → AuthCredentialResponse  (200)
    DELETE /{id}            → void                    (204)
}
```

#### AuthCredentialService

```java
public interface AuthCredentialService {
    AuthCredentialResponse create(CreateAuthCredentialRequest request);
    AuthCredentialResponse findById(UUID id);
    List<AuthCredentialResponse> findAll(String loginCodeFilter);
    AuthCredentialResponse update(UUID id, UpdateAuthCredentialRequest request);
    void delete(UUID id);
}
```

#### AuthCredentialRepository

```java
public interface AuthCredentialRepository extends JpaRepository<AuthCredential, UUID> {
    boolean existsByLoginCode(String loginCode);
    boolean existsByLoginCodeAndIdNot(String loginCode, UUID id);
    List<AuthCredential> findByLoginCodeContainingIgnoreCase(String loginCode);
}
```

#### SecurityConfig

```java
@Configuration
@EnableWebSecurity
public class SecurityConfig {
    // Configures OAuth2 Resource Server with Keycloak JWT validation
    // Permits: /actuator/health, /actuator/readiness
    // Requires authentication: all other endpoints
}
```

### DTO Definitions

#### CreateAuthCredentialRequest

```java
public record CreateAuthCredentialRequest(
    @NotBlank @Size(max = 50) String loginCode,
    @NotBlank @Size(min = 8, max = 72) @ValidPassword String password
) {}
```

#### UpdateAuthCredentialRequest

```java
public record UpdateAuthCredentialRequest(
    @NotBlank @Size(max = 50) String loginCode,
    @Size(min = 8, max = 72) @ValidPassword String password  // nullable = preserve existing
) {}
```

#### AuthCredentialResponse

```java
public record AuthCredentialResponse(
    UUID id,
    String loginCode,
    LocalDateTime createdAt,
    LocalDateTime updatedAt
) {}
// Note: password is NEVER included in response
```

#### ErrorResponse

```java
public record ErrorResponse(
    String timestamp,       // ISO-8601
    int status,             // HTTP status code
    String error,           // HTTP reason phrase
    String message,         // Human-readable description
    String path,            // Request URI
    List<FieldError> fieldErrors  // Optional, for validation errors
) {}

public record FieldError(
    String field,
    String message
) {}
```

## Data Models

### Entity: AuthCredential

```mermaid
erDiagram
    AUTH_CREDENTIALS {
        UUID id PK "auto-generated"
        VARCHAR(50) login_code UK "unique, not null"
        VARCHAR(255) password "BCrypt encoded, not null"
        TIMESTAMP created_at "auto-generated"
        TIMESTAMP updated_at "auto-updated"
    }
```

#### JPA Entity

```java
@Entity
@Table(name = "auth_credentials")
@Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
public class AuthCredential {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;

    @Column(name = "login_code", unique = true, nullable = false, length = 50)
    private String loginCode;

    @Column(name = "password", nullable = false)
    private String password;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    public void prePersist() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    public void preUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
```

### Database Schema (db-init.sql)

```sql
CREATE TABLE IF NOT EXISTS auth_credentials (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    login_code VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMP DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS idx_auth_credentials_login_code
    ON auth_credentials(login_code);
```

### Configuration Properties

```properties
# Application
spring.application.name=authservice

# Datasource
spring.datasource.url=${SPRING_DATASOURCE_URL:jdbc:postgresql://localhost:5432/authservicedb}
spring.datasource.username=${SPRING_DATASOURCE_USERNAME:postgres}
spring.datasource.password=${SPRING_DATASOURCE_PASSWORD:postgres}
spring.datasource.driver-class-name=org.postgresql.Driver

# JPA/Hibernate
spring.jpa.hibernate.ddl-auto=update
spring.jpa.properties.hibernate.format_sql=true
spring.jpa.show-sql=true
spring.jpa.database-platform=org.hibernate.dialect.PostgreSQLDialect

# Keycloak OAuth2 Resource Server
spring.security.oauth2.resourceserver.jwt.issuer-uri=${KEYCLOAK_AUTH_SERVER_URL:http://localhost:8180}/realms/${KEYCLOAK_REALM:auth-service}
spring.security.oauth2.resourceserver.jwt.audiences=${KEYCLOAK_CLIENT_ID:auth-service-client}

# Actuator
management.endpoints.web.exposure.include=health,readiness,prometheus
management.endpoint.health.show-details=when-authorized
```

## Correctness Properties

*A property is a characteristic or behavior that should hold true across all valid executions of a system — essentially, a formal statement about what the system should do. Properties serve as the bridge between human-readable specifications and machine-verifiable correctness guarantees.*

### Property 1: Password encoding round-trip

*For any* valid password string (8-72 characters, containing at least one uppercase, one lowercase, and one digit), when a credential is created or updated with that password, the stored encoded value SHALL be a valid BCrypt hash that matches the original plaintext password via `BCrypt.matches()`.

**Validates: Requirements 2.3, 2.4**

### Property 2: Password preservation on update without password

*For any* existing credential and any update request that does not include a password field, the encoded password stored in the database SHALL remain identical before and after the update operation.

**Validates: Requirements 2.5**

### Property 3: Login code uniqueness enforcement

*For any* login_code that already exists in the database, attempting to create a new credential or update an existing credential to use that login_code SHALL result in an HTTP 409 Conflict response, and the database state SHALL remain unchanged.

**Validates: Requirements 2.2, 2.6**

### Property 4: Password never exposed in API responses

*For any* API endpoint response (create, read, update, list), the JSON response body SHALL NOT contain a `password` field, regardless of the credential's stored password value.

**Validates: Requirements 3.1, 3.2, 3.3, 4.1, 4.2, 5.2**

### Property 5: Password validation completeness

*For any* password string that violates one or more of the validation rules (length 8-72, at least one uppercase, at least one lowercase, at least one digit), the HTTP 400 error response SHALL list exactly the set of unmet requirements — no more, no less.

**Validates: Requirements 5.3, 5.5**

### Property 6: Login code filter correctness

*For any* set of credentials in the database and any filter string, the list endpoint SHALL return exactly those credentials whose login_code contains the filter string as a case-insensitive substring, and no others.

**Validates: Requirements 4.3**

### Property 7: CRUD lifecycle consistency

*For any* valid credential, after creation (POST → 201), the credential SHALL be retrievable by its id (GET → 200), updatable (PUT → 200 reflecting changes), and deletable (DELETE → 204 followed by GET → 404).

**Validates: Requirements 3.1, 3.2, 3.3, 3.4, 3.5**

### Property 8: Validation error completeness

*For any* request body with multiple invalid fields, the HTTP 400 response SHALL contain a field error entry for every invalid field in the request, not just the first one encountered.

**Validates: Requirements 3.6, 10.2**

### Property 9: Error response format consistency

*For any* error response produced by the GlobalExceptionHandler, the response SHALL have Content-Type `application/json` and contain all required fields: timestamp (ISO-8601), status (integer), error (string), message (string), and path (string).

**Validates: Requirements 10.1, 10.5**

### Property 10: Internal error information hiding

*For any* unexpected exception (RuntimeException, NullPointerException, SQL exceptions, etc.), the HTTP 500 response body SHALL NOT contain Java class names, stack traces, SQL queries, or server configuration details.

**Validates: Requirements 10.3**

### Property 11: Constraint violation mapping

*For any* database constraint violation, the service SHALL map unique constraint violations to HTTP 409 and all other constraint violations to HTTP 400, with a message indicating which constraint was violated.

**Validates: Requirements 10.4**

## Error Handling

### Error Response Structure

All errors follow a standardized JSON format:

```json
{
  "timestamp": "2025-01-15T10:30:00.000Z",
  "status": 400,
  "error": "Bad Request",
  "message": "Validation failed",
  "path": "/api/v1/auth-credentials",
  "fieldErrors": [
    { "field": "loginCode", "message": "must not be blank" },
    { "field": "password", "message": "must be at least 8 characters" }
  ]
}
```

### Exception Mapping

| Exception | HTTP Status | Scenario |
|-----------|-------------|----------|
| `MethodArgumentNotValidException` | 400 | Bean validation failures |
| `ConstraintViolationException` (non-unique) | 400 | DB constraint other than unique |
| `HttpMessageNotReadableException` | 400 | Malformed JSON body |
| `MethodArgumentTypeMismatchException` | 400 | Invalid UUID path parameter |
| `AuthCredentialNotFoundException` | 404 | Credential id not found |
| `DuplicateLoginCodeException` | 409 | Unique constraint on login_code |
| `DataIntegrityViolationException` (unique) | 409 | DB unique constraint violation |
| `AuthenticationException` | 401 | Missing/invalid/expired JWT |
| `OAuth2ResourceServerException` (unreachable) | 503 | Keycloak unavailable |
| `Exception` (catch-all) | 500 | Unexpected errors |

### GlobalExceptionHandler Design

```java
@RestControllerAdvice
public class GlobalExceptionHandler {
    // Each handler:
    // 1. Logs the exception (full stack trace for 500s)
    // 2. Builds standardized ErrorResponse
    // 3. Returns ResponseEntity with correct status and application/json content-type
    // 4. NEVER exposes internal details (class names, SQL, stack traces) in response body
}
```

### Security Error Handling

- Missing/malformed Bearer token → 401 (handled by Spring Security filter chain)
- Expired token → 401 with expiration message
- Keycloak unreachable → 503 Service Unavailable
- Actuator endpoints (`/actuator/health`, `/actuator/readiness`) → exempt from auth

## Testing Strategy

### Testing Approach

The auth-service uses a dual testing approach:

1. **Property-based tests** — verify universal properties across randomized inputs (minimum 100 iterations per property)
2. **Unit tests** — verify specific examples, edge cases, and integration points
3. **Integration tests** — verify external service interactions (Keycloak, PostgreSQL, Kong)

### Property-Based Testing

**Library:** [jqwik](https://jqwik.net/) — mature PBT library for JUnit 5 on JVM

**Configuration:**
- Minimum 100 iterations per property test (`@Property(tries = 100)`)
- Each test tagged with design property reference
- Tag format: `Feature: auth-service, Property {number}: {property_text}`

**Properties to implement:**

| Property | Test Class | Focus |
|----------|-----------|-------|
| 1: Password encoding round-trip | `PasswordEncodingPropertyTest` | BCrypt encode/verify cycle |
| 2: Password preservation | `CredentialUpdatePropertyTest` | Update without password preserves hash |
| 3: Login code uniqueness | `UniqueLoginCodePropertyTest` | Duplicate rejection |
| 4: Password never in response | `ResponseSecurityPropertyTest` | No password in any DTO |
| 5: Password validation completeness | `PasswordValidationPropertyTest` | All unmet rules reported |
| 6: Login code filter | `FilterPropertyTest` | Case-insensitive substring matching |
| 7: CRUD lifecycle | `CrudLifecyclePropertyTest` | Create → Read → Update → Delete consistency |
| 8: Validation error completeness | `ValidationErrorPropertyTest` | All invalid fields reported |
| 9: Error response format | `ErrorResponseFormatPropertyTest` | Standardized JSON structure |
| 10: Internal error hiding | `ErrorInfoHidingPropertyTest` | No internals leaked |
| 11: Constraint violation mapping | `ConstraintMappingPropertyTest` | Correct HTTP status per constraint type |

### Unit Tests

Focus areas:
- `AuthCredentialMapper` — mapping entity ↔ DTO
- `SecurityConfig` — endpoint security rules (actuator open, others secured)
- `PasswordValidator` — custom annotation validator logic
- Edge cases: null password in update, empty login_code, UUID format validation

### Integration Tests

- `@SpringBootTest` with Testcontainers (PostgreSQL)
- Keycloak integration with mock JWT tokens (using `spring-security-test`)
- Full request lifecycle through controller → service → repository → database

### Test Dependencies

```groovy
testImplementation 'org.springframework.boot:spring-boot-starter-test'
testImplementation 'org.springframework.security:spring-security-test'
testImplementation 'net.jqwik:jqwik:1.9.2'
testImplementation 'org.testcontainers:postgresql:1.20.4'
testImplementation 'org.testcontainers:junit-jupiter:1.20.4'
testRuntimeOnly 'org.junit.platform:junit-platform-launcher'
```

