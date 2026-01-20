package com.kamesan.erpdemo.customers.dto;

/**
 * 客戶列表 DTO（投影介面）
 *
 * <p>
 * ============================================================
 * Spring Data JPA 投影（Projection）使用說明（Demo 展示用）
 * ============================================================
 * 使用 Interface-based Projection 可以：
 * 1. 只查詢需要的欄位，減少資料傳輸量
 * 2. 避免 LazyInitializationException（直接在 SQL 層 JOIN 取值）
 * 3. 避免將完整 Entity 暴露給 View 層，提升安全性
 *
 * Spring Data JPA 會自動根據 getter 方法名稱映射查詢結果。
 * 例如 getLevelName() 會映射到 JPQL 中的 "level.name as levelName"。
 *
 * 注意：此方式適合唯讀的列表查詢。
 * 若需要修改資料，仍應使用完整 Entity。
 * ============================================================
 * </p>
 *
 * @author Kamesan
 * @version 1.0.0
 */
public interface CustomerListDTO {

    /**
     * 客戶 ID
     */
    Long getId();

    /**
     * 會員編號
     */
    String getMemberNo();

    /**
     * 姓名
     */
    String getName();

    /**
     * 電話
     */
    String getPhone();

    /**
     * Email
     */
    String getEmail();

    /**
     * 會員等級名稱（從關聯的 CustomerLevel 取得）
     */
    String getLevelName();

    /**
     * 目前點數
     */
    Integer getPoints();

    /**
     * 是否啟用
     */
    Boolean getIsActive();
}
