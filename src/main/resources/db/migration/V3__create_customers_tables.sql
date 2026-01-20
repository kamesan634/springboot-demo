-- =====================================================
-- V3: 建立客戶模組資料表
-- =====================================================

-- 會員等級表
CREATE TABLE customer_levels (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    code VARCHAR(20) NOT NULL UNIQUE COMMENT '等級代碼',
    name VARCHAR(50) NOT NULL COMMENT '等級名稱',
    discount_rate DECIMAL(5,2) NOT NULL DEFAULT 100 COMMENT '折扣率(%)',
    points_rate DECIMAL(5,2) NOT NULL DEFAULT 1 COMMENT '積分倍率',
    min_points INT NOT NULL DEFAULT 0 COMMENT '升級所需積分',
    benefits TEXT COMMENT '會員權益說明',
    is_active BOOLEAN NOT NULL DEFAULT TRUE COMMENT '是否啟用',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    created_by VARCHAR(50),
    updated_by VARCHAR(50)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='會員等級';

-- 客戶/會員表
CREATE TABLE customers (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    member_no VARCHAR(20) NOT NULL UNIQUE COMMENT '會員編號',
    name VARCHAR(100) NOT NULL COMMENT '姓名',
    phone VARCHAR(20) COMMENT '電話',
    email VARCHAR(100) COMMENT 'Email',
    gender VARCHAR(10) COMMENT '性別: MALE, FEMALE, OTHER',
    birthday DATE COMMENT '生日',
    address VARCHAR(500) COMMENT '地址',
    level_id BIGINT COMMENT '會員等級ID',
    points INT NOT NULL DEFAULT 0 COMMENT '目前積分',
    total_points INT NOT NULL DEFAULT 0 COMMENT '累計積分',
    total_consumption DECIMAL(12,2) NOT NULL DEFAULT 0 COMMENT '累計消費金額',
    note TEXT COMMENT '備註',
    is_active BOOLEAN NOT NULL DEFAULT TRUE COMMENT '是否啟用',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    created_by VARCHAR(50),
    updated_by VARCHAR(50),
    CONSTRAINT fk_customer_level FOREIGN KEY (level_id) REFERENCES customer_levels(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='客戶/會員';

-- 積分記錄表
CREATE TABLE points_logs (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    customer_id BIGINT NOT NULL COMMENT '客戶ID',
    type VARCHAR(20) NOT NULL COMMENT '類型: EARN, REDEEM, ADJUST, EXPIRE',
    points INT NOT NULL COMMENT '積分異動數（正負）',
    balance INT NOT NULL COMMENT '異動後餘額',
    reference_type VARCHAR(50) COMMENT '關聯類型',
    reference_id BIGINT COMMENT '關聯ID',
    description VARCHAR(200) COMMENT '說明',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by VARCHAR(50),
    CONSTRAINT fk_points_customer FOREIGN KEY (customer_id) REFERENCES customers(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='積分記錄';

-- 建立索引
CREATE INDEX idx_customers_member_no ON customers(member_no);
CREATE INDEX idx_customers_phone ON customers(phone);
CREATE INDEX idx_customers_level ON customers(level_id);
CREATE INDEX idx_points_customer ON points_logs(customer_id);
CREATE INDEX idx_points_created ON points_logs(created_at);
