# Web App

Next.js app for public invite flows, guest event pages, and host/admin screens.

## Responsibilities

- Landing page
- Join event page
- Invite preview page
- Guest event view
- RSVP page
- Gallery page
- Host dashboard

## Suggested Folder Shape

```text
src/
├── app/
│   ├── join/
│   ├── events/
│   └── host/
├── components/
├── features/
│   ├── auth/
│   ├── events/
│   ├── invitations/
│   ├── rsvp/
│   └── gallery/
├── lib/
│   ├── api/
│   ├── auth/
│   └── config/
└── styles/
```

The web app should stay thin: call backend APIs, render fast invite/event pages, and avoid duplicating backend business rules.
