package com.kamesan.erpdemo.sales.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 付款記錄實體
 *
 * @author Kamesan
 * @version 1.0.0
 */
@Entity
@Table(name = "payments")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Payment {

    /**
     * 付款方式枚舉
     */
    public enum PaymentMethod {
        /** 現金 */
        CASH,
        /** 信用卡 */
        CREDIT_CARD,
        /** 金融卡 */
        DEBIT_CARD,
        /** 行動支付 */
        MOBILE_PAY
    }

    /**
     * 付款狀態枚舉
     */
    public enum PaymentStatus {
        /** 待處理 */
        PENDING,
        /** 已完成 */
        COMPLETED,
        /** 失敗 */
        FAILED,
        /** 已退款 */
        REFUNDED
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * 所屬訂單
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id", nullable = false)
    private Order order;

    /**
     * 付款方式
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "method", nullable = false, length = 30)
    private PaymentMethod method;

    /**
     * 付款金額
     */
    @Column(name = "amount", nullable = false, precision = 12, scale = 2)
    private BigDecimal amount;

    /**
     * 交易編號
     */
    @Column(name = "reference_no", length = 50)
    private String referenceNo;

    /**
     * 付款狀態
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    @Builder.Default
    private PaymentStatus status = PaymentStatus.COMPLETED;

    /**
     * 付款時間
     */
    @Column(name = "paid_at", nullable = false)
    private LocalDateTime paidAt;

    /**
     * 建立時間
     */
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        if (paidAt == null) {
            paidAt = LocalDateTime.now();
        }
    }

    /**
     * 取得付款方式文字
     *
     * @return 付款方式文字
     */
    public String getMethodText() {
        return switch (method) {
            case CASH -> "現金";
            case CREDIT_CARD -> "信用卡";
            case DEBIT_CARD -> "金融卡";
            case MOBILE_PAY -> "行動支付";
        };
    }

    /**
     * 取得狀態文字
     *
     * @return 狀態文字
     */
    public String getStatusText() {
        return switch (status) {
            case PENDING -> "待處理";
            case COMPLETED -> "已完成";
            case FAILED -> "失敗";
            case REFUNDED -> "已退款";
        };
    }
}
