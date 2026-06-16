-- Create database
CREATE DATABASE IF NOT EXISTS money_transfer;
USE money_transfer;

-- Create users table
CREATE TABLE IF NOT EXISTS users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    email VARCHAR(100) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    role ENUM('USER','ADMIN') NOT NULL DEFAULT 'USER',
    status ENUM('ACTIVE','INACTIVE','LOCKED') NOT NULL DEFAULT 'ACTIVE',
    reward_points INT NOT NULL DEFAULT 0,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Create accounts table
CREATE TABLE IF NOT EXISTS accounts (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    account_number VARCHAR(34) NOT NULL UNIQUE,
    user_id BIGINT NOT NULL,
    balance DECIMAL(19,4) NOT NULL DEFAULT 0.0000,
    currency CHAR(3) NOT NULL DEFAULT 'USD',
    status ENUM('ACTIVE','FROZEN','CLOSED') NOT NULL DEFAULT 'ACTIVE',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_accounts_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE RESTRICT,
    INDEX idx_accounts_user_id (user_id),
    INDEX idx_accounts_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Create transactions table
CREATE TABLE IF NOT EXISTS transactions (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    transaction_reference VARCHAR(64) NOT NULL UNIQUE,
    source_account_id BIGINT NOT NULL,
    destination_account_id BIGINT NOT NULL,
    amount DECIMAL(19,4) NOT NULL,
    currency CHAR(3) NOT NULL,
    type ENUM('TRANSFER','DEBIT','CREDIT') NOT NULL DEFAULT 'TRANSFER',
    status ENUM('PENDING','COMPLETED','FAILED','REVERSED') NOT NULL DEFAULT 'COMPLETED',
    reward_points INT NOT NULL DEFAULT 0,
    description VARCHAR(255),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    completed_at TIMESTAMP NULL,
    CONSTRAINT fk_transactions_source_account FOREIGN KEY (source_account_id) REFERENCES accounts(id) ON DELETE RESTRICT,
    CONSTRAINT fk_transactions_destination_account FOREIGN KEY (destination_account_id) REFERENCES accounts(id) ON DELETE RESTRICT,
    CONSTRAINT chk_transactions_accounts_different CHECK (source_account_id <> destination_account_id),
    CONSTRAINT chk_transactions_positive_amount CHECK (amount > 0),
    INDEX idx_transactions_source_account (source_account_id),
    INDEX idx_transactions_destination_account (destination_account_id),
    INDEX idx_transactions_created_at (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Create transfer_requests table
CREATE TABLE IF NOT EXISTS transfer_requests (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    idempotency_key VARCHAR(128) NOT NULL UNIQUE,
    user_id BIGINT NOT NULL,
    request_hash VARCHAR(128) NOT NULL,
    source_account_id BIGINT NOT NULL,
    destination_account_id BIGINT NOT NULL,
    amount DECIMAL(19,4) NOT NULL,
    currency CHAR(3) NOT NULL,
    status ENUM('RECEIVED','EXECUTED','DUPLICATE') NOT NULL DEFAULT 'RECEIVED',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    processed_at TIMESTAMP NULL,
    CONSTRAINT fk_transfer_requests_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE RESTRICT,
    INDEX idx_transfer_requests_user_id (user_id),
    INDEX idx_transfer_requests_created_at (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Create audit_logs table
CREATE TABLE IF NOT EXISTS audit_logs (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    entity_name VARCHAR(64) NOT NULL,
    entity_id BIGINT NULL,
    action VARCHAR(64) NOT NULL,
    performed_by VARCHAR(50) NOT NULL,
    details TEXT NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_audit_logs_entity_name (entity_name),
    INDEX idx_audit_logs_entity_id (entity_id),
    INDEX idx_audit_logs_performed_by (performed_by)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Insert test users
-- Password: alice123 (BCrypt hash with 12 rounds)
-- Password: bob123
-- Password: admin123
INSERT INTO users (username, email, password_hash, role, status) VALUES
('alice', 'alice@example.com', '$2a$12$RZxwLpKJgBjNfVJL..MaCODiLCT.KKKbh7lj4L4c0Rv7UrNFp5Nfa', 'USER', 'ACTIVE'),
('bob', 'bob@example.com', '$2a$12$qsXmVBKXB3.A7.Lk9C8uuuG5Z0h6F3.a7kCq0X3PwVqJqB5KfXb6m', 'USER', 'ACTIVE'),
('admin', 'admin@example.com', '$2a$12$rQvw.6CqwVFYsA3eZU1aLuG0vv3KVrn.9dXnEQLvzXHYD6j7sKQJe', 'ADMIN', 'ACTIVE');

-- Insert test accounts with balances
INSERT INTO accounts (account_number, user_id, balance, currency, status) VALUES
('ACC-0001-ALICE-001', 1, 10000.0000, 'USD', 'ACTIVE'),
('ACC-0002-ALICE-002', 1, 5000.0000, 'USD', 'ACTIVE'),
('ACC-0003-BOB-001', 2, 8000.0000, 'USD', 'ACTIVE'),
('ACC-0004-BOB-002', 2, 3000.0000, 'USD', 'ACTIVE');

-- Insert audit logs for seed data
INSERT INTO audit_logs (entity_name, entity_id, action, performed_by, details) VALUES
('USER', 1, 'USER_CREATED', 'system', 'Seed user Alice created'),
('USER', 2, 'USER_CREATED', 'system', 'Seed user Bob created'),
('USER', 3, 'USER_CREATED', 'system', 'Seed user Admin created'),
('ACCOUNT', 1, 'ACCOUNT_CREATED', 'system', 'Seed account ACC-0001-ALICE-001 created'),
('ACCOUNT', 2, 'ACCOUNT_CREATED', 'system', 'Seed account ACC-0002-ALICE-002 created'),
('ACCOUNT', 3, 'ACCOUNT_CREATED', 'system', 'Seed account ACC-0003-BOB-001 created'),
('ACCOUNT', 4, 'ACCOUNT_CREATED', 'system', 'Seed account ACC-0004-BOB-002 created');
