CREATE TABLE check_ins (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    event_id UUID NOT NULL REFERENCES events(id) ON DELETE CASCADE,
    user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    checked_in_by UUID REFERENCES users(id) ON DELETE SET NULL,
    method VARCHAR(30) NOT NULL DEFAULT 'SELF',
    checked_in_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    note TEXT,
    CONSTRAINT uk_check_ins_event_user UNIQUE (event_id, user_id)
);

CREATE INDEX idx_check_ins_event_id ON check_ins(event_id);
CREATE INDEX idx_check_ins_user_id ON check_ins(user_id);
CREATE INDEX idx_check_ins_checked_in_by ON check_ins(checked_in_by);
