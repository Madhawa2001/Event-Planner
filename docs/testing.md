# Testing

The backend uses the standard Spring Boot testing stack:

- JUnit 5 for test structure
- AssertJ for readable assertions
- Mockito for focused unit tests
- Spring Boot Test + MockMvc for API integration tests
- H2 in PostgreSQL compatibility mode for integration-test database bootstrapping

## Test Types

Unit tests live close to the feature package they test.

Example:

```text
backend/src/test/java/com/eventplanner/invitation/InvitationServiceTest.java
```

Integration tests exercise real HTTP endpoints through Spring MVC without starting a real server.

Example:

```text
backend/src/test/java/com/eventplanner/integration/InvitationFlowIntegrationTest.java
```

## Run Tests

From `backend/`:

```powershell
.\mvnw.cmd test
```

On macOS/Linux or Git Bash:

```sh
./mvnw test
```

## Current Coverage

Current tests cover:

- expired invite rejection
- max-used invite rejection
- duplicate joins not consuming invitation usage
- full API flow:
  - host syncs user
  - host creates event
  - host creates invitation
  - guest syncs user
  - guest joins event
  - guest sees joined event
  - duplicate join returns `alreadyJoined=true`

## Notes

The integration tests use H2 so they can run without Docker or a local PostgreSQL password. Local development and production still use PostgreSQL.

Because H2 does not support every PostgreSQL alias exactly, test migrations live in:

```text
backend/src/test/resources/db/test-migration/
```

Production migrations remain the source of truth for real PostgreSQL and live in:

```text
backend/src/main/resources/db/migration/
```
