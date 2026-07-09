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
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL
);

CREATE INDEX idx_event_settings_event_id ON event_settings(event_id);
