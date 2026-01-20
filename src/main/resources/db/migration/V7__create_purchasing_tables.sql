-- =====================================================
-- V7: 建立採購模組資料表
-- =====================================================

-- 採購單表
CREATE TABLE purchase_orders (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    po_no VARCHAR(30) NOT NULL UNIQUE COMMENT '採購單號',
    supplier_id BIGINT NOT NULL COMMENT '供應商ID',
    store_id BIGINT NOT NULL COMMENT '收貨門市/倉庫ID',
    status VARCHAR(20) NOT NULL DEFAULT 'DRAFT' COMMENT '狀態: DRAFT, SUBMITTED, APPROVED, RECEIVING, COMPLETED, CANCELLED',
    order_date DATE NOT NULL COMMENT '採購日期',
    expected_date DATE COMMENT '預計到貨日',
    subtotal DECIMAL(12,2) NOT NULL DEFAULT 0 COMMENT '小計',
    tax_amount DECIMAL(12,2) NOT NULL DEFAULT 0 COMMENT '稅額',
    total_amount DECIMAL(12,2) NOT NULL DEFAULT 0 COMMENT '總金額',
    received_amount DECIMAL(12,2) NOT NULL DEFAULT 0 COMMENT '已收貨金額',
    note TEXT COMMENT '備註',
    approved_by VARCHAR(50) COMMENT '核准人',
    approved_at DATETIME COMMENT '核准時間',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    created_by VARCHAR(50),
    updated_by VARCHAR(50),
    CONSTRAINT fk_po_supplier FOREIGN KEY (supplier_id) REFERENCES suppliers(id),
    CONSTRAINT fk_po_store FOREIGN KEY (store_id) REFERENCES stores(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='採購單';

-- 採購單明細表
CREATE TABLE purchase_order_items (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    purchase_order_id BIGINT NOT NULL COMMENT '採購單ID',
    product_id BIGINT NOT NULL COMMENT '商品ID',
    quantity INT NOT NULL COMMENT '採購數量',
    received_qty INT NOT NULL DEFAULT 0 COMMENT '已收貨數量',
    unit_price DECIMAL(12,2) NOT NULL COMMENT '單價',
    subtotal DECIMAL(12,2) NOT NULL COMMENT '小計',
    note VARCHAR(500) COMMENT '備註',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_po_item_po FOREIGN KEY (purchase_order_id) REFERENCES purchase_orders(id),
    CONSTRAINT fk_po_item_product FOREIGN KEY (product_id) REFERENCES products(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='採購單明細';

-- 採購收貨單表
CREATE TABLE purchase_receipts (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    receipt_no VARCHAR(30) NOT NULL UNIQUE COMMENT '收貨單號',
    purchase_order_id BIGINT NOT NULL COMMENT '採購單ID',
    store_id BIGINT NOT NULL COMMENT '收貨門市/倉庫ID',
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING' COMMENT '狀態: PENDING, COMPLETED, CANCELLED',
    receipt_date DATE NOT NULL COMMENT '收貨日期',
    total_amount DECIMAL(12,2) NOT NULL DEFAULT 0 COMMENT '總金額',
    note TEXT COMMENT '備註',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    created_by VARCHAR(50),
    updated_by VARCHAR(50),
    CONSTRAINT fk_receipt_po FOREIGN KEY (purchase_order_id) REFERENCES purchase_orders(id),
    CONSTRAINT fk_receipt_store FOREIGN KEY (store_id) REFERENCES stores(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='採購收貨單';

-- 建立索引
CREATE INDEX idx_po_no ON purchase_orders(po_no);
CREATE INDEX idx_po_supplier ON purchase_orders(supplier_id);
CREATE INDEX idx_po_store ON purchase_orders(store_id);
CREATE INDEX idx_po_status ON purchase_orders(status);
CREATE INDEX idx_po_date ON purchase_orders(order_date);
CREATE INDEX idx_po_items_po ON purchase_order_items(purchase_order_id);
CREATE INDEX idx_receipt_po ON purchase_receipts(purchase_order_id);
