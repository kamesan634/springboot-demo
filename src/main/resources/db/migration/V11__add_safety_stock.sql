-- =====================================================
-- V11: 新增安全庫存欄位
-- =====================================================

-- 新增 safety_stock 欄位到 inventory 表
ALTER TABLE inventory
ADD COLUMN safety_stock INT NOT NULL DEFAULT 0 COMMENT '安全庫存' AFTER reserved_qty;

-- 更新現有庫存記錄，設定安全庫存為商品的最低庫存
UPDATE inventory i
JOIN products p ON i.product_id = p.id
SET i.safety_stock = p.min_stock;
