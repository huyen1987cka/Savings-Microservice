-- db-init.sql
-- PostgreSQL initialization script for customerservicedb

CREATE TABLE IF NOT EXISTS customers (
    customer_code VARCHAR(9) PRIMARY KEY,
    customer_name VARCHAR(100) NOT NULL,
    document_number VARCHAR(20) NOT NULL,
    document_type VARCHAR(20) NOT NULL,
    customer_type VARCHAR(20) NOT NULL,
    date_of_birth DATE NOT NULL,
    place_of_birth VARCHAR(255),
    gender VARCHAR(10) NOT NULL,
    address VARCHAR(255) NOT NULL,
    phone VARCHAR(15) NOT NULL,
    email VARCHAR(255),
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    created_date DATE NOT NULL,
    CONSTRAINT uq_document UNIQUE (document_number, document_type)
);
