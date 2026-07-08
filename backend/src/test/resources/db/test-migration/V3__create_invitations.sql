CREATE TABLE invitations (
    id UUID PRIMARY KEY,
    event_id UUID NOT NULL REFERENCES events(id) ON DELETE CASCADE,
    created_by UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    invite_code VARCHAR(40) UNIQUE NOT NULL,
    invite_type VARCHAR(30) NOT NULL DEFAULT 'GENERAL',
    expires_at TIMESTAMP WITH TIME ZONE,
    max_uses INT,
    used_count INT NOT NULL DEFAULT 0,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    CONSTRAINT chk_invitation_usage CHECK (max_uses IS NULL OR max_uses >= 1),
    CONSTRAINT chk_used_count CHECK (used_count >= 0)
);

CREATE INDEX idx_invitations_event_id ON invitations(event_id);
CREATE INDEX idx_invitations_invite_code ON invitations(invite_code);
CREATE INDEX idx_invitations_active ON invitations(is_active);
