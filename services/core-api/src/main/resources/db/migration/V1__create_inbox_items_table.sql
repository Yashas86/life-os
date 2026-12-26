CREATE TABLE inbox_items (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    title VARCHAR(255) NOT NULL,
    space VARCHAR(50) NOT NULL DEFAULT 'PERSONAL',
    source_type VARCHAR(50) NOT NULL,
    raw_content TEXT NOT NULL,
    status VARCHAR(30) NOT NULL DEFAULT 'CAPTURED',
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    CONSTRAINT chk_inbox_items_space
        CHECK (space IN ('PERSONAL', 'EDUCATION', 'FAMILY', 'BUSINESS')),
    CONSTRAINT chk_inbox_items_source_type
        CHECK (source_type IN ('NOTE', 'PDF', 'EMAIL', 'NOTIFICATION')),
    CONSTRAINT chk_inbox_items_status
        CHECK (status IN ('CAPTURED', 'UNDERSTOOD', 'PLANNED', 'ARCHIVED'))
);

CREATE INDEX idx_inbox_items_status_created_at
    ON inbox_items (status, created_at DESC);