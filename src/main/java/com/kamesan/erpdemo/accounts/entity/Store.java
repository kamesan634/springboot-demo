package com.kamesan.erpdemo.accounts.entity;

import com.kamesan.erpdemo.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

import java.util.HashSet;
import java.util.Set;

/**
 * 門市/倉庫實體
 *
 * <p>定義系統中的門市或倉庫據點</p>
 *
 * @author Kamesan
 * @version 1.0.0
 */
@Entity
@Table(name = "stores")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Store extends BaseEntity {

    /**
     * 門市類型枚舉
     */
    public enum StoreType {
        /** 總公司 */
        HEADQUARTERS("總公司"),
        /** 門市 */
        STORE("門市"),
        /** 物流中心/倉庫 */
        WAREHOUSE("物流中心");

        private final String text;

        StoreType(String text) {
            this.text = text;
        }

        public String getText() {
            return text;
        }
    }

    /**
     * 門市代碼
     */
    @Column(name = "code", nullable = false, unique = true, length = 20)
    private String code;

    /**
     * 門市名稱
     */
    @Column(name = "name", nullable = false, length = 100)
    private String name;

    /**
     * 門市類型
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "type", nullable = false, length = 20)
    private StoreType type;

    /**
     * 地址
     */
    @Column(name = "address", length = 500)
    private String address;

    /**
     * 電話
     */
    @Column(name = "phone", length = 20)
    private String phone;

    /**
     * 負責人
     */
    @Column(name = "manager", length = 50)
    private String manager;

    /**
     * 是否啟用
     */
    @Column(name = "is_active", nullable = false)
    @Builder.Default
    private Boolean isActive = true;

    /**
     * 門市使用者
     */
    @OneToMany(mappedBy = "store", fetch = FetchType.LAZY)
    @Builder.Default
    private Set<User> users = new HashSet<>();

    /**
     * 取得類型顯示文字
     *
     * @return 類型顯示文字
     */
    public String getTypeText() {
        return switch (type) {
            case HEADQUARTERS -> "總公司";
            case STORE -> "門市";
            case WAREHOUSE -> "物流中心";
        };
    }
}
