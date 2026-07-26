-- ========================================================
-- V2: Seed Data for E-commerce Database
-- Inserts sample users, categories, products, orders, order_items, payments
-- ========================================================

-- ---- Users ----
INSERT INTO users (username, email, password, first_name, last_name, phone, role, is_active) VALUES
('admin',      'admin@ecommerce.com',    'admin123',   'Admin',   'User',     '+1-555-0100', 'ADMIN',    TRUE),
('john_doe',   'john@example.com',       'pass123',    'John',    'Doe',      '+1-555-0101', 'CUSTOMER', TRUE),
('jane_smith', 'jane@example.com',       'pass123',    'Jane',    'Smith',    '+1-555-0102', 'CUSTOMER', TRUE),
('bob_wilson', 'bob@example.com',        'pass123',    'Bob',     'Wilson',   '+1-555-0103', 'CUSTOMER', TRUE),
('alice_brown','alice@example.com',       'pass123',    'Alice',   'Brown',    '+1-555-0104', 'CUSTOMER', TRUE);

-- ---- Categories (with hierarchy) ----
INSERT INTO categories (id, name, description, parent_id) VALUES
(1, 'Electronics',     'Electronic devices and gadgets',         NULL),
(2, 'Clothing',        'Apparel and fashion',                    NULL),
(3, 'Books',           'Books and publications',                 NULL),
(4, 'Home & Kitchen',  'Home appliances and kitchen essentials', NULL),
(5, 'Sports',          'Sports equipment and fitness gear',      NULL),
(6, 'Accessories',     'Phone cases, cables, and accessories',   NULL),
(7, 'Smartphones',     'Mobile phones and tablets',              1),
(8, 'Laptops',         'Laptops and notebooks',                  1),
(9, 'Audio',           'Headphones, speakers, and earbuds',      1),
(10, 'Men''s Clothing','Men''s apparel',                         2),
(11, 'Women''s Clothing','Women''s apparel',                     2),
(12, 'Fiction',        'Fiction and novels',                     3);

-- ---- Products ----
INSERT INTO products (name, description, price, stock, sku, category_id, image_url, is_active) VALUES
('iPhone 15 Pro',          'Apple iPhone 15 Pro 256GB',                    999.99,  50,  'ELEC-IPH15P',  7,  'https://placehold.co/400x400?text=iPhone+15',       TRUE),
('Samsung Galaxy S24',     'Samsung Galaxy S24 Ultra 512GB',               1199.99, 35,  'ELEC-SGS24U',  7,  'https://placehold.co/400x400?text=Galaxy+S24',      TRUE),
('MacBook Pro 14"',        'Apple MacBook Pro M3 14-inch 16GB RAM',        1999.99, 20,  'ELEC-MBP14',   8,  'https://placehold.co/400x400?text=MacBook+Pro',     TRUE),
('Dell XPS 15',            'Dell XPS 15 Intel i7 32GB RAM',                1599.99, 15,  'ELEC-DXPS15',  8,  'https://placehold.co/400x400?text=Dell+XPS',        TRUE),
('Sony WH-1000XM5',       'Sony Wireless Noise Cancelling Headphones',    349.99,  100, 'ELEC-SXMS5',   9,  'https://placehold.co/400x400?text=Sony+XM5',        TRUE),
('AirPods Pro 2',          'Apple AirPods Pro 2nd Generation',             249.99,  80,  'ELEC-APP2',    9,  'https://placehold.co/400x400?text=AirPods+Pro',     TRUE),
('USB-C Cable 3-Pack',     'Braided USB-C to USB-C 6ft cables',           19.99,   500, 'ACC-USBC3',    6,  'https://placehold.co/400x400?text=USB-C+Cable',     TRUE),
('Phone Case - Clear',     'Crystal clear protective case',                14.99,   300, 'ACC-CLRCS',    6,  'https://placehold.co/400x400?text=Phone+Case',      TRUE),
('Men''s Classic T-Shirt', '100% cotton crew neck t-shirt',                29.99,   200, 'CLO-MCTS',     10, 'https://placehold.co/400x400?text=T-Shirt',         TRUE),
('Men''s Denim Jacket',    'Vintage wash denim jacket',                    89.99,   60,  'CLO-MDJK',     10, 'https://placehold.co/400x400?text=Denim+Jacket',    TRUE),
('Women''s Summer Dress',  'Floral print midi summer dress',               59.99,   120, 'CLO-WSMD',     11, 'https://placehold.co/400x400?text=Summer+Dress',    TRUE),
('Women''s Running Shoes', 'Lightweight breathable running shoes',         79.99,   90,  'CLO-WRSH',     11, 'https://placehold.co/400x400?text=Running+Shoes',   TRUE),
('The Great Gatsby',       'Classic novel by F. Scott Fitzgerald',         12.99,   150, 'BOOK-TGG',     12, 'https://placehold.co/400x400?text=Great+Gatsby',    TRUE),
('1984',                   'Dystopian novel by George Orwell',             11.99,   180, 'BOOK-1984',    12, 'https://placehold.co/400x400?text=1984',            TRUE),
('Instant Pot Duo 7-in-1', 'Multi-functional electric pressure cooker',   89.99,   45,  'HOME-IPD7',    4,  'https://placehold.co/400x400?text=Instant+Pot',     TRUE),
('Coffee Maker Pro',       'Programmable 12-cup drip coffee maker',        69.99,   70,  'HOME-CMP',     4,  'https://placehold.co/400x400?text=Coffee+Maker',    TRUE),
('Yoga Mat Premium',       'Non-slip extra thick yoga mat',                34.99,   110, 'SPT-YGMT',     5,  'https://placehold.co/400x400?text=Yoga+Mat',        TRUE),
('Resistance Bands Set',   'Set of 5 latex resistance bands',             24.99,   150, 'SPT-RBND',     5,  'https://placehold.co/400x400?text=Resistance+Bands',TRUE),
('Wireless Keyboard',      'Bluetooth slim wireless keyboard',            49.99,   85,  'ACC-WKBD',     6,  'https://placehold.co/400x400?text=Keyboard',        TRUE),
('Laptop Stand',           'Adjustable aluminum laptop stand',             39.99,   95,  'ACC-LPST',     6,  'https://placehold.co/400x400?text=Laptop+Stand',    TRUE);

-- ---- Orders ----
INSERT INTO orders (order_number, user_id, total_amount, status, shipping_address) VALUES
('ORD-20240101-001', 2, 1249.98, 'DELIVERED',  '123 Main St, New York, NY 10001'),
('ORD-20240105-002', 3, 349.99,  'DELIVERED',  '456 Oak Ave, Los Angeles, CA 90001'),
('ORD-20240110-003', 4, 139.98,  'SHIPPED',    '789 Pine Rd, Chicago, IL 60601'),
('ORD-20240115-004', 2, 2049.98, 'PROCESSING', '123 Main St, New York, NY 10001'),
('ORD-20240120-005', 5, 94.97,   'PENDING',    '321 Elm Blvd, Houston, TX 77001');

-- ---- Order Items ----
-- Order 1: iPhone 15 + AirPods Pro 2
INSERT INTO order_items (order_id, product_id, quantity, unit_price, subtotal) VALUES
(1, 1, 1, 999.99, 999.99),
(1, 6, 1, 249.99, 249.99);

-- Order 2: Sony Headphones
INSERT INTO order_items (order_id, product_id, quantity, unit_price, subtotal) VALUES
(2, 5, 1, 349.99, 349.99);

-- Order 3: T-Shirt + Denim Jacket
INSERT INTO order_items (order_id, product_id, quantity, unit_price, subtotal) VALUES
(3, 9, 1, 29.99, 29.99),
(3, 10, 1, 89.99, 89.99),
(3, 7, 1, 19.99, 19.99);

-- Order 4: MacBook Pro + Laptop Stand
INSERT INTO order_items (order_id, product_id, quantity, unit_price, subtotal) VALUES
(4, 3, 1, 1999.99, 1999.99),
(4, 20, 1, 39.99, 39.99),
(4, 8, 1, 14.99, 14.99);

-- Order 5: Yoga Mat + Resistance Bands + Book
INSERT INTO order_items (order_id, product_id, quantity, unit_price, subtotal) VALUES
(5, 17, 1, 34.99, 34.99),
(5, 18, 1, 24.99, 24.99),
(5, 13, 1, 12.99, 12.99),
(5, 14, 1, 11.99, 11.99),
(5, 7, 1, 19.99, 19.99);

-- ---- Payments ----
INSERT INTO payments (order_id, payment_method, amount, status, transaction_id) VALUES
(1, 'CREDIT_CARD', 1249.98, 'COMPLETED', 'TXN-20240101-A1B2C3'),
(2, 'UPI',         349.99,  'COMPLETED', 'TXN-20240105-D4E5F6'),
(3, 'DEBIT_CARD',  139.98,  'COMPLETED', 'TXN-20240110-G7H8I9'),
(4, 'CREDIT_CARD', 2049.98, 'COMPLETED', 'TXN-20240115-J0K1L2'),
(5, 'WALLET',      94.97,   'PENDING',   NULL);
