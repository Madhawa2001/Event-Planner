# Event Planner

Monorepo for a private event companion platform: mobile app, web app, and Spring Boot backend.

## Workspace Structure

```text
Event-Planner/
├── backend/        # Spring Boot REST API
├── mobile/         # Flutter Android/iOS app
├── web/            # Next.js web app for guests and hosts
├── shared/         # Shared contracts, docs, generated API clients, assets
├── infra/          # Docker, local services, deployment/IaC later
├── database/       # Database design notes, ERDs, reference SQL, seeds
├── docs/           # Product, architecture, API, and database planning
└── README.md
```

## Build Order

1. Backend foundation: auth, users, database migrations, OpenAPI.
2. Event core: create/update/list events and participant roles.
3. Invite flow: invite code, QR join, duplicate join prevention.
4. Mobile MVP screens: login, my events, create event, event details.
5. Web MVP pages: join event, invite preview, RSVP, gallery.
6. Event-day features: agenda, announcements, RSVP, photo upload.

## Backend Quick Start

Start local services from the repo root:

```powershell
docker-compose up
```

If your Docker install uses the newer plugin command:

```powershell
docker compose up
```

Run the API from `backend/`:

```powershell
.\mvnw.cmd spring-boot:run
```

On macOS/Linux or Git Bash:

```sh
./mvnw spring-boot:run
```

Health check:

```text
GET http://localhost:8080/api/health
```

## Tests

Backend tests are documented in:

```text
docs/testing.md
```

Run them from `backend/`:

```powershell
.\mvnw.cmd test
```

## App Boundaries

The backend owns data, authorization, and business rules. Mobile and web use the same REST API. The `shared/` folder is only for shared contracts or generated files, not app-specific business logic.
