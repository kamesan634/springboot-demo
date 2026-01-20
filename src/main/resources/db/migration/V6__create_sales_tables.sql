-- =====================================================
-- V6: 建立銷售模組資料表
-- =====================================================

-- 促銷活動表
CREATE TABLE promotions (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    code VARCHAR(20) NOT NULL UNIQUE COMMENT '促銷代碼',
    name VARCHAR(100) NOT NULL COMMENT '促銷名稱',
    type VARCHAR(30) NOT NULL COMMENT '促銷類型: DISCOUNT, BUY_X_GET_Y, BUNDLE',
    discount_type VARCHAR(20) COMMENT '折扣類型: PERCENTAGE, FIXED',
    discount_value DECIMAL(12,2) COMMENT '折扣值',
    min_purchase DECIMAL(12,2) COMMENT '最低消費金額',
    max_discount DECIMAL(12,2) COMMENT '最高折扣金額',
    start_date DATETIME NOT NULL COMMENT '開始時間',
    end_date DATETIME NOT NULL COMMENT '結束時間',
    description TEXT COMMENT '說明',
    is_active BOOLEAN NOT NULL DEFAULT TRUE COMMENT '是否啟用',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    created_by VARCHAR(50),
    updated_by VARCHAR(50)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='促銷活動';

-- 優惠券表
CREATE TABLE coupons (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    code VARCHAR(50) NOT NULL UNIQUE COMMENT '優惠券代碼',
    name VARCHAR(100) NOT NULL COMMENT '優惠券名稱',
    type VARCHAR(20) NOT NULL COMMENT '類型: PERCENTAGE, FIXED',
    value DECIMAL(12,2) NOT NULL COMMENT '優惠值',
    min_purchase DECIMAL(12,2) COMMENT '最低消費金額',
    max_discount DECIMAL(12,2) COMMENT '最高折扣金額',
    total_qty INT COMMENT '總發行量',
    used_qty INT NOT NULL DEFAULT 0 COMMENT '已使用數量',
    per_user_limit INT DEFAULT 1 COMMENT '每人限用次數',
    start_date DATETIME NOT NULL COMMENT '開始時間',
    end_date DATETIME NOT NULL COMMENT '結束時間',
    description TEXT COMMENT '說明',
    is_active BOOLEAN NOT NULL DEFAULT TRUE COMMENT '是否啟用',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    created_by VARCHAR(50),
    updated_by VARCHAR(50)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='優惠券';

-- 訂單表
CREATE TABLE orders (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_no VARCHAR(30) NOT NULL UNIQUE COMMENT '訂單編號',
    store_id BIGINT NOT NULL COMMENT '門市ID',
    customer_id BIGINT COMMENT '客戶ID',
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING' COMMENT '狀態: PENDING, CONFIRMED, COMPLETED, CANCELLED',
    subtotal DECIMAL(12,2) NOT NULL DEFAULT 0 COMMENT '小計',
    discount_amount DECIMAL(12,2) NOT NULL DEFAULT 0 COMMENT '折扣金額',
    tax_amount DECIMAL(12,2) NOT NULL DEFAULT 0 COMMENT '稅額',
    total_amount DECIMAL(12,2) NOT NULL DEFAULT 0 COMMENT '總金額',
    paid_amount DECIMAL(12,2) NOT NULL DEFAULT 0 COMMENT '已付金額',
    points_earned INT NOT NULL DEFAULT 0 COMMENT '獲得積分',
    points_used INT NOT NULL DEFAULT 0 COMMENT '使用積分',
    promotion_id BIGINT COMMENT '促銷活動ID',
    coupon_id BIGINT COMMENT '優惠券ID',
    note TEXT COMMENT '備註',
    order_date DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '訂單日期',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    created_by VARCHAR(50),
    updated_by VARCHAR(50),
    CONSTRAINT fk_order_store FOREIGN KEY (store_id) REFERENCES stores(id),
    CONSTRAINT fk_order_customer FOREIGN KEY (customer_id) REFERENCES customers(id),
    CONSTRAINT fk_order_promotion FOREIGN KEY (promotion_id) REFERENCES promotions(id),
    CONSTRAINT fk_order_coupon FOREIGN KEY (coupon_id) REFERENCES coupons(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='訂單';

-- 訂單明細表
CREATE TABLE order_items (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_id BIGINT NOT NULL COMMENT '訂單ID',
    product_id BIGINT NOT NULL COMMENT '商品ID',
    quantity INT NOT NULL COMMENT '數量',
    unit_price DECIMAL(12,2) NOT NULL COMMENT '單價',
    discount_amount DECIMAL(12,2) NOT NULL DEFAULT 0 COMMENT '折扣金額',
    subtotal DECIMAL(12,2) NOT NULL COMMENT '小計',
    cost_price DECIMAL(12,2) COMMENT '成本',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_order_item_order FOREIGN KEY (order_id) REFERENCES orders(id),
    CONSTRAINT fk_order_item_product FOREIGN KEY (product_id) REFERENCES products(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='訂單明細';

-- 付款記錄表
CREATE TABLE payments (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_id BIGINT NOT NULL COMMENT '訂單ID',
    method VARCHAR(30) NOT NULL COMMENT '付款方式: CASH, CREDIT_CARD, DEBIT_CARD, MOBILE_PAY',
    amount DECIMAL(12,2) NOT NULL COMMENT '付款金額',
    reference_no VARCHAR(50) COMMENT '交易編號',
    status VARCHAR(20) NOT NULL DEFAULT 'COMPLETED' COMMENT '狀態: PENDING, COMPLETED, FAILED, REFUNDED',
    paid_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '付款時間',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_payment_order FOREIGN KEY (order_id) REFERENCES orders(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='付款記錄';

-- 建立索引
CREATE INDEX idx_orders_no ON orders(order_no);
CREATE INDEX idx_orders_store ON orders(store_id);
CREATE INDEX idx_orders_customer ON orders(customer_id);
CREATE INDEX idx_orders_status ON orders(status);
CREATE INDEX idx_orders_date ON orders(order_date);
CREATE INDEX idx_order_items_order ON order_items(order_id);
CREATE INDEX idx_payments_order ON payments(order_id);
CREATE INDEX idx_promotions_code ON promotions(code);
CREATE INDEX idx_promotions_dates ON promotions(start_date, end_date);
CREATE INDEX idx_coupons_code ON coupons(code);
