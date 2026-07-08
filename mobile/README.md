# Mobile App

Flutter app for Android and iOS.

## Responsibilities

- Login/signup
- My events
- Create event
- Join event by QR or invite link
- Event details
- Agenda
- Announcements
- RSVP
- Gallery and photo upload
- Profile

## Suggested Folder Shape

```text
lib/
├── app/
├── core/
│   ├── config/
│   ├── network/
│   ├── routing/
│   └── theme/
├── features/
│   ├── auth/
│   ├── events/
│   ├── invitations/
│   ├── agenda/
│   ├── announcements/
│   ├── rsvp/
│   ├── gallery/
│   └── profile/
└── shared/
    ├── widgets/
    ├── models/
    └── utils/
```

Each feature should contain its UI, state, API/data code, and models unless the model is truly shared across the app.
