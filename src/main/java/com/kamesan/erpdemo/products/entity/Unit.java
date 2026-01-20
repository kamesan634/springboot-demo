package com.kamesan.erpdemo.products.entity;

import com.kamesan.erpdemo.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

/**
 * 計量單位實體
 *
 * @author Kamesan
 * @version 1.0.0
 */
@Entity
@Table(name = "units")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Unit extends BaseEntity {

    /**
     * 單位代碼
     */
    @Column(name = "code", nullable = false, unique = true, length = 20)
    private String code;

    /**
     * 單位名稱
     */
    @Column(name = "name", nullable = false, length = 50)
    private String name;

    /**
     * 說明
     */
    @Column(name = "description", length = 200)
    private String description;

    /**
     * 是否啟用
     */
    @Column(name = "is_active", nullable = false)
    @Builder.Default
    private Boolean isActive = true;
}
