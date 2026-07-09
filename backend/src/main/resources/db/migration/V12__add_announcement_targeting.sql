ALTER TABLE announcements
    ADD COLUMN target_type VARCHAR(30) NOT NULL DEFAULT 'ALL';

ALTER TABLE announcements
    ADD COLUMN target_group_id UUID REFERENCES guest_groups(id) ON DELETE SET NULL;

CREATE INDEX idx_announcements_target_group_id ON announcements(target_group_id);
