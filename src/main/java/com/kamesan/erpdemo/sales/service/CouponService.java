package com.kamesan.erpdemo.sales.service;

import com.kamesan.erpdemo.sales.entity.Coupon;
import com.kamesan.erpdemo.sales.repository.CouponRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * 優惠券服務層
 *
 * @author Kamesan
 * @version 1.0.0
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CouponService {

    private final CouponRepository couponRepository;

    /**
     * 分頁查詢所有優惠券
     */
    @Transactional(readOnly = true)
    public Page<Coupon> findAll(Pageable pageable) {
        return couponRepository.findAll(pageable);
    }

    /**
     * 查詢可用的優惠券
     */
    @Transactional(readOnly = true)
    public List<Coupon> findAvailableCoupons() {
        return couponRepository.findAvailableCoupons();
    }

    /**
     * 根據 ID 查詢
     */
    @Transactional(readOnly = true)
    public Optional<Coupon> findById(Long id) {
        return couponRepository.findById(id);
    }

    /**
     * 根據代碼查詢
     */
    @Transactional(readOnly = true)
    public Optional<Coupon> findByCode(String code) {
        return couponRepository.findByCode(code);
    }

    /**
     * 儲存優惠券
     */
    @Transactional
    public Coupon save(Coupon coupon) {
        log.info("儲存優惠券: {}", coupon.getCode());
        return couponRepository.save(coupon);
    }

    /**
     * 刪除優惠券
     */
    @Transactional
    public void delete(Long id) {
        log.info("刪除優惠券: {}", id);
        couponRepository.deleteById(id);
    }

    /**
     * 檢查代碼是否存在
     */
    public boolean existsByCode(String code) {
        return couponRepository.existsByCode(code);
    }

    /**
     * 使用優惠券
     */
    @Transactional
    public Coupon useCoupon(String code) {
        Coupon coupon = couponRepository.findByCode(code)
                .orElseThrow(() -> new RuntimeException("找不到該優惠券"));

        if (!coupon.isAvailable()) {
            throw new RuntimeException("此優惠券無法使用");
        }

        coupon.setUsageCount(coupon.getUsageCount() + 1);
        return couponRepository.save(coupon);
    }
}
