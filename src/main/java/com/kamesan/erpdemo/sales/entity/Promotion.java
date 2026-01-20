package com.kamesan.erpdemo.sales.entity;

import com.kamesan.erpdemo.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 促銷活動實體
 *
 * @author Kamesan
 * @version 1.0.0
 */
@Entity
@Table(name = "promotions")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Promotion extends BaseEntity {

    /**
     * 促銷類型枚舉
     */
    public enum PromotionType {
        /** 折扣 */
        DISCOUNT,
        /** 買X送Y */
        BUY_X_GET_Y,
        /** 組合優惠 */
        BUNDLE
    }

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
     * 促銷代碼
     */
    @Column(name = "code", nullable = false, unique = true, length = 20)
    private String code;

    /**
     * 促銷名稱
     */
    @Column(name = "name", nullable = false, length = 100)
    private String name;

    /**
     * 促銷類型
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "type", nullable = false, length = 30)
    private PromotionType type;

    /**
     * 折扣類型
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "discount_type", length = 20)
    private DiscountType discountType;

    /**
     * 折扣值
     */
    @Column(name = "discount_value", precision = 12, scale = 2)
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
     * 取得促銷類型文字
     *
     * @return 類型文字
     */
    public String getTypeText() {
        return switch (type) {
            case DISCOUNT -> "折扣";
            case BUY_X_GET_Y -> "買X送Y";
            case BUNDLE -> "組合優惠";
        };
    }

    /**
     * 判斷是否正在進行中
     *
     * @return 是否進行中
     */
    public boolean isOngoing() {
        LocalDateTime now = LocalDateTime.now();
        return isActive && now.isAfter(startDate) && now.isBefore(endDate);
    }
}
