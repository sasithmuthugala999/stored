CREATE DATABASE IF NOT EXISTS stored_business_db;
USE stored_business_db;

CREATE TABLE IF NOT EXISTS users (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  full_name VARCHAR(120),
  email VARCHAR(150) NOT NULL UNIQUE,
  password VARCHAR(120),
  role VARCHAR(30)
);

CREATE TABLE IF NOT EXISTS suppliers (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  name VARCHAR(150) NOT NULL,
  contact_person VARCHAR(120),
  email VARCHAR(150),
  phone VARCHAR(30),
  address VARCHAR(255),
  status VARCHAR(30)
);

CREATE TABLE IF NOT EXISTS products (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  name VARCHAR(150) NOT NULL,
  category VARCHAR(80) NOT NULL,
  price DOUBLE NOT NULL,
  stock INT NOT NULL,
  reorder_level INT,
  supplier_id BIGINT,
  sku VARCHAR(80),
  INDEX idx_products_supplier (supplier_id)
);

CREATE TABLE IF NOT EXISTS store_orders (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  customer_name VARCHAR(150) NOT NULL,
  customer_phone VARCHAR(40),
  status VARCHAR(40),
  created_at DATETIME
);

CREATE TABLE IF NOT EXISTS order_items (
  order_id BIGINT NOT NULL,
  product_id BIGINT NOT NULL,
  quantity INT NOT NULL,
  unit_price DOUBLE,
  CONSTRAINT fk_order_items_order FOREIGN KEY (order_id) REFERENCES store_orders(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS staff_members (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  name VARCHAR(150) NOT NULL,
  employee_code VARCHAR(80) UNIQUE,
  role VARCHAR(80),
  phone VARCHAR(40),
  shift VARCHAR(60),
  status VARCHAR(30)
);

INSERT INTO users (full_name, email, password, role)
SELECT 'Store Admin', 'admin@stored.lk', 'admin123', 'ADMIN'
WHERE NOT EXISTS (SELECT 1 FROM users WHERE email='admin@stored.lk');

INSERT INTO users (full_name, email, password, role)
SELECT 'Store Staff', 'staff@stored.lk', 'staff123', 'STAFF'
WHERE NOT EXISTS (SELECT 1 FROM users WHERE email='staff@stored.lk');
