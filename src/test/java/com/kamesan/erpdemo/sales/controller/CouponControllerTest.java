package com.kamesan.erpdemo.sales.controller;

import com.kamesan.erpdemo.sales.entity.Coupon;
import com.kamesan.erpdemo.sales.service.CouponService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * 優惠券控制器測試
 *
 * @author Kamesan
 * @version 1.0.0
 */
@WebMvcTest(CouponController.class)
@DisplayName("CouponController 測試")
class CouponControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private CouponService couponService;

    private Coupon testCoupon;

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
    }

    @Test
    @WithMockUser
    @DisplayName("GET /coupons - 優惠券列表頁面")
    void list_shouldReturnListPage() throws Exception {
        when(couponService.findAll(any(Pageable.class)))
                .thenReturn(new PageImpl<>(Arrays.asList(testCoupon)));

        mockMvc.perform(get("/coupons"))
                .andExpect(status().isOk())
                .andExpect(view().name("sales/coupons/list"))
                .andExpect(model().attributeExists("coupons"));
    }

    @Test
    @WithMockUser
    @DisplayName("GET /coupons/new - 新增優惠券表單")
    void createForm_shouldReturnForm() throws Exception {
        mockMvc.perform(get("/coupons/new"))
                .andExpect(status().isOk())
                .andExpect(view().name("sales/coupons/form"))
                .andExpect(model().attributeExists("coupon"))
                .andExpect(model().attributeExists("discountTypes"))
                .andExpect(model().attribute("isNew", true));
    }

    @Test
    @WithMockUser
    @DisplayName("GET /coupons/{id}/edit - 編輯優惠券表單")
    void editForm_whenExists_shouldReturnForm() throws Exception {
        when(couponService.findById(1L)).thenReturn(Optional.of(testCoupon));

        mockMvc.perform(get("/coupons/1/edit"))
                .andExpect(status().isOk())
                .andExpect(view().name("sales/coupons/form"))
                .andExpect(model().attributeExists("coupon"))
                .andExpect(model().attribute("isNew", false));
    }

    @Test
    @WithMockUser
    @DisplayName("GET /coupons/{id}/edit - 優惠券不存在時重導向")
    void editForm_whenNotExists_shouldRedirect() throws Exception {
        when(couponService.findById(99L)).thenReturn(Optional.empty());

        mockMvc.perform(get("/coupons/99/edit"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/coupons"));
    }

    @Test
    @WithMockUser
    @DisplayName("POST /coupons/save - 儲存優惠券")
    void save_shouldRedirect() throws Exception {
        when(couponService.existsByCode(anyString())).thenReturn(false);
        when(couponService.save(any(Coupon.class))).thenReturn(testCoupon);

        mockMvc.perform(post("/coupons/save")
                        .with(csrf())
                        .param("code", "COUPON002")
                        .param("name", "新優惠券")
                        .param("discountType", "FIXED")
                        .param("discountValue", "100")
                        .param("minPurchase", "500")
                        .param("startDate", LocalDateTime.now().toString())
                        .param("endDate", LocalDateTime.now().plusDays(30).toString()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/coupons"));

        verify(couponService).save(any(Coupon.class));
    }

    @Test
    @WithMockUser
    @DisplayName("POST /coupons/save - 代碼重複時返回表單")
    void save_duplicateCode_shouldReturnForm() throws Exception {
        when(couponService.existsByCode("COUPON001")).thenReturn(true);

        mockMvc.perform(post("/coupons/save")
                        .with(csrf())
                        .param("code", "COUPON001")
                        .param("name", "新優惠券")
                        .param("discountType", "FIXED")
                        .param("discountValue", "100")
                        .param("minPurchase", "500")
                        .param("startDate", LocalDateTime.now().toString())
                        .param("endDate", LocalDateTime.now().plusDays(30).toString()))
                .andExpect(status().isOk())
                .andExpect(view().name("sales/coupons/form"));

        verify(couponService, never()).save(any(Coupon.class));
    }

    @Test
    @WithMockUser
    @DisplayName("POST /coupons/{id}/delete - 刪除優惠券")
    void delete_shouldRedirect() throws Exception {
        doNothing().when(couponService).delete(1L);

        mockMvc.perform(post("/coupons/1/delete").with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/coupons"));

        verify(couponService).delete(1L);
    }
}
