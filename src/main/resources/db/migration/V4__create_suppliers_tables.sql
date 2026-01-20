-- =====================================================
-- V4: 建立供應商模組資料表
-- =====================================================

-- 供應商表
CREATE TABLE suppliers (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    code VARCHAR(20) NOT NULL UNIQUE COMMENT '供應商代碼',
    name VARCHAR(100) NOT NULL COMMENT '供應商名稱',
    short_name VARCHAR(50) COMMENT '簡稱',
    contact_person VARCHAR(50) COMMENT '聯絡人',
    phone VARCHAR(20) COMMENT '電話',
    fax VARCHAR(20) COMMENT '傳真',
    email VARCHAR(100) COMMENT 'Email',
    address VARCHAR(500) COMMENT '地址',
    tax_id VARCHAR(20) COMMENT '統一編號',
    payment_terms INT DEFAULT 30 COMMENT '付款天數',
    bank_name VARCHAR(100) COMMENT '銀行名稱',
    bank_account VARCHAR(50) COMMENT '銀行帳號',
    note TEXT COMMENT '備註',
    is_active BOOLEAN NOT NULL DEFAULT TRUE COMMENT '是否啟用',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    created_by VARCHAR(50),
    updated_by VARCHAR(50)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='供應商';

-- 供應商價格表
CREATE TABLE supplier_prices (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    supplier_id BIGINT NOT NULL COMMENT '供應商ID',
    product_id BIGINT NOT NULL COMMENT '商品ID',
    cost_price DECIMAL(12,2) NOT NULL COMMENT '進貨價格',
    min_order_qty INT DEFAULT 1 COMMENT '最小訂購量',
    lead_time INT DEFAULT 1 COMMENT '前置天數',
    is_preferred BOOLEAN NOT NULL DEFAULT FALSE COMMENT '是否為主要供應商',
    effective_date DATE COMMENT '生效日期',
    expiry_date DATE COMMENT '失效日期',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    created_by VARCHAR(50),
    updated_by VARCHAR(50),
    CONSTRAINT fk_supplier_price_supplier FOREIGN KEY (supplier_id) REFERENCES suppliers(id),
    CONSTRAINT fk_supplier_price_product FOREIGN KEY (product_id) REFERENCES products(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='供應商價格';

-- 建立索引
CREATE INDEX idx_suppliers_code ON suppliers(code);
CREATE INDEX idx_suppliers_name ON suppliers(name);
CREATE INDEX idx_supplier_prices_supplier ON supplier_prices(supplier_id);
CREATE INDEX idx_supplier_prices_product ON supplier_prices(product_id);
