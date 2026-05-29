-- db-init.sql
-- PostgreSQL initialization script for interestcalculationservice
-- Shared DB with savingscontractservice (read-only access)

CREATE TABLE IF NOT EXISTS savings_contracts (
    savings_account VARCHAR(20) PRIMARY KEY,
    currency VARCHAR(10) NOT NULL,
    term INT NOT NULL,
    term_type VARCHAR(10) NOT NULL,
    product_type VARCHAR(50) NOT NULL,
    interest_rate NUMERIC(8,4) NOT NULL,
    interest_payment_method VARCHAR(20) NOT NULL,
    acct_id VARCHAR(10) NOT NULL,
    customer_id VARCHAR(20),
    acct_curr VARCHAR(10) NOT NULL,
    tran_date DATE NOT NULL,
    tran_id VARCHAR(50) NOT NULL,
    due_date DATE NOT NULL,
    open_date DATE NOT NULL,
    principal_amount NUMERIC(18,2) NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE'
);
