# Database

PostgreSQL database design and support files for the Event Planner platform.

## Purpose

This folder is for database documentation and database-adjacent assets that are useful outside the Spring Boot runtime.

Use it for:

- Schema design notes
- ERD diagrams
- Reference SQL
- Seed data for local development
- Manual query examples
- Migration planning notes

Do not put executable Flyway migrations here. Runtime migrations stay in:

```text
backend/src/main/resources/db/migration/
```

That keeps Spring Boot startup simple while still giving the database its own planning space.

## Current MVP Tables

Implemented through Flyway:

- `users`
- `events`
- `event_participants`

Next first-phase table:

- `invitations`

Later MVP tables:

- `agenda_items`
- `announcements`
- `rsvps`
- `media`

Future tables:

- `photo_contests`
- `photo_votes`

## Suggested Folder Shape

```text
database/
├── README.md
├── schema/
│   ├── mvp-schema.md
│   └── initial-schema-reference.sql
├── seeds/
│   └── README.md
└── diagrams/
    └── README.md
```
