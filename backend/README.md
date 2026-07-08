# Backend

Spring Boot REST API for the event platform.

## Responsibilities

- Authentication verification
- User profiles
- Event management
- Invitations and QR join flow
- Participants and roles
- Agenda and announcements
- RSVP
- Media metadata and pre-signed upload URLs
- Future voting and leaderboard APIs

## Package Rule

Use feature-based packages, not global `controller/`, `service/`, `repository/`, `model/`, or `dto/` folders.

## Package Shape

```text
src/main/java/com/eventplanner/
├── auth/
├── security/
├── user/
│   ├── User.java
│   ├── UserRepository.java
│   ├── UserService.java
│   ├── UserController.java
│   └── dto/
│       ├── UserResponse.java
│       ├── UpdateUserRequest.java
│       └── SyncUserRequest.java
├── event/
├── invitation/
├── participant/
├── agenda/
├── announcement/
├── rsvp/
├── media/
├── voting/
├── notification/
└── common/
```

Example for future modules:

```text
event/EventController.java
event/EventService.java
event/EventRepository.java
event/Event.java
event/dto/EventResponse.java
```

Keep this as a modular monolith first. Split services only after the product has real usage pressure.
