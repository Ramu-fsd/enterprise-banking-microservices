ALTER TABLE outbox_event
    ADD COLUMN claim_token UUID,
    ADD COLUMN claimed_until TIMESTAMPTZ;

CREATE INDEX ix_outbox_claimable ON outbox_event (claimed_until, created_at)
    WHERE published_at IS NULL;
