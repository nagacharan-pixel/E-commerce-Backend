-- ========================================================
-- V3: Performance Indexes for E-commerce Database
-- Adds indexes on frequently queried columns
-- ========================================================

-- Users indexes
CREATE INDEX idx_users_email     ON users(email);
CREATE INDEX idx_users_username  ON users(username);
CREATE INDEX idx_users_role      ON users(role);

-- Categories indexes
CREATE INDEX idx_categories_parent ON categories(parent_id);

-- Products indexes
CREATE INDEX idx_products_name       ON products(name);
CREATE INDEX idx_products_category   ON products(category_id);
CREATE INDEX idx_products_sku        ON products(sku);
CREATE INDEX idx_products_price      ON products(price);
CREATE INDEX idx_products_active     ON products(is_active);

-- Orders indexes
CREATE INDEX idx_orders_user         ON orders(user_id);
CREATE INDEX idx_orders_number       ON orders(order_number);
CREATE INDEX idx_orders_status       ON orders(status);
CREATE INDEX idx_orders_created      ON orders(created_at);

-- Order Items indexes
CREATE INDEX idx_order_items_order   ON order_items(order_id);
CREATE INDEX idx_order_items_product ON order_items(product_id);

-- Payments indexes
CREATE INDEX idx_payments_order      ON payments(order_id);
CREATE INDEX idx_payments_txn        ON payments(transaction_id);
CREATE INDEX idx_payments_status     ON payments(status);
