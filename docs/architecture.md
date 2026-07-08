# Architecture

## Product Shape

The platform is a private event companion for planning, live updates, guest interaction, and shared memories.

## High-Level System

```text
Flutter Mobile App
        |
Next.js Web App
        |
Spring Boot REST API
        |
PostgreSQL + Object Storage
```

## Main Decisions

- Use REST for the MVP.
- Use PostgreSQL as the main database.
- Use Firebase Authentication for login, verified by the backend.
- Use S3-compatible storage for photos and generated assets.
- Keep Redis, notifications, and gamification as later layers.
- Start as a modular monolith, not microservices.
