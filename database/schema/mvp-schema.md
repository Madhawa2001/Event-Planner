# MVP Database Schema

The database is PostgreSQL-first and uses UUID primary keys, foreign keys, indexes, and `timestamptz` for date/time fields.

## Core Entities

```text
users
events
event_participants
invitations
agenda_items
announcements
rsvps
media
photo_contests
photo_votes
```

## Relationship Overview

```text
User 1 -> many Events as host
User many -> many Events through event_participants
Event 1 -> many Invitations
Event 1 -> many AgendaItems
Event 1 -> many Announcements
Event 1 -> many RSVPs
Event 1 -> many Media
Event 1 -> many PhotoContests
PhotoContest 1 -> many PhotoVotes
Media 1 -> many PhotoVotes
```

## Implementation Order

Phase 1:

```text
users
events
event_participants
invitations
```

Phase 2:

```text
agenda_items
announcements
rsvps
media
```

Future:

```text
photo_contests
photo_votes
```

## Java Enums

```text
EventType:
WEDDING, BIRTHDAY, PARTY, CORPORATE, GRADUATION, CUSTOM

EventVisibility:
PRIVATE, PUBLIC_LINK

EventStatus:
DRAFT, PUBLISHED, CANCELLED, COMPLETED

ParticipantRole:
HOST, CO_HOST, GUEST

RsvpStatus:
GOING, MAYBE, NOT_GOING

InvitationType:
GENERAL, VIP, FAMILY, FRIENDS

AnnouncementPriority:
LOW, NORMAL, HIGH, URGENT

MediaType:
IMAGE, VIDEO

MediaStatus:
ACTIVE, HIDDEN, DELETED, FLAGGED

PhotoContestStatus:
DRAFT, OPEN, CLOSED, CANCELLED
```
