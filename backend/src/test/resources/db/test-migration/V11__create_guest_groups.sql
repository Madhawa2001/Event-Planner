CREATE TABLE guest_groups (
    id UUID PRIMARY KEY,
    event_id UUID NOT NULL REFERENCES events(id) ON DELETE CASCADE,
    created_by UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    name VARCHAR(100) NOT NULL,
    description TEXT,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_guest_groups_event_name UNIQUE (event_id, name)
);

CREATE TABLE guest_group_members (
    id UUID PRIMARY KEY,
    guest_group_id UUID NOT NULL REFERENCES guest_groups(id) ON DELETE CASCADE,
    user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    added_by UUID REFERENCES users(id) ON DELETE SET NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_guest_group_members_group_user UNIQUE (guest_group_id, user_id)
);

CREATE INDEX idx_guest_groups_event_id ON guest_groups(event_id);
CREATE INDEX idx_guest_group_members_group_id ON guest_group_members(guest_group_id);
CREATE INDEX idx_guest_group_members_user_id ON guest_group_members(user_id);
