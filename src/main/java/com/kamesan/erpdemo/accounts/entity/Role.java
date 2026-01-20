package com.kamesan.erpdemo.accounts.entity;

import com.kamesan.erpdemo.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

import java.util.HashSet;
import java.util.Set;

/**
 * 角色實體
 *
 * <p>定義系統中的角色，如管理員、店長、收銀員等</p>
 *
 * @author Kamesan
 * @version 1.0.0
 */
@Entity
@Table(name = "roles")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Role extends BaseEntity {

    /**
     * 角色代碼
     *
     * <p>唯一識別碼，如 ADMIN、MANAGER、CASHIER</p>
     */
    @Column(name = "code", nullable = false, unique = true, length = 50)
    private String code;

    /**
     * 角色名稱
     *
     * <p>顯示名稱，如「系統管理員」、「門市店長」</p>
     */
    @Column(name = "name", nullable = false, length = 100)
    private String name;

    /**
     * 角色說明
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
     * 角色權限
     *
     * <p>以逗號分隔的權限列表</p>
     */
    @Column(name = "permissions", length = 2000)
    private String permissions;

    /**
     * 擁有此角色的使用者
     */
    @OneToMany(mappedBy = "role", fetch = FetchType.LAZY)
    @Builder.Default
    private Set<User> users = new HashSet<>();
}
