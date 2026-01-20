package com.kamesan.erpdemo.inventory.entity;

import com.kamesan.erpdemo.accounts.entity.Store;
import com.kamesan.erpdemo.products.entity.Product;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 庫存異動實體
 *
 * @author Kamesan
 * @version 1.0.0
 */
@Entity
@Table(name = "inventory_movements")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class InventoryMovement {

    /**
     * 異動類型枚舉
     */
    public enum MovementType {
        /** 進貨入庫 */
        IN,
        /** 銷售出庫 */
        OUT,
        /** 庫存調整 */
        ADJUST,
        /** 調撥入庫 */
        TRANSFER_IN,
        /** 調撥出庫 */
        TRANSFER_OUT
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * 商品
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    /**
     * 門市/倉庫
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "store_id", nullable = false)
    private Store store;

    /**
     * 異動類型
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "type", nullable = false, length = 30)
    private MovementType type;

    /**
     * 異動數量
     */
    @Column(name = "quantity", nullable = false)
    private Integer quantity;

    /**
     * 異動前數量
     */
    @Column(name = "before_qty", nullable = false)
    private Integer beforeQty;

    /**
     * 異動後數量
     */
    @Column(name = "after_qty", nullable = false)
    private Integer afterQty;

    /**
     * 成本
     */
    @Column(name = "cost", precision = 12, scale = 2)
    private BigDecimal cost;

    /**
     * 來源類型
     */
    @Column(name = "reference_type", length = 50)
    private String referenceType;

    /**
     * 來源 ID
     */
    @Column(name = "reference_id")
    private Long referenceId;

    /**
     * 來源單號
     */
    @Column(name = "reference_no", length = 50)
    private String referenceNo;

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

    /**
     * 建立者
     */
    @Column(name = "created_by", length = 50)
    private String createdBy;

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
     * 取得門市名稱
     *
     * @return 門市名稱
     */
    public String getStoreName() {
        return store != null ? store.getName() : "";
    }

    /**
     * 取得異動類型文字
     *
     * @return 類型文字
     */
    public String getTypeText() {
        return switch (type) {
            case IN -> "進貨入庫";
            case OUT -> "銷售出庫";
            case ADJUST -> "庫存調整";
            case TRANSFER_IN -> "調撥入庫";
            case TRANSFER_OUT -> "調撥出庫";
        };
    }
}
