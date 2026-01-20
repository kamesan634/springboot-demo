package com.kamesan.erpdemo.sales.service;

import com.kamesan.erpdemo.sales.entity.Coupon;
import com.kamesan.erpdemo.sales.repository.CouponRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * 優惠券服務層測試
 *
 * @author Kamesan
 * @version 1.0.0
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("CouponService 單元測試")
class CouponServiceTest {

    @Mock
    private CouponRepository couponRepository;

    @InjectMocks
    private CouponService couponService;

    private Coupon testCoupon;
    private Pageable pageable;

    @BeforeEach
    void setUp() {
        testCoupon = Coupon.builder()
                .code("COUPON001")
                .name("新會員優惠")
                .discountType(Coupon.DiscountType.FIXED)
                .discountValue(new BigDecimal("100.00"))
                .minPurchase(new BigDecimal("500.00"))
                .startDate(LocalDateTime.now().minusDays(5))
                .endDate(LocalDateTime.now().plusDays(25))
                .isActive(true)
                .build();
        ReflectionTestUtils.setField(testCoupon, "id", 1L);
        pageable = PageRequest.of(0, 10);
    }

    @Test
    @DisplayName("查詢所有優惠券 - 成功返回分頁結果")
    void findAll_shouldReturnPageOfCoupons() {
        // Given
        Page<Coupon> expectedPage = new PageImpl<>(Arrays.asList(testCoupon), pageable, 1);
        when(couponRepository.findAll(pageable)).thenReturn(expectedPage);

        // When
        Page<Coupon> result = couponService.findAll(pageable);

        // Then
        assertThat(result.getContent()).hasSize(1);
    }

    @Test
    @DisplayName("根據 ID 查詢 - 存在時返回優惠券")
    void findById_whenExists_shouldReturnCoupon() {
        // Given
        when(couponRepository.findById(1L)).thenReturn(Optional.of(testCoupon));

        // When
        Optional<Coupon> result = couponService.findById(1L);

        // Then
        assertThat(result).isPresent();
        assertThat(result.get().getName()).isEqualTo("新會員優惠");
    }

    @Test
    @DisplayName("根據代碼查詢 - 存在時返回優惠券")
    void findByCode_whenExists_shouldReturnCoupon() {
        // Given
        when(couponRepository.findByCode("COUPON001")).thenReturn(Optional.of(testCoupon));

        // When
        Optional<Coupon> result = couponService.findByCode("COUPON001");

        // Then
        assertThat(result).isPresent();
    }

    @Test
    @DisplayName("查詢可用優惠券 - 返回可用的優惠券列表")
    void findAvailableCoupons_shouldReturnAvailableCoupons() {
        // Given
        when(couponRepository.findAvailableCoupons()).thenReturn(Arrays.asList(testCoupon));

        // When
        List<Coupon> result = couponService.findAvailableCoupons();

        // Then
        assertThat(result).hasSize(1);
    }

    @Test
    @DisplayName("儲存優惠券 - 成功儲存並返回")
    void save_shouldSaveAndReturnCoupon() {
        // Given
        when(couponRepository.save(any(Coupon.class))).thenReturn(testCoupon);

        // When
        Coupon result = couponService.save(testCoupon);

        // Then
        assertThat(result.getCode()).isEqualTo("COUPON001");
    }

    @Test
    @DisplayName("刪除優惠券 - 成功刪除")
    void delete_shouldDeleteCoupon() {
        // Given
        doNothing().when(couponRepository).deleteById(1L);

        // When
        couponService.delete(1L);

        // Then
        verify(couponRepository, times(1)).deleteById(1L);
    }

    @Test
    @DisplayName("檢查代碼是否存在 - 存在時返回 true")
    void existsByCode_whenExists_shouldReturnTrue() {
        // Given
        when(couponRepository.existsByCode("COUPON001")).thenReturn(true);

        // When
        boolean result = couponService.existsByCode("COUPON001");

        // Then
        assertThat(result).isTrue();
    }
}
