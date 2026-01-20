package com.kamesan.erpdemo.inventory.entity;

import com.kamesan.erpdemo.accounts.entity.Store;
import com.kamesan.erpdemo.common.entity.BaseEntity;
import com.kamesan.erpdemo.products.entity.Product;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 庫存實體
 *
 * @author Kamesan
 * @version 1.0.0
 */
@Entity
@Table(name = "inventory")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Inventory extends BaseEntity {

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
     * 庫存數量
     */
    @Column(name = "quantity", nullable = false)
    @Builder.Default
    private Integer quantity = 0;

    /**
     * 預留數量
     */
    @Column(name = "reserved_qty", nullable = false)
    @Builder.Default
    private Integer reservedQty = 0;

    /**
     * 安全庫存
     */
    @Column(name = "safety_stock", nullable = false)
    @Builder.Default
    private Integer safetyStock = 0;

    /**
     * 平均成本
     */
    @Column(name = "avg_cost", nullable = false, precision = 12, scale = 2)
    @Builder.Default
    private BigDecimal avgCost = BigDecimal.ZERO;

    /**
     * 最後進貨日期
     */
    @Column(name = "last_in_date")
    private LocalDate lastInDate;

    /**
     * 最後出貨日期
     */
    @Column(name = "last_out_date")
    private LocalDate lastOutDate;

    /**
     * 計算可用數量
     *
     * @return 可用數量
     */
    public Integer getAvailableQty() {
        return quantity - reservedQty;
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
     * 取得門市名稱
     *
     * @return 門市名稱
     */
    public String getStoreName() {
        return store != null ? store.getName() : "";
    }

    /**
     * 判斷庫存狀態
     *
     * @return 庫存狀態
     */
    public String getStockStatus() {
        int minStock = safetyStock > 0 ? safetyStock : (product != null ? product.getMinStock() : 0);
        if (quantity <= 0) return "OUT_OF_STOCK";
        if (quantity <= minStock / 2) return "CRITICAL";
        if (quantity <= minStock) return "LOW";
        return "NORMAL";
    }

    /**
     * 取得庫存狀態文字
     *
     * @return 狀態文字
     */
    public String getStockStatusText() {
        return switch (getStockStatus()) {
            case "OUT_OF_STOCK" -> "缺貨";
            case "CRITICAL" -> "嚴重不足";
            case "LOW" -> "偏低";
            case "NORMAL" -> "正常";
            default -> "未知";
        };
    }

    /**
     * 判斷是否為低庫存
     *
     * @return 是否低於安全庫存
     */
    public boolean isLowStock() {
        int minStock = safetyStock > 0 ? safetyStock : (product != null ? product.getMinStock() : 0);
        return quantity <= minStock;
    }
}
