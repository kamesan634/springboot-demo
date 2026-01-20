package com.kamesan.erpdemo.sales.repository;

import com.kamesan.erpdemo.sales.entity.Coupon;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 優惠券資料存取層
 *
 * @author Kamesan
 * @version 1.0.0
 */
@Repository
public interface CouponRepository extends JpaRepository<Coupon, Long> {

    /**
     * 根據代碼查詢
     *
     * @param code 優惠券代碼
     * @return 優惠券（如存在）
     */
    Optional<Coupon> findByCode(String code);

    /**
     * 檢查代碼是否存在
     *
     * @param code 優惠券代碼
     * @return 是否存在
     */
    boolean existsByCode(String code);

    /**
     * 查詢可用的優惠券
     *
     * @return 可用的優惠券列表
     */
    @Query("SELECT c FROM Coupon c WHERE c.isActive = true AND c.startDate <= CURRENT_TIMESTAMP AND c.endDate >= CURRENT_TIMESTAMP AND (c.usageLimit IS NULL OR c.usageCount < c.usageLimit)")
    List<Coupon> findAvailableCoupons();
}
