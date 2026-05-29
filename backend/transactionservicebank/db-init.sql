CREATE TABLE IF NOT EXISTS saving_transactions (
    id UUID PRIMARY KEY,
    request_uuid VARCHAR(36) UNIQUE NOT NULL,
    acct_id VARCHAR(10) UNIQUE NOT NULL,
    acct_curr VARCHAR(10) NOT NULL,
    tran_date DATE NOT NULL,
    tran_id VARCHAR(6) UNIQUE NOT NULL,
    due_date DATE NOT NULL,
    open_date DATE NOT NULL,
    payment_account VARCHAR(50) NOT NULL,
    deposit_amount NUMERIC(18,2) NOT NULL,
    tenor_value INT NOT NULL,
    tenor_type VARCHAR(10) NOT NULL,
    product_type VARCHAR(50) NOT NULL,
    interest_rate NUMERIC(10,4) NOT NULL,
    interest_payout_method VARCHAR(50) NOT NULL,
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP NOT NULL
);
