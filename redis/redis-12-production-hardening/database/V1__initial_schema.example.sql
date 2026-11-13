-- ILLUSTRATIVE ONLY. Reconcile with Section 11 entity mappings before use.
CREATE TABLE account (
    id BIGINT PRIMARY KEY,
    account_number VARCHAR(40) NOT NULL UNIQUE,
    currency CHAR(3) NOT NULL,
    balance NUMERIC(19, 4) NOT NULL CHECK (balance >= 0),
    status VARCHAR(24) NOT NULL,
    version BIGINT NOT NULL DEFAULT 0
);

CREATE TABLE transfer (
    id UUID PRIMARY KEY,
    client_id VARCHAR(120) NOT NULL,
    idempotency_key VARCHAR(160) NOT NULL,
    request_hash CHAR(64) NOT NULL,
    source_account_id BIGINT NOT NULL REFERENCES account(id),
    destination_account_id BIGINT NOT NULL REFERENCES account(id),
    amount NUMERIC(19, 4) NOT NULL CHECK (amount > 0),
    currency CHAR(3) NOT NULL,
    status VARCHAR(24) NOT NULL,
    response_payload TEXT,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT uq_transfer_client_idempotency UNIQUE (client_id, idempotency_key)
);

CREATE TABLE outbox_event (
    id BIGSERIAL PRIMARY KEY,
    event_id UUID NOT NULL UNIQUE,
    aggregate_id VARCHAR(120) NOT NULL,
    event_type VARCHAR(160) NOT NULL,
    payload TEXT NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    published_at TIMESTAMPTZ
);

CREATE INDEX ix_outbox_unpublished ON outbox_event (created_at)
    WHERE published_at IS NULL;
