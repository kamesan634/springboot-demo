package com.kamesan.erpdemo.sales.entity;

import com.kamesan.erpdemo.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 優惠券實體
 *
 * @author Kamesan
 * @version 1.0.0
 */
@Entity
@Table(name = "coupons")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Coupon extends BaseEntity {

    /**
     * 折扣類型枚舉
     */
    public enum DiscountType {
        /** 百分比折扣 */
        PERCENTAGE,
        /** 固定金額折扣 */
        FIXED
    }

    /**
     * 優惠券代碼
     */
    @Column(name = "code", nullable = false, unique = true, length = 50)
    private String code;

    /**
     * 優惠券名稱
     */
    @Column(name = "name", nullable = false, length = 100)
    private String name;

    /**
     * 折扣類型
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "type", nullable = false, columnDefinition = "VARCHAR(20)")
    private DiscountType discountType;

    /**
     * 折扣值
     */
    @Column(name = "value", nullable = false, precision = 12, scale = 2)
    private BigDecimal discountValue;

    /**
     * 最低消費金額
     */
    @Column(name = "min_purchase", precision = 12, scale = 2)
    private BigDecimal minPurchase;

    /**
     * 最高折扣金額
     */
    @Column(name = "max_discount", precision = 12, scale = 2)
    private BigDecimal maxDiscount;

    /**
     * 總發行量
     */
    @Column(name = "total_qty")
    private Integer usageLimit;

    /**
     * 已使用數量
     */
    @Column(name = "used_qty", nullable = false)
    @Builder.Default
    private Integer usageCount = 0;

    /**
     * 每人限用次數
     */
    @Column(name = "per_user_limit")
    @Builder.Default
    private Integer perUserLimit = 1;

    /**
     * 開始時間
     */
    @Column(name = "start_date", nullable = false)
    private LocalDateTime startDate;

    /**
     * 結束時間
     */
    @Column(name = "end_date", nullable = false)
    private LocalDateTime endDate;

    /**
     * 說明
     */
    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    /**
     * 是否啟用
     */
    @Column(name = "is_active", nullable = false)
    @Builder.Default
    private Boolean isActive = true;

    /**
     * 判斷是否可用
     *
     * @return 是否可用
     */
    public boolean isAvailable() {
        LocalDateTime now = LocalDateTime.now();
        boolean inDateRange = now.isAfter(startDate) && now.isBefore(endDate);
        boolean hasUsageLeft = usageLimit == null || usageCount < usageLimit;
        return isActive && inDateRange && hasUsageLeft;
    }

    /**
     * 取得折扣類型文字
     *
     * @return 類型文字
     */
    public String getDiscountTypeText() {
        return switch (discountType) {
            case PERCENTAGE -> "百分比";
            case FIXED -> "固定金額";
        };
    }
}
