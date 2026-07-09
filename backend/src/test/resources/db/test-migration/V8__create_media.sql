CREATE TABLE media (
    id UUID PRIMARY KEY,
    event_id UUID NOT NULL REFERENCES events(id) ON DELETE CASCADE,
    uploaded_by UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    media_type VARCHAR(30) NOT NULL DEFAULT 'IMAGE',
    storage_key TEXT NOT NULL,
    url TEXT,
    thumbnail_url TEXT,
    original_filename VARCHAR(255),
    content_type VARCHAR(100),
    file_size_bytes BIGINT,
    caption TEXT,
    status VARCHAR(30) NOT NULL DEFAULT 'PENDING',
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_media_event_status_created_at ON media(event_id, status, created_at DESC);
CREATE INDEX idx_media_uploaded_by ON media(uploaded_by);
