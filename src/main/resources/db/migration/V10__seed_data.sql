-- =====================================================
-- V10: 初始種子資料
-- =====================================================

-- 角色資料
INSERT INTO roles (code, name, description, permissions, is_active, created_by) VALUES
('ADMIN', '系統管理員', '擁有系統所有權限', '*', TRUE, 'system'),
('MANAGER', '門市店長', '門市管理權限', 'products:*,customers:*,orders:*,inventory:read,reports:*', TRUE, 'system'),
('CASHIER', '收銀員', '收銀台操作權限', 'products:read,customers:read,orders:create,orders:read', TRUE, 'system'),
('WAREHOUSE', '倉管人員', '倉庫管理權限', 'products:read,inventory:*,purchasing:*', TRUE, 'system'),
('VIEWER', '檢視者', '僅檢視權限', '*:read', TRUE, 'system');

-- 門市/倉庫資料
INSERT INTO stores (code, name, type, address, phone, is_active, created_by) VALUES
('HQ', '總公司', 'HEADQUARTERS', '台北市信義區信義路五段7號', '02-1234-5678', TRUE, 'system'),
('S001', '台北門市', 'STORE', '台北市中正區忠孝東路一段1號', '02-2222-1111', TRUE, 'system'),
('S002', '新竹門市', 'STORE', '新竹市東區光復路二段101號', '03-5555-1111', TRUE, 'system'),
('S003', '台中門市', 'STORE', '台中市西屯區台灣大道三段99號', '04-2222-1111', TRUE, 'system'),
('W001', '北區物流中心', 'WAREHOUSE', '桃園市龜山區文化一路55號', '03-3333-1111', TRUE, 'system'),
('W002', '南區物流中心', 'WAREHOUSE', '高雄市前鎮區中山二路2號', '07-7777-1111', TRUE, 'system');

-- 使用者資料 (密碼: password123，使用 BCrypt 加密)
INSERT INTO users (username, password, name, email, phone, role_id, store_id, is_active, created_by) VALUES
('admin', '$2a$10$sygGJ7qYEJB7yEHUzPYI7ejOI67wgw8b3b5jyestZgMzEd8KbPlJy', '系統管理員', 'admin@erp.local', '0912-345-678', 1, 1, TRUE, 'system'),
('manager01', '$2a$10$sygGJ7qYEJB7yEHUzPYI7ejOI67wgw8b3b5jyestZgMzEd8KbPlJy', '王小明', 'manager01@erp.local', '0922-111-111', 2, 2, TRUE, 'system'),
('cashier01', '$2a$10$sygGJ7qYEJB7yEHUzPYI7ejOI67wgw8b3b5jyestZgMzEd8KbPlJy', '林小華', 'cashier01@erp.local', '0933-111-111', 3, 2, TRUE, 'system'),
('cashier02', '$2a$10$sygGJ7qYEJB7yEHUzPYI7ejOI67wgw8b3b5jyestZgMzEd8KbPlJy', '陳小美', 'cashier02@erp.local', '0933-222-222', 3, 3, TRUE, 'system'),
('warehouse01', '$2a$10$sygGJ7qYEJB7yEHUzPYI7ejOI67wgw8b3b5jyestZgMzEd8KbPlJy', '張大倉', 'warehouse01@erp.local', '0944-111-111', 4, 5, TRUE, 'system');

-- 計量單位資料
INSERT INTO units (code, name, is_active, created_by) VALUES
('PCS', '個', TRUE, 'system'),
('BOX', '盒', TRUE, 'system'),
('PKG', '包', TRUE, 'system'),
('BTL', '瓶', TRUE, 'system'),
('CAN', '罐', TRUE, 'system'),
('SET', '組', TRUE, 'system'),
('KG', '公斤', TRUE, 'system');

-- 稅別資料
INSERT INTO tax_types (code, name, rate, is_active, created_by) VALUES
('TAX5', '應稅5%', 5.00, TRUE, 'system'),
('TAX0', '零稅率', 0.00, TRUE, 'system'),
('EXEMPT', '免稅', 0.00, TRUE, 'system');

-- 商品分類資料
INSERT INTO categories (code, name, parent_id, level, sort_order, is_active, created_by) VALUES
('3C', '3C電子', NULL, 1, 1, TRUE, 'system'),
('PHONE', '手機配件', 1, 2, 1, TRUE, 'system'),
('COMPUTER', '電腦周邊', 1, 2, 2, TRUE, 'system'),
('FOOD', '食品', NULL, 1, 2, TRUE, 'system'),
('SNACK', '零食', 4, 2, 1, TRUE, 'system'),
('DRINK', '飲料', 4, 2, 2, TRUE, 'system'),
('DAILY', '日用品', NULL, 1, 3, TRUE, 'system'),
('CLEAN', '清潔用品', 7, 2, 1, TRUE, 'system');

-- 商品資料
INSERT INTO products (sku, name, description, category_id, unit_id, tax_type_id, cost_price, selling_price, member_price, min_stock, is_active, created_by) VALUES
('SKU001', 'USB-C 快充線 1M', 'Type-C to Type-C 快速充電線', 2, 1, 1, 50.00, 199.00, 179.00, 10, TRUE, 'system'),
('SKU002', '無線藍牙耳機', '藍牙5.0 真無線耳機', 2, 1, 1, 300.00, 899.00, 799.00, 5, TRUE, 'system'),
('SKU003', '無線滑鼠', '2.4G 無線光學滑鼠', 3, 1, 1, 120.00, 399.00, 359.00, 8, TRUE, 'system'),
('SKU004', '洋芋片 經典原味', '經典原味洋芋片 180g', 5, 2, 1, 25.00, 45.00, 42.00, 20, TRUE, 'system'),
('SKU005', '巧克力餅乾', '巧克力夾心餅乾 200g', 5, 2, 1, 30.00, 55.00, 50.00, 20, TRUE, 'system'),
('SKU006', '礦泉水 600ml', '天然礦泉水', 6, 4, 1, 5.00, 20.00, 18.00, 50, TRUE, 'system'),
('SKU007', '綠茶 500ml', '無糖綠茶', 6, 4, 1, 10.00, 25.00, 23.00, 50, TRUE, 'system'),
('SKU008', '咖啡 罐裝', '即飲黑咖啡 250ml', 6, 5, 1, 15.00, 35.00, 32.00, 30, TRUE, 'system'),
('SKU009', '洗碗精', '天然檸檬洗碗精 1000ml', 8, 4, 1, 35.00, 89.00, 79.00, 15, TRUE, 'system'),
('SKU010', '衛生紙', '抽取式衛生紙 100抽x10包', 8, 3, 1, 80.00, 169.00, 149.00, 10, TRUE, 'system');

-- 商品條碼
INSERT INTO product_barcodes (product_id, barcode, is_primary) VALUES
(1, '4710001000001', TRUE),
(2, '4710001000002', TRUE),
(3, '4710001000003', TRUE),
(4, '4710001000004', TRUE),
(5, '4710001000005', TRUE),
(6, '4710001000006', TRUE),
(7, '4710001000007', TRUE),
(8, '4710001000008', TRUE),
(9, '4710001000009', TRUE),
(10, '4710001000010', TRUE);

-- 會員等級資料
INSERT INTO customer_levels (code, name, discount_rate, points_rate, min_points, benefits, is_active, created_by) VALUES
('NORMAL', '一般會員', 100.00, 1.00, 0, '基本會員權益', TRUE, 'system'),
('SILVER', '銀卡會員', 95.00, 1.20, 1000, '享有95折優惠，積分1.2倍', TRUE, 'system'),
('GOLD', '金卡會員', 90.00, 1.50, 5000, '享有9折優惠，積分1.5倍', TRUE, 'system'),
('VIP', 'VIP會員', 85.00, 2.00, 20000, '享有85折優惠，積分2倍，專屬客服', TRUE, 'system');

-- 客戶/會員資料
INSERT INTO customers (member_no, name, phone, email, gender, birthday, level_id, points, total_points, total_consumption, is_active, created_by) VALUES
('M00001', '陳大明', '0911-111-111', 'chen@email.com', 'MALE', '1985-05-15', 3, 3500, 8500, 35000.00, TRUE, 'system'),
('M00002', '林小玲', '0922-222-222', 'lin@email.com', 'FEMALE', '1990-08-20', 2, 1200, 2200, 12000.00, TRUE, 'system'),
('M00003', '王大雄', '0933-333-333', 'wang@email.com', 'MALE', '1988-03-10', 1, 500, 500, 3000.00, TRUE, 'system'),
('M00004', '張美美', '0944-444-444', 'chang@email.com', 'FEMALE', '1995-12-25', 4, 25000, 45000, 180000.00, TRUE, 'system'),
('M00005', '李小龍', '0955-555-555', 'lee@email.com', 'MALE', '1992-07-07', 1, 200, 200, 1500.00, TRUE, 'system');

-- 供應商資料
INSERT INTO suppliers (code, name, short_name, contact_person, phone, email, address, tax_id, payment_terms, is_active, created_by) VALUES
('SUP001', '大同電子股份有限公司', '大同電子', '王經理', '02-2551-1234', 'contact@tatung.com', '台北市中山區中山北路三段22號', '12345678', 30, TRUE, 'system'),
('SUP002', '統一食品股份有限公司', '統一食品', '李主任', '06-2533-5678', 'contact@uni-food.com', '台南市永康區中正路301號', '23456789', 45, TRUE, 'system'),
('SUP003', '日用品批發商', '日用批發', '陳老闆', '04-2222-3333', 'daily@supplier.com', '台中市西區民生路100號', '34567890', 30, TRUE, 'system'),
('SUP004', '進口3C批發', '3C批發', '林經理', '02-2777-8888', '3c@supplier.com', '台北市內湖區瑞光路76巷8號', '45678901', 60, TRUE, 'system');

-- 庫存資料
INSERT INTO inventory (product_id, store_id, quantity, reserved_qty, avg_cost, last_in_date, created_by) VALUES
(1, 2, 50, 0, 50.00, '2024-01-15', 'system'),
(2, 2, 20, 0, 300.00, '2024-01-10', 'system'),
(3, 2, 30, 0, 120.00, '2024-01-12', 'system'),
(4, 2, 100, 0, 25.00, '2024-01-18', 'system'),
(5, 2, 80, 0, 30.00, '2024-01-18', 'system'),
(6, 2, 200, 0, 5.00, '2024-01-20', 'system'),
(7, 2, 150, 0, 10.00, '2024-01-20', 'system'),
(8, 2, 100, 0, 15.00, '2024-01-19', 'system'),
(9, 2, 40, 0, 35.00, '2024-01-16', 'system'),
(10, 2, 60, 0, 80.00, '2024-01-17', 'system');

-- 促銷活動資料
INSERT INTO promotions (code, name, type, discount_type, discount_value, min_purchase, start_date, end_date, description, is_active, created_by) VALUES
('PROMO001', '新年特惠', 'DISCOUNT', 'PERCENTAGE', 10.00, 500.00, '2024-01-01 00:00:00', '2024-02-28 23:59:59', '消費滿500元享9折優惠', TRUE, 'system'),
('PROMO002', '3C商品促銷', 'DISCOUNT', 'FIXED', 100.00, 1000.00, '2024-01-15 00:00:00', '2024-03-31 23:59:59', '3C商品滿1000元折100元', TRUE, 'system'),
('PROMO003', '會員日加碼', 'DISCOUNT', 'PERCENTAGE', 15.00, 300.00, '2024-01-20 00:00:00', '2024-01-20 23:59:59', '會員日消費滿300元享85折', TRUE, 'system');

-- 優惠券資料
INSERT INTO coupons (code, name, type, value, min_purchase, max_discount, total_qty, used_qty, start_date, end_date, description, is_active, created_by) VALUES
('WELCOME100', '新會員優惠券', 'FIXED', 100.00, 500.00, NULL, 1000, 50, '2024-01-01 00:00:00', '2024-12-31 23:59:59', '新會員專屬，消費滿500折100', TRUE, 'system'),
('SALE20', '促銷8折券', 'PERCENTAGE', 20.00, 1000.00, 500.00, 500, 30, '2024-01-15 00:00:00', '2024-06-30 23:59:59', '消費滿1000享8折，最高折500', TRUE, 'system'),
('VIP50', 'VIP專屬券', 'FIXED', 50.00, 200.00, NULL, NULL, 10, '2024-01-01 00:00:00', '2024-12-31 23:59:59', 'VIP會員專屬，消費滿200折50', TRUE, 'system');

-- 訂單資料
INSERT INTO orders (order_no, store_id, customer_id, status, subtotal, discount_amount, tax_amount, total_amount, paid_amount, points_earned, order_date, created_by) VALUES
('ORD20240120001', 2, 1, 'COMPLETED', 1200.00, 120.00, 54.00, 1134.00, 1134.00, 113, '2024-01-20 10:30:00', 'cashier01'),
('ORD20240120002', 2, 2, 'COMPLETED', 500.00, 0.00, 25.00, 525.00, 525.00, 52, '2024-01-20 11:15:00', 'cashier01'),
('ORD20240120003', 3, 3, 'COMPLETED', 800.00, 80.00, 36.00, 756.00, 756.00, 75, '2024-01-20 14:20:00', 'cashier02'),
('ORD20240121001', 2, 4, 'PENDING', 2500.00, 250.00, 112.50, 2362.50, 0.00, 0, '2024-01-21 09:00:00', 'cashier01'),
('ORD20240121002', 3, NULL, 'CANCELLED', 300.00, 0.00, 15.00, 315.00, 0.00, 0, '2024-01-21 10:30:00', 'cashier02');

-- 訂單明細資料
INSERT INTO order_items (order_id, product_id, quantity, unit_price, discount_amount, subtotal, cost_price) VALUES
(1, 1, 2, 199.00, 19.90, 378.10, 50.00),
(1, 2, 1, 899.00, 89.90, 809.10, 300.00),
(2, 6, 10, 20.00, 0.00, 200.00, 5.00),
(2, 7, 12, 25.00, 0.00, 300.00, 10.00),
(3, 3, 2, 399.00, 39.90, 758.10, 120.00),
(4, 2, 2, 899.00, 89.90, 1708.10, 300.00),
(4, 1, 4, 199.00, 39.80, 756.20, 50.00),
(5, 4, 5, 45.00, 0.00, 225.00, 25.00),
(5, 5, 3, 55.00, 0.00, 165.00, 30.00);

-- 付款記錄
INSERT INTO payments (order_id, method, amount, reference_no, status, paid_at) VALUES
(1, 'CREDIT_CARD', 1134.00, 'CC20240120001', 'COMPLETED', '2024-01-20 10:32:00'),
(2, 'CASH', 525.00, NULL, 'COMPLETED', '2024-01-20 11:16:00'),
(3, 'MOBILE_PAY', 756.00, 'MP20240120001', 'COMPLETED', '2024-01-20 14:22:00');
