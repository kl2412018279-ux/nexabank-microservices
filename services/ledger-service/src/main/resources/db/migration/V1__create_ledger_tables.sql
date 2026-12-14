CREATE TABLE ledger_accounts (
    id UUID PRIMARY KEY,
    account_number VARCHAR(30) NOT NULL UNIQUE,
    currency VARCHAR(3) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE journal_entries (
    id UUID PRIMARY KEY,
    reference VARCHAR(100) NOT NULL UNIQUE,
    description VARCHAR(255),
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE ledger_postings (
    id UUID PRIMARY KEY,
    journal_entry_id UUID NOT NULL REFERENCES journal_entries(id),
    account_id UUID NOT NULL REFERENCES ledger_accounts(id),
    debit NUMERIC(19,2) NOT NULL DEFAULT 0,
    credit NUMERIC(19,2) NOT NULL DEFAULT 0,

    CONSTRAINT chk_nonnegative
        CHECK (debit >= 0 AND credit >= 0),

    CONSTRAINT chk_debit_credit
        CHECK (
            (debit > 0 AND credit = 0)
            OR
            (credit > 0 AND debit = 0)
        )
);

CREATE INDEX idx_postings_journal
    ON ledger_postings(journal_entry_id);

CREATE INDEX idx_postings_account
    ON ledger_postings(account_id);