CREATE DATABASE bankaccountdb;

-- Connect to bankaccountdb before executing the statements below

CREATE TABLE bank_accounts (
    id BIGSERIAL PRIMARY KEY,
    account_number VARCHAR(50) NOT NULL UNIQUE,
    customer_id VARCHAR(50) NOT NULL,
    first_name VARCHAR(100) NOT NULL,
    last_name VARCHAR(100) NOT NULL,
    account_type VARCHAR(20) NOT NULL,
    balance DECIMAL(19, 2) NOT NULL,
    currency VARCHAR(3) NOT NULL,
    status VARCHAR(20) NOT NULL,
    CONSTRAINT chk_account_type CHECK (account_type IN ('SAVINGS', 'CURRENT')),
    CONSTRAINT chk_account_status CHECK (status IN ('ACTIVE', 'INACTIVE', 'CLOSED')),
    CONSTRAINT chk_balance CHECK (balance >= 0)
);

-- Sample Data

INSERT INTO bank_accounts (account_number, customer_id, first_name, last_name, account_type, balance, currency, status) VALUES
('ACC-10000001', 'CUST-1001', 'Siraj', 'Chaudhary', 'SAVINGS', 150000.00, 'INR', 'ACTIVE'),
('ACC-10000002', 'CUST-1001', 'Siraj', 'Chaudhary', 'CURRENT', 275000.00, 'INR', 'ACTIVE'),
('ACC-10000003', 'CUST-1002', 'Aarav', 'Sharma', 'SAVINGS', 50000.00, 'INR', 'ACTIVE'),
('ACC-10000004', 'CUST-1003', 'Diya', 'Patel', 'CURRENT', 125000.00, 'INR', 'ACTIVE'),
('ACC-10000005', 'CUST-1004', 'Arjun', 'Reddy', 'SAVINGS', 75000.00, 'INR', 'ACTIVE'),
('ACC-10000006', 'CUST-1005', 'Ananya', 'Mehta', 'SAVINGS', 32000.00, 'INR', 'INACTIVE'),
('ACC-10000007', 'CUST-1006', 'Rohan', 'Verma', 'CURRENT', 250000.00, 'INR', 'ACTIVE'),
('ACC-10000008', 'CUST-1007', 'Ishita', 'Kapoor', 'SAVINGS', 18500.00, 'INR', 'CLOSED'),
('ACC-10000009', 'CUST-1008', 'Vikram', 'Singh', 'SAVINGS', 98000.00, 'INR', 'ACTIVE'),
('ACC-10000010', 'CUST-1009', 'Neha', 'Joshi', 'CURRENT', 310000.00, 'INR', 'ACTIVE'),
('ACC-10000011', 'CUST-1010', 'Rahul', 'Deshmukh', 'SAVINGS', 45000.00, 'INR', 'ACTIVE'),
('ACC-10000012', 'CUST-1011', 'Priya', 'Nair', 'SAVINGS', 68000.00, 'INR', 'ACTIVE'),
('ACC-10000013', 'CUST-1012', 'Aditya', 'Kulkarni', 'CURRENT', 185000.00, 'INR', 'ACTIVE'),
('ACC-10000014', 'CUST-1013', 'Sneha', 'Iyer', 'SAVINGS', 82000.00, 'INR', 'ACTIVE'),
('ACC-10000015', 'CUST-1014', 'Karan', 'Malhotra', 'CURRENT', 425000.00, 'INR', 'ACTIVE'),
('ACC-10000016', 'CUST-1015', 'Pooja', 'Gupta', 'SAVINGS', 27000.00, 'INR', 'INACTIVE'),
('ACC-10000017', 'CUST-1016', 'Siddharth', 'Rao', 'CURRENT', 195000.00, 'INR', 'ACTIVE'),
('ACC-10000018', 'CUST-1017', 'Kavya', 'Menon', 'SAVINGS', 56000.00, 'INR', 'ACTIVE'),
('ACC-10000019', 'CUST-1018', 'Akash', 'Jain', 'SAVINGS', 39000.00, 'INR', 'CLOSED'),
('ACC-10000020', 'CUST-1019', 'Meera', 'Pillai', 'CURRENT', 340000.00, 'INR', 'ACTIVE');

SELECT * FROM bank_accounts ORDER BY id;