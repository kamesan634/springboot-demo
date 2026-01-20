# 龜三的ERP Demo - Spring Boot 全端專案

![CI](https://github.com/kamesan634/springboot-demo/actions/workflows/ci.yml/badge.svg)

基於 Java 21 + Spring Boot 3.2 + Thymeleaf 的零售業 ERP 系統全端 Web 應用。

## 技能樹 請點以下技能

| 技能 | 版本 | 說明 |
|------|------|------|
| Java | 21 | 程式語言 |
| Spring Boot | 3.2.2 | 核心框架 |
| Spring Data JPA | 3.2.2 | ORM 框架 |
| Spring Security | 3.2.2 | Session 認證 |
| Thymeleaf | 3.1 | 模板引擎 |
| Bootstrap | 5.3 | 前端 UI 框架 |
| jQuery | 3.7 | JavaScript 函式庫 |
| MySQL | 8.4 | 資料庫 |
| Redis | 7 | Session 存儲 |
| Flyway | - | 資料庫遷移 |
| Docker | - | 容器化佈署 |

## 功能模組

- **accounts** - 帳號管理（使用者、角色、門市）
- **products** - 商品管理（商品、分類、單位、稅別）
- **customers** - 客戶管理（會員、會員等級）
- **suppliers** - 供應商管理
- **inventory** - 庫存管理（庫存查詢、異動記錄）
- **sales** - 銷售管理（訂單、促銷、優惠券）
- **purchasing** - 採購管理（採購單）
- **reports** - 報表管理（Dashboard、統計報表）

## 快速開始

### 環境需求

- Docker & Docker Compose
- 或 JDK 21 + Maven + MySQL 8.4 + Redis

### 使用 Docker 佈署（推薦）

```bash
# 啟動所有服務
docker-compose up -d

# 查看服務狀態
docker-compose ps

# 查看日誌
docker-compose logs -f app

# 停止服務
docker-compose down
```

### 本地開發

```bash
# 編譯專案
./mvnw clean package -DskipTests

# 執行應用程式
./mvnw spring-boot:run -Dspring-boot.run.profiles=dev
```

## Port

| 服務 | Port | 說明 |
|------|------|------|
| Spring Boot | 8009 | Web 應用 |
| MySQL | 3309 | 資料庫 |
| Redis | 6389 | Session 存儲 |

## 頁面功能

啟動服務後，訪問：http://localhost:8009

### 主要頁面

| 頁面 | 路徑 | 說明 |
|------|------|------|
| 登入 | /login | 系統登入 |
| Dashboard | /dashboard | 首頁儀表板 |
| 商品管理 | /products | 商品 CRUD |
| 分類管理 | /categories | 分類 CRUD |
| 客戶管理 | /customers | 客戶 CRUD |
| 供應商管理 | /suppliers | 供應商 CRUD |
| 庫存查詢 | /inventory | 庫存列表 |
| 訂單管理 | /orders | 訂單列表 |
| 促銷管理 | /promotions | 促銷 CRUD |
| 採購管理 | /purchase-orders | 採購單 CRUD |

## 測試資訊

### 測試帳號

所有帳號的密碼都是：`password123`

| 帳號 | 角色 | 說明 |
|------|------|------|
| admin | 系統管理員 | 擁有所有權限 |
| manager01 | 門市店長 | 門市管理權限 |
| cashier01 | 收銀員 | 收銀台操作權限 |
| cashier02 | 收銀員 | 收銀台操作權限 |
| warehouse01 | 倉管人員 | 倉庫管理權限 |

### 測試資料

系統已預載以下種子資料：

| 資料類型 | 數量 | 說明 |
|----------|------|------|
| 角色 | 5 | ADMIN, MANAGER, CASHIER, WAREHOUSE, VIEWER |
| 門市/倉庫 | 6 | 1 總公司 + 3 門市 + 2 物流中心 |
| 使用者 | 5 | 含各角色使用者 |
| 商品分類 | 8 | 含階層分類 |
| 計量單位 | 7 | 個、盒、包、瓶、罐、組、公斤 |
| 稅別 | 3 | 應稅5%、零稅率、免稅 |
| 商品 | 10 | 3C 產品、零食、飲料 |
| 會員等級 | 4 | 一般、銀卡、金卡、VIP |
| 會員 | 5 | 不同等級的會員 |
| 供應商 | 4 | 各類供應商 |
| 庫存 | 10 | 不同門市/倉庫的庫存 |
| 促銷活動 | 3 | 各類促銷活動 |
| 優惠券 | 3 | 各類優惠券 |
| 訂單 | 5 | 含不同狀態的訂單 |

## 專案結構

```
springboot-demo/
├── docker-compose.yml          # Docker Compose 配置
├── Dockerfile                  # Docker 映像配置
├── pom.xml                     # Maven 配置
├── scripts/                    # 腳本工具
├── docker/mysql/               # MySQL 配置
├── src/
│   ├── main/
│   │   ├── java/com/kamesan/erpdemo/
│   │   │   ├── config/         # 配置類別
│   │   │   ├── common/         # 共用類別
│   │   │   ├── accounts/       # 帳號模組
│   │   │   ├── products/       # 商品模組
│   │   │   ├── customers/      # 客戶模組
│   │   │   ├── suppliers/      # 供應商模組
│   │   │   ├── inventory/      # 庫存模組
│   │   │   ├── sales/          # 銷售模組
│   │   │   ├── purchasing/     # 採購模組
│   │   │   └── reports/        # 報表模組
│   │   └── resources/
│   │       ├── application.yml
│   │       ├── static/         # 靜態資源 (CSS, JS)
│   │       ├── templates/      # Thymeleaf 模板
│   │       └── db/migration/   # Flyway 遷移腳本
│   └── test/                   # 測試程式碼
```

## 資料庫連線

### Docker 環境

- Host: `localhost`
- Port: `3309`
- Database: `springbootdemo_db`
- Username: `root`
- Password: `dev123`

```bash
# 使用 MySQL 客戶端連線
mysql -h localhost -P 3309 -uroot -pdev123 springbootdemo_db

# 或進入 Docker 容器
docker exec -it erp-demo-mysql mysql -uroot -pdev123 springbootdemo_db
```

## 健康檢查

```bash
# 檢查應用程式健康狀態
curl http://localhost:8009/actuator/health

# 檢查應用程式資訊
curl http://localhost:8009/actuator/info
```

## License

MIT License
我一開始以為是Made In Taiwan 咧！(羞
