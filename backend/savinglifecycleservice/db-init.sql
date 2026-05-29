-- db-init.sql
-- PostgreSQL initialization script for lifecycleservicedb

CREATE TABLE IF NOT EXISTS settlement_transactions (
    transaction_number VARCHAR(20) PRIMARY KEY,
    execution_date DATE NOT NULL,
    savings_account VARCHAR(20) NOT NULL,
    settlement_date DATE NOT NULL,
    payment_account_number VARCHAR(10) NOT NULL,
    settlement_amount NUMERIC(18,2) NOT NULL,
    settlement_type VARCHAR(50) NOT NULL,
    description VARCHAR(255),
    currency VARCHAR(10) NOT NULL,
    accounting_date DATE NOT NULL,
    interest_amount NUMERIC(18,2) NOT NULL
);
