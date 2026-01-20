package com.kamesan.erpdemo.suppliers.entity;

import com.kamesan.erpdemo.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

/**
 * 供應商實體
 *
 * @author Kamesan
 * @version 1.0.0
 */
@Entity
@Table(name = "suppliers")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Supplier extends BaseEntity {

    /**
     * 供應商代碼
     */
    @Column(name = "code", nullable = false, unique = true, length = 20)
    private String code;

    /**
     * 供應商名稱
     */
    @Column(name = "name", nullable = false, length = 100)
    private String name;

    /**
     * 簡稱
     */
    @Column(name = "short_name", length = 50)
    private String shortName;

    /**
     * 聯絡人
     */
    @Column(name = "contact_person", length = 50)
    private String contactPerson;

    /**
     * 電話
     */
    @Column(name = "phone", length = 20)
    private String phone;

    /**
     * 傳真
     */
    @Column(name = "fax", length = 20)
    private String fax;

    /**
     * Email
     */
    @Column(name = "email", length = 100)
    private String email;

    /**
     * 地址
     */
    @Column(name = "address", length = 500)
    private String address;

    /**
     * 統一編號
     */
    @Column(name = "tax_id", length = 20)
    private String taxId;

    /**
     * 付款條件
     */
    @Column(name = "payment_terms", length = 100)
    private String paymentTerms;

    /**
     * 前置時間（天）
     */
    @Column(name = "lead_time_days")
    private Integer leadTimeDays;

    /**
     * 銀行名稱
     */
    @Column(name = "bank_name", length = 100)
    private String bankName;

    /**
     * 銀行帳號
     */
    @Column(name = "bank_account", length = 50)
    private String bankAccount;

    /**
     * 備註
     */
    @Column(name = "note", columnDefinition = "TEXT")
    private String note;

    /**
     * 是否啟用
     */
    @Column(name = "is_active", nullable = false)
    @Builder.Default
    private Boolean isActive = true;
}
