-- Create database
CREATE DATABASE IF NOT EXISTS item_db;
USE item_db;

-- Create Item table
CREATE TABLE IF NOT EXISTS item (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    price FLOAT NOT NULL
);

-- Insert sample data (optional)
INSERT INTO item (name, price) VALUES 
('Laptop', 999.99),
('Mouse', 29.99),
('Keyboard', 79.99),
('Monitor', 299.99),
('USB Cable', 9.99);
