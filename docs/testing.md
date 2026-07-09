# Testing

The backend uses the standard Spring Boot testing stack:

- JUnit 5 for test structure
- Spring Boot Test + MockMvc for API integration tests
- H2 in PostgreSQL compatibility mode for integration-test database bootstrapping

## Test Types

Most backend tests should be integration-style API tests. They exercise real HTTP endpoints through Spring MVC without starting a real server.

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

- host syncs user
- host creates event
- host creates invitation
- guest syncs user
- guest joins event
- guest sees joined event
- duplicate join returns `alreadyJoined=true`
- expired invite rejection
- max-used invite rejection
- host creates, updates, deletes agenda items
- guest views agenda
- guest cannot create, update, or delete agenda items
- non-participant cannot view agenda
- agenda list sorting by start time, then sort order
- event creation creates event settings presets
- participants can view event settings
- only hosts/co-hosts can update event settings
- non-participants cannot view event settings
- host/co-host announcement creation
- participant announcement viewing and sorting
- guest/non-participant announcement access rules
- event settings blocking new announcement creation
- RSVP create/update behavior
- host-only RSVP list and summary access
- RSVP settings rules for disabling RSVP, plus-ones, and meal preferences
- media upload URL and completion flow
- media upload access rules from event settings
- active media listing and soft-delete behavior
- media delete permissions for uploaders and hosts/co-hosts
- device token registration and duplicate reactivation
- notification fan-out to event participants
- notification owner read permissions
- host-only event notification sending
- participant and host check-in flows
- check-in settings and permission rules
- check-in idempotency and summary counts
- guest group management and visibility rules
- targeted announcement visibility and notification audience rules
- poll creation access and event-setting rules
- participant/non-participant poll voting rules
- single-choice vote replacement and multiple-choice voting
- closed poll voting rejection and poll result counts
- event home dashboard/BFF participant summary
- host dashboard/BFF summary and host-only access rules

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
