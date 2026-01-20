package com.kamesan.erpdemo.purchasing.entity;

import com.kamesan.erpdemo.products.entity.Product;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 採購單明細實體
 *
 * @author Kamesan
 * @version 1.0.0
 */
@Entity
@Table(name = "purchase_order_items")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PurchaseOrderItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * 所屬採購單
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "purchase_order_id", nullable = false)
    private PurchaseOrder purchaseOrder;

    /**
     * 商品
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    /**
     * 採購數量
     */
    @Column(name = "quantity", nullable = false)
    private Integer quantity;

    /**
     * 已收貨數量
     */
    @Column(name = "received_qty", nullable = false)
    @Builder.Default
    private Integer receivedQty = 0;

    /**
     * 單價
     */
    @Column(name = "unit_price", nullable = false, precision = 12, scale = 2)
    private BigDecimal unitPrice;

    /**
     * 小計
     */
    @Column(name = "subtotal", nullable = false, precision = 12, scale = 2)
    private BigDecimal subtotal;

    /**
     * 備註
     */
    @Column(name = "note", length = 500)
    private String note;

    /**
     * 建立時間
     */
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }

    /**
     * 取得商品名稱
     *
     * @return 商品名稱
     */
    public String getProductName() {
        return product != null ? product.getName() : "";
    }

    /**
     * 取得商品 SKU
     *
     * @return 商品 SKU
     */
    public String getProductSku() {
        return product != null ? product.getSku() : "";
    }

    /**
     * 計算未收貨數量
     *
     * @return 未收貨數量
     */
    public Integer getPendingQty() {
        return quantity - receivedQty;
    }
}
