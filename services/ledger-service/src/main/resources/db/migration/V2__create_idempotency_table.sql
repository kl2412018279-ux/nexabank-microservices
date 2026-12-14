CREATE TABLE idempotency_records (
    id UUID PRIMARY KEY,

    idempotency_key VARCHAR(100) NOT NULL UNIQUE,

    request_hash VARCHAR(64) NOT NULL,

    journal_id UUID,

    status VARCHAR(20) NOT NULL,

    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    CONSTRAINT fk_idempotency_journal
        FOREIGN KEY (journal_id)
        REFERENCES journal_entries(id),

    CONSTRAINT chk_idempotency_status
        CHECK (status IN ('PROCESSING', 'COMPLETED', 'FAILED'))
);

CREATE INDEX idx_idempotency_journal
    ON idempotency_records(journal_id);