# Backend

Spring Boot REST API for the Event Planner platform.

## Responsibilities

- Authentication verification and user sync
- User profiles
- Event management and event settings
- Invitations and QR join flow
- Participants and roles
- Agenda, announcements, RSVP, check-in, guest groups, polls
- Media metadata and local/dev upload URL flow
- Notifications foundation
- Dashboard/BFF read endpoints for frontend screens

## Package Rule

Use feature-based packages, not global `controller/`, `service/`, `repository/`, `model/`, or `dto/` folders.

## Package Shape

```text
src/main/java/com/eventplanner/
|-- auth/
|-- security/
|-- user/
|   |-- User.java
|   |-- UserRepository.java
|   |-- UserService.java
|   |-- UserController.java
|   `-- dto/
|       |-- UserResponse.java
|       |-- UpdateUserRequest.java
|       `-- SyncUserRequest.java
|-- event/
|-- eventsettings/
|-- invitation/
|-- participant/
|-- agenda/
|-- announcement/
|-- rsvp/
|-- media/
|-- notification/
|-- checkin/
|-- guestgroup/
|-- poll/
|-- dashboard/
|-- common/
`-- config/
```

Example feature shape:

```text
poll/
|-- Poll.java
|-- PollRepository.java
|-- PollService.java
|-- PollController.java
|-- PollStatus.java
`-- dto/
    |-- CreatePollRequest.java
    |-- UpdatePollRequest.java
    `-- PollResponse.java
```

## File Roles

- `Controller`: receives HTTP requests and returns DTOs.
- `Service`: business rules and transaction boundary.
- `Repository`: database access through Spring Data JPA.
- `Entity`: database table mapping.
- `DTO`: API request/response object. Controllers should not expose entities directly.
- `Enum`: fixed allowed values such as roles, statuses, and types.

## Important Dependencies

- Spring Boot Web: REST controllers and JSON APIs.
- Spring Security: stateless API security.
- Spring Data JPA: repository/database access.
- PostgreSQL Driver: local and production PostgreSQL connection.
- Flyway: versioned database migrations.
- Bean Validation: DTO validation with annotations such as `@NotBlank`, `@NotNull`, `@Size`, and `@Min`.
- Firebase Admin SDK: future real Firebase token verification.
- springdoc-openapi: OpenAPI spec and Swagger UI.
- JUnit 5, Spring Boot Test, MockMvc: integration testing.
- H2: fast test database in PostgreSQL compatibility mode.

## Run Locally

Prerequisites:

- PostgreSQL is running.
- The local database exists.
- Local database credentials are provided through environment variables or local defaults.

From `backend/`:

```powershell
.\mvnw.cmd spring-boot:run
```

Default local app URL:

```text
http://localhost:8080
```

Health check:

```text
http://localhost:8080/api/health
```

If port `8080` is busy, start on another port:

```powershell
$env:SERVER_PORT = "8081"
.\mvnw.cmd spring-boot:run
```

Then use:

```text
http://localhost:8081
http://localhost:8081/api/health
```

Useful environment variables:

```text
DATABASE_URL
DATABASE_USERNAME
DATABASE_PASSWORD
FIREBASE_AUTH_ENABLED
SERVER_PORT
```

Do not commit local database passwords.

## API Documentation

Swagger UI is the browser page for exploring and testing APIs:

```text
http://localhost:8080/swagger-ui.html
http://localhost:8080/swagger-ui/index.html
```

OpenAPI JSON is the machine-readable API spec:

```text
http://localhost:8080/v3/api-docs
```

If the backend is running on another port, replace `8080`. Example:

```text
http://localhost:8081/swagger-ui.html
http://localhost:8081/swagger-ui/index.html
http://localhost:8081/v3/api-docs
```

## Run Tests

From `backend/`:

```powershell
.\mvnw.cmd test
```

The integration tests use H2 and test migrations from:

```text
src/test/resources/db/test-migration/
```

Production PostgreSQL migrations live in:

```text
src/main/resources/db/migration/
```

Keep this backend as a modular monolith first. Split services only after the product has real usage pressure.
