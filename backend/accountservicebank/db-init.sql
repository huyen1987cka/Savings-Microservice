-- db-init.sql
-- PostgreSQL initialization script for accountservicebank

CREATE TABLE IF NOT EXISTS payment_accounts (
    acct_id VARCHAR(10) PRIMARY KEY,
    customer_id VARCHAR(50) NOT NULL,
    account_name VARCHAR(255) NOT NULL,
    currency VARCHAR(10) NOT NULL,
    balance NUMERIC(18,2) NOT NULL,
    status VARCHAR(30) NOT NULL,
    open_date DATE NOT NULL,
    created_at TIMESTAMP NOT NULL
);

INSERT INTO payment_accounts (acct_id, customer_id, account_name, currency, balance, status, open_date, created_at)
VALUES
    ('1000000001', 'KH001', 'Tài khoản thanh toán KH001', 'VND', 10000000.00, 'ACTIVE', CURRENT_DATE, CURRENT_TIMESTAMP),
    ('1000000002', 'KH002', 'Tài khoản thanh toán KH002', 'VND', 5000000.00, 'FROZEN', CURRENT_DATE, CURRENT_TIMESTAMP)
ON CONFLICT (acct_id) DO NOTHING;
