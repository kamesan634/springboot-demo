-- =====================================================
-- V1: 建立帳號模組資料表
-- =====================================================

-- 角色表
CREATE TABLE roles (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    code VARCHAR(50) NOT NULL UNIQUE COMMENT '角色代碼',
    name VARCHAR(100) NOT NULL COMMENT '角色名稱',
    description VARCHAR(500) COMMENT '角色說明',
    permissions VARCHAR(2000) COMMENT '權限列表',
    is_active BOOLEAN NOT NULL DEFAULT TRUE COMMENT '是否啟用',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '建立時間',
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新時間',
    created_by VARCHAR(50) COMMENT '建立者',
    updated_by VARCHAR(50) COMMENT '更新者'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='角色';

-- 門市/倉庫表
CREATE TABLE stores (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    code VARCHAR(20) NOT NULL UNIQUE COMMENT '門市代碼',
    name VARCHAR(100) NOT NULL COMMENT '門市名稱',
    type VARCHAR(20) NOT NULL COMMENT '類型: HEADQUARTERS, STORE, WAREHOUSE',
    address VARCHAR(500) COMMENT '地址',
    phone VARCHAR(20) COMMENT '電話',
    is_active BOOLEAN NOT NULL DEFAULT TRUE COMMENT '是否啟用',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '建立時間',
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新時間',
    created_by VARCHAR(50) COMMENT '建立者',
    updated_by VARCHAR(50) COMMENT '更新者'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='門市/倉庫';

-- 使用者表
CREATE TABLE users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE COMMENT '帳號',
    password VARCHAR(255) NOT NULL COMMENT '密碼',
    name VARCHAR(100) NOT NULL COMMENT '姓名',
    email VARCHAR(100) COMMENT 'Email',
    phone VARCHAR(20) COMMENT '電話',
    role_id BIGINT NOT NULL COMMENT '角色ID',
    store_id BIGINT COMMENT '門市ID',
    is_active BOOLEAN NOT NULL DEFAULT TRUE COMMENT '是否啟用',
    is_locked BOOLEAN NOT NULL DEFAULT FALSE COMMENT '是否鎖定',
    failed_attempts INT NOT NULL DEFAULT 0 COMMENT '登入失敗次數',
    locked_until DATETIME COMMENT '鎖定到期時間',
    last_login_at DATETIME COMMENT '最後登入時間',
    last_login_ip VARCHAR(50) COMMENT '最後登入IP',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '建立時間',
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新時間',
    created_by VARCHAR(50) COMMENT '建立者',
    updated_by VARCHAR(50) COMMENT '更新者',
    CONSTRAINT fk_user_role FOREIGN KEY (role_id) REFERENCES roles(id),
    CONSTRAINT fk_user_store FOREIGN KEY (store_id) REFERENCES stores(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='使用者';

-- 建立索引
CREATE INDEX idx_users_username ON users(username);
CREATE INDEX idx_users_role ON users(role_id);
CREATE INDEX idx_users_store ON users(store_id);
CREATE INDEX idx_stores_code ON stores(code);
CREATE INDEX idx_roles_code ON roles(code);
