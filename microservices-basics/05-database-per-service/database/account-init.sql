CREATE TABLE IF NOT EXISTS accounts (
    id BIGSERIAL PRIMARY KEY,
    account_number VARCHAR(30) NOT NULL UNIQUE,
    customer_id VARCHAR(30) NOT NULL,
    status VARCHAR(20) NOT NULL,
    currency VARCHAR(3) NOT NULL
);

INSERT INTO accounts (account_number, customer_id, status, currency)
VALUES ('ACC-5001', 'CUST-5001', 'ACTIVE', 'INR')
ON CONFLICT (account_number) DO NOTHING;
