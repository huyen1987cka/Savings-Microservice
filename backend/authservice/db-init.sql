-- db-init.sql
-- PostgreSQL initialization script for authservice
-- This script is idempotent and safe to run multiple times.
-- It is mounted into PostgreSQL's docker-entrypoint-initdb.d directory.

CREATE TABLE IF NOT EXISTS auth_credentials (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    login_code VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMP DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS idx_auth_credentials_login_code
    ON auth_credentials(login_code);
