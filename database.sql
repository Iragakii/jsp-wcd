-- Create database
CREATE DATABASE IF NOT EXISTS product_cart_app;
USE product_cart_app;

-- Create products table
CREATE TABLE IF NOT EXISTS products (
    id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(255) NOT NULL,
    price DECIMAL(10,2) NOT NULL,
    description TEXT
);

-- Insert sample data
INSERT INTO products (name, price, description) VALUES
('Laptop Dell', 1500.00, 'High-performance laptop for work and gaming'),
('Mouse Logitech', 25.50, 'Wireless optical mouse'),
('Keyboard Mechanical', 75.00, 'RGB mechanical keyboard'),
('Monitor 24"', 200.00, 'Full HD monitor');
