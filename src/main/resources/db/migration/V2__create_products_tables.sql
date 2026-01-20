-- =====================================================
-- V2: 建立商品模組資料表
-- =====================================================

-- 商品分類表
CREATE TABLE categories (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    code VARCHAR(20) NOT NULL UNIQUE COMMENT '分類代碼',
    name VARCHAR(100) NOT NULL COMMENT '分類名稱',
    parent_id BIGINT COMMENT '父分類ID',
    level INT NOT NULL DEFAULT 1 COMMENT '層級',
    sort_order INT NOT NULL DEFAULT 0 COMMENT '排序',
    is_active BOOLEAN NOT NULL DEFAULT TRUE COMMENT '是否啟用',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    created_by VARCHAR(50),
    updated_by VARCHAR(50),
    CONSTRAINT fk_category_parent FOREIGN KEY (parent_id) REFERENCES categories(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='商品分類';

-- 計量單位表
CREATE TABLE units (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    code VARCHAR(20) NOT NULL UNIQUE COMMENT '單位代碼',
    name VARCHAR(50) NOT NULL COMMENT '單位名稱',
    is_active BOOLEAN NOT NULL DEFAULT TRUE COMMENT '是否啟用',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    created_by VARCHAR(50),
    updated_by VARCHAR(50)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='計量單位';

-- 稅別表
CREATE TABLE tax_types (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    code VARCHAR(20) NOT NULL UNIQUE COMMENT '稅別代碼',
    name VARCHAR(50) NOT NULL COMMENT '稅別名稱',
    rate DECIMAL(5,2) NOT NULL DEFAULT 0 COMMENT '稅率(%)',
    is_active BOOLEAN NOT NULL DEFAULT TRUE COMMENT '是否啟用',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    created_by VARCHAR(50),
    updated_by VARCHAR(50)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='稅別';

-- 商品表
CREATE TABLE products (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    sku VARCHAR(50) NOT NULL UNIQUE COMMENT '商品編號',
    name VARCHAR(200) NOT NULL COMMENT '商品名稱',
    description TEXT COMMENT '商品說明',
    category_id BIGINT COMMENT '分類ID',
    unit_id BIGINT COMMENT '單位ID',
    tax_type_id BIGINT COMMENT '稅別ID',
    cost_price DECIMAL(12,2) NOT NULL DEFAULT 0 COMMENT '成本價',
    selling_price DECIMAL(12,2) NOT NULL DEFAULT 0 COMMENT '售價',
    member_price DECIMAL(12,2) COMMENT '會員價',
    min_stock INT NOT NULL DEFAULT 0 COMMENT '最低庫存',
    max_stock INT COMMENT '最高庫存',
    is_active BOOLEAN NOT NULL DEFAULT TRUE COMMENT '是否啟用',
    is_sellable BOOLEAN NOT NULL DEFAULT TRUE COMMENT '是否可銷售',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    created_by VARCHAR(50),
    updated_by VARCHAR(50),
    CONSTRAINT fk_product_category FOREIGN KEY (category_id) REFERENCES categories(id),
    CONSTRAINT fk_product_unit FOREIGN KEY (unit_id) REFERENCES units(id),
    CONSTRAINT fk_product_tax_type FOREIGN KEY (tax_type_id) REFERENCES tax_types(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='商品';

-- 商品條碼表
CREATE TABLE product_barcodes (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    product_id BIGINT NOT NULL COMMENT '商品ID',
    barcode VARCHAR(50) NOT NULL UNIQUE COMMENT '條碼',
    is_primary BOOLEAN NOT NULL DEFAULT FALSE COMMENT '是否為主要條碼',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_barcode_product FOREIGN KEY (product_id) REFERENCES products(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='商品條碼';

-- 建立索引
CREATE INDEX idx_products_sku ON products(sku);
CREATE INDEX idx_products_name ON products(name);
CREATE INDEX idx_products_category ON products(category_id);
CREATE INDEX idx_categories_parent ON categories(parent_id);
CREATE INDEX idx_barcodes_barcode ON product_barcodes(barcode);
CREATE INDEX idx_barcodes_product ON product_barcodes(product_id);
