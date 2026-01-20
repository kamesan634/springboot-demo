package com.kamesan.erpdemo.accounts.entity;

import com.kamesan.erpdemo.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

/**
 * 使用者實體
 *
 * <p>系統使用者資料，包含帳號、密碼、角色等資訊</p>
 *
 * @author Kamesan
 * @version 1.0.0
 */
@Entity
@Table(name = "users")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class User extends BaseEntity {

    /**
     * 帳號
     */
    @Column(name = "username", nullable = false, unique = true, length = 50)
    private String username;

    /**
     * 密碼（已加密）
     */
    @Column(name = "password", nullable = false, length = 255)
    private String password;

    /**
     * 姓名
     */
    @Column(name = "name", nullable = false, length = 100)
    private String name;

    /**
     * Email
     */
    @Column(name = "email", length = 100)
    private String email;

    /**
     * 電話
     */
    @Column(name = "phone", length = 20)
    private String phone;

    /**
     * 是否啟用
     */
    @Column(name = "is_active", nullable = false)
    @Builder.Default
    private Boolean isActive = true;

    /**
     * 是否鎖定
     */
    @Column(name = "is_locked", nullable = false)
    @Builder.Default
    private Boolean isLocked = false;

    /**
     * 登入失敗次數
     */
    @Column(name = "failed_attempts", nullable = false)
    @Builder.Default
    private Integer failedAttempts = 0;

    /**
     * 鎖定時間
     */
    @Column(name = "locked_until")
    private LocalDateTime lockedUntil;

    /**
     * 最後登入時間
     */
    @Column(name = "last_login_at")
    private LocalDateTime lastLoginAt;

    /**
     * 最後登入 IP
     */
    @Column(name = "last_login_ip", length = 50)
    private String lastLoginIp;

    /**
     * 所屬角色
     */
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "role_id", nullable = false)
    private Role role;

    /**
     * 所屬門市
     */
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "store_id")
    private Store store;

    /**
     * 檢查帳號是否已鎖定
     *
     * @return 是否鎖定
     */
    public boolean isAccountLocked() {
        if (isLocked && lockedUntil != null) {
            if (LocalDateTime.now().isAfter(lockedUntil)) {
                // 鎖定時間已過，自動解鎖
                return false;
            }
            return true;
        }
        return isLocked;
    }
}
