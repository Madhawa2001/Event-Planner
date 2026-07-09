CREATE EXTENSION IF NOT EXISTS pgcrypto;

UPDATE events
SET visibility = CASE visibility
    WHEN 'INVITE_ONLY' THEN 'PRIVATE_INVITE_ONLY'
    WHEN 'PRIVATE' THEN 'PRIVATE_INVITE_ONLY'
    WHEN 'PUBLIC' THEN 'PUBLIC_LINK'
    ELSE visibility
END;

CREATE TABLE event_settings (
    id UUID PRIMARY KEY,
    event_id UUID NOT NULL UNIQUE REFERENCES events(id) ON DELETE CASCADE,
    join_policy VARCHAR(50) NOT NULL,
    approval_policy VARCHAR(50) NOT NULL,
    allow_guest_uploads BOOLEAN NOT NULL DEFAULT TRUE,
    allow_guest_comments BOOLEAN NOT NULL DEFAULT TRUE,
    allow_guest_invites BOOLEAN NOT NULL DEFAULT FALSE,
    show_guest_list BOOLEAN NOT NULL DEFAULT FALSE,
    enable_rsvp BOOLEAN NOT NULL DEFAULT TRUE,
    enable_agenda BOOLEAN NOT NULL DEFAULT TRUE,
    enable_announcements BOOLEAN NOT NULL DEFAULT TRUE,
    enable_photo_gallery BOOLEAN NOT NULL DEFAULT TRUE,
    enable_photo_contest BOOLEAN NOT NULL DEFAULT FALSE,
    enable_polls BOOLEAN NOT NULL DEFAULT FALSE,
    enable_song_requests BOOLEAN NOT NULL DEFAULT FALSE,
    enable_guestbook BOOLEAN NOT NULL DEFAULT FALSE,
    enable_check_in BOOLEAN NOT NULL DEFAULT FALSE,
    enable_feedback_form BOOLEAN NOT NULL DEFAULT FALSE,
    enable_dress_code BOOLEAN NOT NULL DEFAULT FALSE,
    enable_gift_registry BOOLEAN NOT NULL DEFAULT FALSE,
    enable_meal_preference BOOLEAN NOT NULL DEFAULT FALSE,
    enable_plus_one BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMPTZ NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL
);

CREATE INDEX idx_event_settings_event_id ON event_settings(event_id);

INSERT INTO event_settings (
    id,
    event_id,
    join_policy,
    approval_policy,
    allow_guest_uploads,
    allow_guest_comments,
    allow_guest_invites,
    show_guest_list,
    enable_rsvp,
    enable_agenda,
    enable_announcements,
    enable_photo_gallery,
    enable_photo_contest,
    enable_polls,
    enable_song_requests,
    enable_guestbook,
    enable_check_in,
    enable_feedback_form,
    enable_dress_code,
    enable_gift_registry,
    enable_meal_preference,
    enable_plus_one,
    created_at,
    updated_at
)
SELECT
    gen_random_uuid(),
    e.id,
    CASE
        WHEN e.type IN ('BIRTHDAY', 'PARTY', 'GRADUATION', 'SPORTS', 'COMMUNITY', 'MEETUP') THEN 'GUEST_MODE_ALLOWED'
        ELSE 'LOGIN_REQUIRED'
    END,
    CASE
        WHEN e.type IN ('BIRTHDAY', 'PARTY', 'GRADUATION', 'SPORTS', 'COMMUNITY', 'MEETUP', 'CUSTOM') THEN 'AUTO_APPROVE'
        ELSE 'HOST_APPROVAL_REQUIRED'
    END,
    CASE WHEN e.type IN ('CORPORATE') THEN FALSE ELSE TRUE END,
    CASE WHEN e.type IN ('CORPORATE') THEN FALSE ELSE TRUE END,
    CASE WHEN e.type IN ('BIRTHDAY', 'PARTY', 'SPORTS', 'COMMUNITY', 'MEETUP') THEN TRUE ELSE FALSE END,
    CASE WHEN e.type IN ('BIRTHDAY', 'PARTY', 'CONFERENCE', 'SPORTS', 'COMMUNITY', 'MEETUP') THEN TRUE ELSE FALSE END,
    TRUE,
    TRUE,
    TRUE,
    CASE WHEN e.type IN ('CORPORATE') THEN FALSE ELSE TRUE END,
    CASE WHEN e.type IN ('BIRTHDAY', 'PARTY', 'SPORTS', 'MEETUP') THEN TRUE ELSE FALSE END,
    CASE WHEN e.type IN ('BIRTHDAY', 'PARTY', 'CORPORATE', 'CONFERENCE', 'WORKSHOP', 'GRADUATION', 'SPORTS', 'COMMUNITY', 'MEETUP') THEN TRUE ELSE FALSE END,
    CASE WHEN e.type IN ('BIRTHDAY', 'PARTY', 'GRADUATION') THEN TRUE ELSE FALSE END,
    CASE WHEN e.type IN ('WEDDING', 'BIRTHDAY', 'GRADUATION', 'RELIGIOUS') THEN TRUE ELSE FALSE END,
    CASE WHEN e.type IN ('CORPORATE', 'CONFERENCE', 'WORKSHOP', 'SPORTS', 'COMMUNITY', 'MEETUP') THEN TRUE ELSE FALSE END,
    CASE WHEN e.type IN ('CORPORATE', 'CONFERENCE', 'WORKSHOP', 'COMMUNITY', 'MEETUP') THEN TRUE ELSE FALSE END,
    CASE WHEN e.type IN ('WEDDING', 'PARTY', 'RELIGIOUS', 'SPORTS') THEN TRUE ELSE FALSE END,
    CASE WHEN e.type IN ('WEDDING', 'GRADUATION') THEN TRUE ELSE FALSE END,
    CASE WHEN e.type IN ('WEDDING', 'CORPORATE', 'CONFERENCE', 'WORKSHOP', 'RELIGIOUS') THEN TRUE ELSE FALSE END,
    CASE WHEN e.type IN ('WEDDING', 'BIRTHDAY', 'PARTY', 'GRADUATION', 'RELIGIOUS', 'SPORTS') THEN TRUE ELSE FALSE END,
    NOW(),
    NOW()
FROM events e;
