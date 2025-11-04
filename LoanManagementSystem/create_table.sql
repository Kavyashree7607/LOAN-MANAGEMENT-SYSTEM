CREATE DATABASE IF NOT EXISTS loan_db;
USE loan_db;
CREATE TABLE IF NOT EXISTS loans (
    id INT AUTO_INCREMENT PRIMARY KEY,
    customer_name VARCHAR(100),
    loan_amount DOUBLE,
    interest_rate DOUBLE,
    loan_term INT,
    total_payable DOUBLE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);