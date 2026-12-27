CREATE DATABASE IF NOT EXISTS shopping_cart;
USE shopping_cart;

CREATE TABLE IF NOT EXISTS users (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  full_name VARCHAR(120) NOT NULL,
  email VARCHAR(190) NOT NULL UNIQUE,
  password_hash VARCHAR(256) NOT NULL,
  role ENUM('CUSTOMER','ADMIN') NOT NULL DEFAULT 'CUSTOMER',
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS products (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  name VARCHAR(160) NOT NULL,
  description TEXT NOT NULL,
  category VARCHAR(100) NOT NULL,
  price DECIMAL(10,2) NOT NULL,
  quantity INT NOT NULL DEFAULT 0,
  image_url VARCHAR(500),
  active BOOLEAN NOT NULL DEFAULT TRUE,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT chk_product_price CHECK (price >= 0),
  CONSTRAINT chk_product_quantity CHECK (quantity >= 0)
);

CREATE TABLE IF NOT EXISTS cart_items (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  user_id BIGINT NOT NULL,
  product_id BIGINT NOT NULL,
  quantity INT NOT NULL,
  UNIQUE KEY unique_cart_item (user_id, product_id),
  FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
  FOREIGN KEY (product_id) REFERENCES products(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS orders (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  user_id BIGINT NOT NULL,
  total DECIMAL(12,2) NOT NULL,
  status ENUM('PLACED','PROCESSING','SHIPPED','DELIVERED','CANCELLED') NOT NULL DEFAULT 'PLACED',
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  payment_method VARCHAR(40) NOT NULL DEFAULT 'SIMULATED',
  payment_status ENUM('PENDING','PAID','CANCELLED') NOT NULL DEFAULT 'PENDING',
  stripe_session_id VARCHAR(255),
  payment_reference VARCHAR(255),
  UNIQUE KEY uq_orders_stripe_session_id (stripe_session_id),
  FOREIGN KEY (user_id) REFERENCES users(id)
);

CREATE TABLE IF NOT EXISTS order_items (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  order_id BIGINT NOT NULL,
  product_id BIGINT,
  product_name VARCHAR(160) NOT NULL,
  quantity INT NOT NULL,
  unit_price DECIMAL(10,2) NOT NULL,
  CONSTRAINT fk_item_order FOREIGN KEY (order_id) REFERENCES orders(id) ON DELETE CASCADE,
  CONSTRAINT fk_order_items_product_set_null FOREIGN KEY (product_id) REFERENCES products(id) ON DELETE SET NULL
);

CREATE TABLE IF NOT EXISTS payments (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  order_id BIGINT NOT NULL UNIQUE,
  payment_reference VARCHAR(80) NOT NULL UNIQUE,
  card_last_four CHAR(4) NOT NULL,
  cardholder_name VARCHAR(100),
  status ENUM('SIMULATED_SUCCESS') NOT NULL DEFAULT 'SIMULATED_SUCCESS',
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_payment_order FOREIGN KEY (order_id) REFERENCES orders(id)
);

SET @add_cardholder_name = IF(
  (SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS
   WHERE TABLE_SCHEMA = DATABASE()
     AND TABLE_NAME = 'payments'
     AND COLUMN_NAME = 'cardholder_name') = 0,
  'ALTER TABLE payments ADD COLUMN cardholder_name VARCHAR(100) NULL',
  'SELECT 1'
);
PREPARE add_cardholder_name_statement FROM @add_cardholder_name;
EXECUTE add_cardholder_name_statement;
DEALLOCATE PREPARE add_cardholder_name_statement;

INSERT INTO users (full_name, email, password_hash, role)
SELECT 'System Admin', 'admin@shop.com',
       '240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a9', 'ADMIN'
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM users WHERE email = 'admin@shop.com');

INSERT INTO products (name, description, category, price, quantity, image_url)
SELECT 'Wireless Headphones', 'Bluetooth over-ear headphones', 'Electronics', 2499.00, 25, NULL
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM products WHERE name = 'Wireless Headphones');

INSERT INTO products (name, description, category, price, quantity, image_url)
SELECT 'Smart Watch', 'Fitness and notification smartwatch', 'Electronics', 3999.00, 18, NULL
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM products WHERE name = 'Smart Watch');

INSERT INTO products (name, description, category, price, quantity, image_url)
SELECT 'Laptop Backpack', 'Water-resistant everyday backpack', 'Accessories', 1299.00, 40, NULL
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM products WHERE name = 'Laptop Backpack');

INSERT INTO products (name, description, category, price, quantity, image_url)
SELECT 'Running Shoes', 'Lightweight running footwear', 'Sports', 2999.00, 30, NULL
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM products WHERE name = 'Running Shoes');
