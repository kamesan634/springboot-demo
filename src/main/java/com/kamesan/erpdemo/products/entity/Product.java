package com.kamesan.erpdemo.products.entity;

import com.kamesan.erpdemo.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * 商品實體
 *
 * @author Kamesan
 * @version 1.0.0
 */
@Entity
@Table(name = "products")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Product extends BaseEntity {

    /**
     * 商品編號 (SKU)
     */
    @Column(name = "sku", nullable = false, unique = true, length = 50)
    private String sku;

    /**
     * 商品名稱
     */
    @Column(name = "name", nullable = false, length = 200)
    private String name;

    /**
     * 商品說明
     */
    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    /**
     * 商品分類
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id")
    private Category category;

    /**
     * 計量單位
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "unit_id")
    private Unit unit;

    /**
     * 稅別
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tax_type_id")
    private TaxType taxType;

    /**
     * 成本價
     */
    @Column(name = "cost_price", nullable = false, precision = 12, scale = 2)
    @Builder.Default
    private BigDecimal costPrice = BigDecimal.ZERO;

    /**
     * 售價
     */
    @Column(name = "selling_price", nullable = false, precision = 12, scale = 2)
    @Builder.Default
    private BigDecimal sellingPrice = BigDecimal.ZERO;

    /**
     * 會員價
     */
    @Column(name = "member_price", precision = 12, scale = 2)
    private BigDecimal memberPrice;

    /**
     * 最低庫存
     */
    @Column(name = "min_stock", nullable = false)
    @Builder.Default
    private Integer minStock = 0;

    /**
     * 最高庫存
     */
    @Column(name = "max_stock")
    private Integer maxStock;

    /**
     * 是否啟用
     */
    @Column(name = "is_active", nullable = false)
    @Builder.Default
    private Boolean isActive = true;

    /**
     * 是否可銷售
     */
    @Column(name = "is_sellable", nullable = false)
    @Builder.Default
    private Boolean isSellable = true;

    /**
     * 商品條碼列表
     */
    @OneToMany(mappedBy = "product", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<ProductBarcode> barcodes = new ArrayList<>();

    /**
     * 取得分類名稱
     *
     * @return 分類名稱
     */
    public String getCategoryName() {
        return category != null ? category.getName() : "";
    }

    /**
     * 取得單位名稱
     *
     * @return 單位名稱
     */
    public String getUnitName() {
        return unit != null ? unit.getName() : "";
    }
}
