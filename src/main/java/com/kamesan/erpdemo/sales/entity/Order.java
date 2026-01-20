package com.kamesan.erpdemo.sales.entity;

import com.kamesan.erpdemo.accounts.entity.Store;
import com.kamesan.erpdemo.common.entity.BaseEntity;
import com.kamesan.erpdemo.customers.entity.Customer;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 訂單實體
 *
 * @author Kamesan
 * @version 1.0.0
 */
@Entity
@Table(name = "orders")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Order extends BaseEntity {

    /**
     * 訂單狀態枚舉
     */
    public enum OrderStatus {
        /** 待處理 */
        PENDING("待處理"),
        /** 已確認 */
        CONFIRMED("已確認"),
        /** 已完成 */
        COMPLETED("已完成"),
        /** 已取消 */
        CANCELLED("已取消");

        private final String text;

        OrderStatus(String text) {
            this.text = text;
        }

        public String getText() {
            return text;
        }
    }

    /**
     * 訂單編號
     */
    @Column(name = "order_no", nullable = false, unique = true, length = 30)
    private String orderNo;

    /**
     * 門市
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "store_id", nullable = false)
    private Store store;

    /**
     * 客戶
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id")
    private Customer customer;

    /**
     * 訂單狀態
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    @Builder.Default
    private OrderStatus status = OrderStatus.PENDING;

    /**
     * 小計
     */
    @Column(name = "subtotal", nullable = false, precision = 12, scale = 2)
    @Builder.Default
    private BigDecimal subtotal = BigDecimal.ZERO;

    /**
     * 折扣金額
     */
    @Column(name = "discount_amount", nullable = false, precision = 12, scale = 2)
    @Builder.Default
    private BigDecimal discountAmount = BigDecimal.ZERO;

    /**
     * 稅額
     */
    @Column(name = "tax_amount", nullable = false, precision = 12, scale = 2)
    @Builder.Default
    private BigDecimal taxAmount = BigDecimal.ZERO;

    /**
     * 總金額
     */
    @Column(name = "total_amount", nullable = false, precision = 12, scale = 2)
    @Builder.Default
    private BigDecimal totalAmount = BigDecimal.ZERO;

    /**
     * 已付金額
     */
    @Column(name = "paid_amount", nullable = false, precision = 12, scale = 2)
    @Builder.Default
    private BigDecimal paidAmount = BigDecimal.ZERO;

    /**
     * 獲得積分
     */
    @Column(name = "points_earned", nullable = false)
    @Builder.Default
    private Integer pointsEarned = 0;

    /**
     * 使用積分
     */
    @Column(name = "points_used", nullable = false)
    @Builder.Default
    private Integer pointsUsed = 0;

    /**
     * 備註
     */
    @Column(name = "note", columnDefinition = "TEXT")
    private String note;

    /**
     * 訂單日期
     */
    @Column(name = "order_date", nullable = false)
    private LocalDateTime orderDate;

    /**
     * 訂單明細
     */
    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<OrderItem> items = new ArrayList<>();

    /**
     * 付款記錄
     */
    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<Payment> payments = new ArrayList<>();

    /**
     * 取得客戶名稱
     *
     * @return 客戶名稱
     */
    public String getCustomerName() {
        return customer != null ? customer.getName() : "散客";
    }

    /**
     * 取得門市名稱
     *
     * @return 門市名稱
     */
    public String getStoreName() {
        return store != null ? store.getName() : "";
    }

    /**
     * 取得狀態文字
     *
     * @return 狀態文字
     */
    public String getStatusText() {
        return switch (status) {
            case PENDING -> "待處理";
            case CONFIRMED -> "已確認";
            case COMPLETED -> "已完成";
            case CANCELLED -> "已取消";
        };
    }
}
