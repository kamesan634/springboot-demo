# Claude Code 專案指引

## 專案概述

這是一個 Spring Boot 全端專案，使用 Thymeleaf 作為模板引擎，提供完整的 CRUD 頁面功能。

## README.md 格式規範

### 技術棧區塊

技術棧標題和表格一律使用以下格式：

```markdown
## 技能樹 請點以下技能

| 技能 | 版本 | 說明 |
|------|------|------|
```

### License 區塊

License 部分一律使用以下格式：

```markdown
## License

MIT License
我一開始以為是Made In Taiwan 咧！(羞
```

## 程式碼規範

### JavaDoc 格式

所有類別和公開方法都要加上中文 JavaDoc 註釋：

```java
/**
 * 類別說明
 *
 * <p>詳細描述</p>
 *
 * @author Kamesan
 * @version 1.0.0
 */
```

### 模組結構

每個模組遵循以下結構：

```
{module}/
├── controller/   # 控制器
├── entity/       # 實體類別
├── repository/   # 資料存取層
└── service/      # 服務層
```

## Port 配置

| 服務 | Port |
|------|------|
| Spring Boot | 8009 |
| MySQL | 3309 |
| Redis | 6389 |

## 測試帳號

密碼一律使用：`password123`
