package com.kamesan.erpdemo.purchasing.entity;

import com.kamesan.erpdemo.accounts.entity.Store;
import com.kamesan.erpdemo.common.entity.BaseEntity;
import com.kamesan.erpdemo.suppliers.entity.Supplier;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 採購單實體
 *
 * @author Kamesan
 * @version 1.0.0
 */
@Entity
@Table(name = "purchase_orders")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PurchaseOrder extends BaseEntity {

    /**
     * 採購單狀態枚舉
     */
    public enum POStatus {
        /** 草稿 */
        DRAFT("草稿"),
        /** 已提交 */
        SUBMITTED("已提交"),
        /** 已核准 */
        APPROVED("已核准"),
        /** 收貨中 */
        RECEIVING("收貨中"),
        /** 已完成 */
        COMPLETED("已完成"),
        /** 已取消 */
        CANCELLED("已取消");

        private final String text;

        POStatus(String text) {
            this.text = text;
        }

        public String getText() {
            return text;
        }
    }

    /**
     * 採購單號
     */
    @Column(name = "po_no", nullable = false, unique = true, length = 30)
    private String poNo;

    /**
     * 供應商
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "supplier_id", nullable = false)
    private Supplier supplier;

    /**
     * 收貨門市/倉庫
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "store_id", nullable = false)
    private Store store;

    /**
     * 採購單狀態
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    @Builder.Default
    private POStatus status = POStatus.DRAFT;

    /**
     * 採購日期
     */
    @Column(name = "order_date", nullable = false)
    private LocalDate orderDate;

    /**
     * 預計到貨日
     */
    @Column(name = "expected_date")
    private LocalDate expectedDate;

    /**
     * 小計
     */
    @Column(name = "subtotal", nullable = false, precision = 12, scale = 2)
    @Builder.Default
    private BigDecimal subtotal = BigDecimal.ZERO;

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
     * 已收貨金額
     */
    @Column(name = "received_amount", nullable = false, precision = 12, scale = 2)
    @Builder.Default
    private BigDecimal receivedAmount = BigDecimal.ZERO;

    /**
     * 備註
     */
    @Column(name = "note", columnDefinition = "TEXT")
    private String note;

    /**
     * 核准人
     */
    @Column(name = "approved_by", length = 50)
    private String approvedBy;

    /**
     * 核准時間
     */
    @Column(name = "approved_at")
    private LocalDateTime approvedAt;

    /**
     * 採購明細
     */
    @OneToMany(mappedBy = "purchaseOrder", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<PurchaseOrderItem> items = new ArrayList<>();

    /**
     * 取得供應商名稱
     *
     * @return 供應商名稱
     */
    public String getSupplierName() {
        return supplier != null ? supplier.getName() : "";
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
            case DRAFT -> "草稿";
            case SUBMITTED -> "已提交";
            case APPROVED -> "已核准";
            case RECEIVING -> "收貨中";
            case COMPLETED -> "已完成";
            case CANCELLED -> "已取消";
        };
    }
}
