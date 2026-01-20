package com.kamesan.erpdemo.customers.entity;

import com.kamesan.erpdemo.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

/**
 * 會員等級實體
 *
 * @author Kamesan
 * @version 1.0.0
 */
@Entity
@Table(name = "customer_levels")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CustomerLevel extends BaseEntity {

    /**
     * 等級代碼
     */
    @Column(name = "code", nullable = false, unique = true, length = 20)
    private String code;

    /**
     * 等級名稱
     */
    @Column(name = "name", nullable = false, length = 50)
    private String name;

    /**
     * 折扣率（百分比）
     */
    @Column(name = "discount_rate", nullable = false, precision = 5, scale = 2)
    @Builder.Default
    private BigDecimal discountRate = new BigDecimal("100");

    /**
     * 積分倍率
     */
    @Column(name = "points_rate", nullable = false, precision = 5, scale = 2)
    @Builder.Default
    private BigDecimal pointsRate = BigDecimal.ONE;

    /**
     * 升級所需積分
     */
    @Column(name = "min_points", nullable = false)
    @Builder.Default
    private Integer minPoints = 0;

    /**
     * 會員權益說明
     */
    @Column(name = "benefits", columnDefinition = "TEXT")
    private String benefits;

    /**
     * 是否啟用
     */
    @Column(name = "is_active", nullable = false)
    @Builder.Default
    private Boolean isActive = true;
}
