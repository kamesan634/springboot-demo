package com.kamesan.erpdemo.customers.entity;

import com.kamesan.erpdemo.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 客戶/會員實體
 *
 * @author Kamesan
 * @version 1.0.0
 */
@Entity
@Table(name = "customers")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Customer extends BaseEntity {

    /**
     * 性別枚舉
     */
    public enum Gender {
        MALE("男"),
        FEMALE("女"),
        OTHER("其他");

        private final String text;

        Gender(String text) {
            this.text = text;
        }

        public String getText() {
            return text;
        }
    }

    /**
     * 會員編號
     */
    @Column(name = "member_no", nullable = false, unique = true, length = 20)
    private String memberNo;

    /**
     * 姓名
     */
    @Column(name = "name", nullable = false, length = 100)
    private String name;

    /**
     * 電話
     */
    @Column(name = "phone", length = 20)
    private String phone;

    /**
     * Email
     */
    @Column(name = "email", length = 100)
    private String email;

    /**
     * 性別
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "gender", length = 10)
    private Gender gender;

    /**
     * 生日
     */
    @Column(name = "birthday")
    private LocalDate birthday;

    /**
     * 地址
     */
    @Column(name = "address", length = 500)
    private String address;

    /**
     * 會員等級
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "level_id")
    private CustomerLevel level;

    /**
     * 目前積分
     */
    @Column(name = "points", nullable = false)
    @Builder.Default
    private Integer points = 0;

    /**
     * 累計積分
     */
    @Column(name = "total_points", nullable = false)
    @Builder.Default
    private Integer totalPoints = 0;

    /**
     * 累計消費金額
     */
    @Column(name = "total_consumption", nullable = false, precision = 12, scale = 2)
    @Builder.Default
    private BigDecimal totalConsumption = BigDecimal.ZERO;

    /**
     * 備註
     */
    @Column(name = "note", columnDefinition = "TEXT")
    private String note;

    /**
     * 是否啟用
     */
    @Column(name = "is_active", nullable = false)
    @Builder.Default
    private Boolean isActive = true;

    /**
     * 取得等級名稱
     *
     * @return 等級名稱
     */
    public String getLevelName() {
        return level != null ? level.getName() : "";
    }

    /**
     * 取得性別文字
     *
     * @return 性別文字
     */
    public String getGenderText() {
        if (gender == null) return "";
        return switch (gender) {
            case MALE -> "男";
            case FEMALE -> "女";
            case OTHER -> "其他";
        };
    }
}
