package com.kamesan.erpdemo.sales.repository;

import com.kamesan.erpdemo.sales.entity.Promotion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * 促銷活動資料存取層
 *
 * @author Kamesan
 * @version 1.0.0
 */
@Repository
public interface PromotionRepository extends JpaRepository<Promotion, Long> {

    /**
     * 根據促銷代碼查詢
     *
     * @param code 促銷代碼
     * @return 促銷活動（如存在）
     */
    Optional<Promotion> findByCode(String code);

    /**
     * 檢查促銷代碼是否存在
     *
     * @param code 促銷代碼
     * @return 是否存在
     */
    boolean existsByCode(String code);

    /**
     * 查詢所有啟用的促銷活動
     *
     * @return 啟用的促銷活動列表
     */
    List<Promotion> findByIsActiveTrueOrderByStartDateDesc();

    /**
     * 查詢進行中的促銷活動
     *
     * @param now 當前時間
     * @return 進行中的促銷活動列表
     */
    @Query("SELECT p FROM Promotion p WHERE p.isActive = true AND p.startDate <= :now AND p.endDate >= :now ORDER BY p.startDate")
    List<Promotion> findActivePromotions(@Param("now") LocalDateTime now);

    /**
     * 根據名稱模糊查詢
     *
     * @param name 名稱關鍵字
     * @return 促銷活動列表
     */
    List<Promotion> findByNameContaining(String name);

    /**
     * 根據促銷類型查詢
     *
     * @param type 促銷類型
     * @return 促銷活動列表
     */
    List<Promotion> findByTypeOrderByStartDateDesc(Promotion.PromotionType type);
}
