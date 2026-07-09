CREATE TABLE agenda_items (
    id UUID PRIMARY KEY,
    event_id UUID NOT NULL REFERENCES events(id) ON DELETE CASCADE,
    title VARCHAR(200) NOT NULL,
    description TEXT,
    start_time TIMESTAMP WITH TIME ZONE,
    end_time TIMESTAMP WITH TIME ZONE,
    sort_order INT NOT NULL DEFAULT 0,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL,
    CONSTRAINT chk_agenda_time CHECK (end_time IS NULL OR start_time IS NULL OR end_time >= start_time)
);

CREATE INDEX idx_agenda_items_event_id ON agenda_items(event_id);
CREATE INDEX idx_agenda_items_sort_order ON agenda_items(event_id, sort_order);
CREATE INDEX idx_agenda_items_start_time ON agenda_items(event_id, start_time);
