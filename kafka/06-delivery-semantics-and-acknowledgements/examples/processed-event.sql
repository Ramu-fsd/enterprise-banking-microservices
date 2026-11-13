-- Illustrative inbox/deduplication table.
-- Insert this row and apply the business update in the same DB transaction.
CREATE TABLE processed_event (
    event_id       VARCHAR(100) PRIMARY KEY,
    event_type     VARCHAR(150) NOT NULL,
    processed_at   TIMESTAMP NOT NULL
);
