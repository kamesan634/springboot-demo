-- =====================================================
-- V5: 建立庫存模組資料表
-- =====================================================

-- 庫存表
CREATE TABLE inventory (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    product_id BIGINT NOT NULL COMMENT '商品ID',
    store_id BIGINT NOT NULL COMMENT '門市/倉庫ID',
    quantity INT NOT NULL DEFAULT 0 COMMENT '庫存數量',
    reserved_qty INT NOT NULL DEFAULT 0 COMMENT '預留數量',
    available_qty INT GENERATED ALWAYS AS (quantity - reserved_qty) STORED COMMENT '可用數量',
    avg_cost DECIMAL(12,2) NOT NULL DEFAULT 0 COMMENT '平均成本',
    last_in_date DATE COMMENT '最後進貨日期',
    last_out_date DATE COMMENT '最後出貨日期',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    created_by VARCHAR(50),
    updated_by VARCHAR(50),
    CONSTRAINT fk_inventory_product FOREIGN KEY (product_id) REFERENCES products(id),
    CONSTRAINT fk_inventory_store FOREIGN KEY (store_id) REFERENCES stores(id),
    CONSTRAINT uk_inventory_product_store UNIQUE (product_id, store_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='庫存';

-- 庫存異動表
CREATE TABLE inventory_movements (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    product_id BIGINT NOT NULL COMMENT '商品ID',
    store_id BIGINT NOT NULL COMMENT '門市/倉庫ID',
    type VARCHAR(30) NOT NULL COMMENT '異動類型: IN, OUT, ADJUST, TRANSFER_IN, TRANSFER_OUT',
    quantity INT NOT NULL COMMENT '異動數量',
    before_qty INT NOT NULL COMMENT '異動前數量',
    after_qty INT NOT NULL COMMENT '異動後數量',
    cost DECIMAL(12,2) COMMENT '成本',
    reference_type VARCHAR(50) COMMENT '來源類型',
    reference_id BIGINT COMMENT '來源ID',
    reference_no VARCHAR(50) COMMENT '來源單號',
    note VARCHAR(500) COMMENT '備註',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by VARCHAR(50),
    CONSTRAINT fk_movement_product FOREIGN KEY (product_id) REFERENCES products(id),
    CONSTRAINT fk_movement_store FOREIGN KEY (store_id) REFERENCES stores(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='庫存異動';

-- 建立索引
CREATE INDEX idx_inventory_product ON inventory(product_id);
CREATE INDEX idx_inventory_store ON inventory(store_id);
CREATE INDEX idx_movements_product ON inventory_movements(product_id);
CREATE INDEX idx_movements_store ON inventory_movements(store_id);
CREATE INDEX idx_movements_created ON inventory_movements(created_at);
CREATE INDEX idx_movements_reference ON inventory_movements(reference_type, reference_id);
