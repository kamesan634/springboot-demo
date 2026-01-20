package com.kamesan.erpdemo.products.entity;

import com.kamesan.erpdemo.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

/**
 * 稅別實體
 *
 * @author Kamesan
 * @version 1.0.0
 */
@Entity
@Table(name = "tax_types")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TaxType extends BaseEntity {

    /**
     * 稅別代碼
     */
    @Column(name = "code", nullable = false, unique = true, length = 20)
    private String code;

    /**
     * 稅別名稱
     */
    @Column(name = "name", nullable = false, length = 50)
    private String name;

    /**
     * 稅率（百分比）
     */
    @Column(name = "rate", nullable = false, precision = 5, scale = 2)
    @Builder.Default
    private BigDecimal rate = BigDecimal.ZERO;

    /**
     * 說明
     */
    @Column(name = "description", length = 200)
    private String description;

    /**
     * 是否啟用
     */
    @Column(name = "is_active", nullable = false)
    @Builder.Default
    private Boolean isActive = true;
}
