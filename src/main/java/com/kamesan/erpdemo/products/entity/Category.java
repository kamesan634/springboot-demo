package com.kamesan.erpdemo.products.entity;

import com.kamesan.erpdemo.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

/**
 * 商品分類實體
 *
 * <p>支援多層級分類結構</p>
 *
 * @author Kamesan
 * @version 1.0.0
 */
@Entity
@Table(name = "categories")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Category extends BaseEntity {

    /**
     * 分類代碼
     */
    @Column(name = "code", nullable = false, unique = true, length = 20)
    private String code;

    /**
     * 分類名稱
     */
    @Column(name = "name", nullable = false, length = 100)
    private String name;

    /**
     * 父分類
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "parent_id")
    private Category parent;

    /**
     * 子分類列表
     */
    @OneToMany(mappedBy = "parent", fetch = FetchType.LAZY)
    @Builder.Default
    private List<Category> children = new ArrayList<>();

    /**
     * 層級（1為頂層）
     */
    @Column(name = "level", nullable = false)
    @Builder.Default
    private Integer level = 1;

    /**
     * 排序順序
     */
    @Column(name = "sort_order", nullable = false)
    @Builder.Default
    private Integer sortOrder = 0;

    /**
     * 說明
     */
    @Column(name = "description", length = 500)
    private String description;

    /**
     * 是否啟用
     */
    @Column(name = "is_active", nullable = false)
    @Builder.Default
    private Boolean isActive = true;

    /**
     * 所屬商品列表
     */
    @OneToMany(mappedBy = "category", fetch = FetchType.LAZY)
    @Builder.Default
    private List<Product> products = new ArrayList<>();
}
