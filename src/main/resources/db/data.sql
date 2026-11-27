-- ============================================
-- ТЕСТОВЫЕ ДАННЫЕ: CLOTHING STORE
-- ============================================

-- Бренды (15 штук)
INSERT IGNORE INTO brands (name) VALUES
('Nike'), ('Adidas'), ('Zara'), ('H&M'), ('Gucci'),
('Puma'), ('Reebok'), ('Uniqlo'), ('Mango'), ('Bershka'),
('Tommy Hilfiger'), ('Levi''s'), ('Calvin Klein'),
('New Balance'), ('Converse');

-- Товары (70 штук, равномерное распределение)
INSERT IGNORE INTO items (brand_id, name, category, size, color, price, quantity, status) VALUES
-- Nike (5)
(1, 'Nike Air Max 90', 'SHOES', '42', 'White', 12999.99, 15, 'IN_STOCK'),
(1, 'Nike T-Shirt Sport', 'CLOTHES', 'M', 'Black', 2499.50, 30, 'IN_STOCK'),
(1, 'Nike Running Shorts', 'CLOTHES', 'M', 'Black', 2999.99, 25, 'IN_STOCK'),
(1, 'Nike Sneakers Low', 'SHOES', '40', 'Red', 9999.00, 12, 'IN_STOCK'),
(1, 'Nike Cap Classic', 'CLOTHES', 'S', 'Blue', 1499.50, 40, 'IN_STOCK'),

-- Adidas (5)
(2, 'Adidas Ultraboost', 'SHOES', '43', 'Blue', 14500.00, 8, 'IN_STOCK'),
(2, 'Adidas Hoodie', 'CLOTHES', 'L', 'Gray', 4999.99, 20, 'IN_STOCK'),
(2, 'Adidas Track Pants', 'CLOTHES', 'M', 'Black', 3499.00, 18, 'IN_STOCK'),
(2, 'Adidas Stan Smith', 'SHOES', '42', 'White', 8999.99, 14, 'IN_STOCK'),
(2, 'Adidas Backpack', 'CLOTHES', 'L', 'Blue', 4599.00, 22, 'IN_STOCK'),

-- Zara (5)
(3, 'Zara Dress Summer', 'CLOTHES', 'S', 'Red', 3999.00, 12, 'IN_STOCK'),
(3, 'Zara Jeans Slim', 'CLOTHES', '32', 'Blue', 2999.99, 25, 'IN_STOCK'),
(3, 'Zara Blazer Formal', 'CLOTHES', 'M', 'Gray', 7999.00, 8, 'IN_STOCK'),
(3, 'Zara Ankle Boots', 'SHOES', '38', 'Black', 11999.00, 6, 'IN_STOCK'),
(3, 'Zara Silk Shirt', 'CLOTHES', 'S', 'White', 4299.99, 15, 'IN_STOCK'),

-- H&M (5)
(4, 'H&M Basic T-Shirt', 'CLOTHES', 'M', 'White', 799.99, 50, 'IN_STOCK'),
(4, 'H&M Cotton Dress', 'CLOTHES', 'S', 'Red', 1999.00, 35, 'IN_STOCK'),
(4, 'H&M Denim Jacket', 'CLOTHES', 'M', 'Blue', 3999.99, 20, 'IN_STOCK'),
(4, 'H&M Sneakers Basic', 'SHOES', '41', 'White', 2499.50, 28, 'IN_STOCK'),
(4, 'H&M Wool Scarf', 'CLOTHES', 'L', 'Gray', 899.99, 45, 'IN_STOCK'),

-- Gucci (5)
(5, 'Gucci Leather Belt', 'CLOTHES', '95', 'Black', 25000.00, 5, 'IN_STOCK'),
(5, 'Gucci Sunglasses', 'CLOTHES', 'M', 'Black', 18999.00, 3, 'IN_STOCK'),
(5, 'Gucci Loafers', 'SHOES', '43', 'Black', 32000.00, 4, 'IN_STOCK'),
(5, 'Gucci Silk Tie', 'CLOTHES', 'S', 'Red', 8500.00, 7, 'IN_STOCK'),
(5, 'Gucci Wallet', 'CLOTHES', 'M', 'Blue', 15999.00, 6, 'IN_STOCK'),

-- Puma (5)
(6, 'Puma RS-X Shoes', 'SHOES', '41', 'Multicolor', 8999.99, 10, 'IN_STOCK'),
(6, 'Puma Sport T-Shirt', 'CLOTHES', 'M', 'White', 1999.99, 30, 'IN_STOCK'),
(6, 'Puma Suede Classic', 'SHOES', '42', 'Blue', 7499.00, 11, 'IN_STOCK'),
(6, 'Puma Gym Bag', 'CLOTHES', 'L', 'Black', 2999.50, 16, 'IN_STOCK'),
(6, 'Puma Running Socks', 'CLOTHES', 'M', 'White', 599.99, 60, 'IN_STOCK'),

-- Reebok (5)
(7, 'Reebok Classic', 'SHOES', '40', 'White', 7499.50, 18, 'IN_STOCK'),
(7, 'Reebok Crossfit Shoes', 'SHOES', '41', 'Black', 8999.00, 9, 'IN_STOCK'),
(7, 'Reebok Training Shorts', 'CLOTHES', 'M', 'Gray', 2299.00, 24, 'IN_STOCK'),
(7, 'Reebok Club C 85', 'SHOES', '40', 'White', 6999.99, 13, 'IN_STOCK'),
(7, 'Reebok Sports Bra', 'CLOTHES', 'S', 'Red', 1799.50, 20, 'IN_STOCK'),

-- Tommy Hilfiger (5)
(11, 'Tommy Polo Shirt', 'CLOTHES', 'M', 'Blue', 4999.00, 18, 'IN_STOCK'),
(11, 'Tommy Chino Pants', 'CLOTHES', '32', 'Gray', 5499.99, 14, 'IN_STOCK'),
(11, 'Tommy Deck Shoes', 'SHOES', '42', 'White', 7999.00, 10, 'IN_STOCK'),
(11, 'Tommy Cotton Sweater', 'CLOTHES', 'L', 'Red', 6299.00, 12, 'IN_STOCK'),
(11, 'Tommy Canvas Belt', 'CLOTHES', '95', 'Blue', 2499.50, 25, 'IN_STOCK'),

-- Levi's (5)
(12, 'Levi''s 501 Original', 'CLOTHES', '32', 'Blue', 6999.00, 22, 'IN_STOCK'),
(12, 'Levi''s Trucker Jacket', 'CLOTHES', 'M', 'Blue', 8999.99, 10, 'IN_STOCK'),
(12, 'Levi''s Sneakers', 'SHOES', '41', 'White', 5499.00, 15, 'IN_STOCK'),
(12, 'Levi''s Denim Shirt', 'CLOTHES', 'L', 'Blue', 4799.50, 18, 'IN_STOCK'),
(12, 'Levi''s Leather Belt', 'CLOTHES', '95', 'Black', 3999.00, 20, 'IN_STOCK'),

-- Calvin Klein (5)
(13, 'CK Underwear Set', 'CLOTHES', 'M', 'Black', 2999.00, 30, 'IN_STOCK'),
(13, 'CK Slim Fit Shirt', 'CLOTHES', 'M', 'White', 5499.99, 16, 'IN_STOCK'),
(13, 'CK Dress Shoes', 'SHOES', '43', 'Black', 12999.00, 7, 'IN_STOCK'),
(13, 'CK Wool Coat', 'CLOTHES', 'L', 'Gray', 15999.00, 5, 'IN_STOCK'),
(13, 'CK Silk Pocket Square', 'CLOTHES', 'S', 'Red', 1999.50, 25, 'IN_STOCK'),

-- New Balance (5)
(14, 'NB 574 Classic', 'SHOES', '42', 'Gray', 9499.00, 12, 'IN_STOCK'),
(14, 'NB 990 Premium', 'SHOES', '43', 'Blue', 14999.99, 8, 'IN_STOCK'),
(14, 'NB Sport Shorts', 'CLOTHES', 'M', 'Black', 2799.00, 28, 'IN_STOCK'),
(14, 'NB Running Tee', 'CLOTHES', 'L', 'White', 2199.50, 32, 'IN_STOCK'),
(14, 'NB Cap Logo', 'CLOTHES', 'S', 'Red', 1599.00, 40, 'IN_STOCK'),

-- Converse (5)
(15, 'Converse Chuck Taylor', 'SHOES', '40', 'Black', 5999.00, 20, 'IN_STOCK'),
(15, 'Converse One Star', 'SHOES', '41', 'White', 6499.99, 15, 'IN_STOCK'),
(15, 'Converse High Top', 'SHOES', '42', 'Red', 6999.00, 12, 'IN_STOCK'),
(15, 'Converse Canvas Bag', 'CLOTHES', 'M', 'Blue', 1999.50, 25, 'IN_STOCK'),
(15, 'Converse Crew Socks', 'CLOTHES', 'M', 'White', 499.99, 50, 'IN_STOCK');