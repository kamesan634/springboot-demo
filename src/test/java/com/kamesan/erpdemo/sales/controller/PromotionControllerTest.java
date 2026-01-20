package com.kamesan.erpdemo.sales.controller;

import com.kamesan.erpdemo.sales.entity.Promotion;
import com.kamesan.erpdemo.sales.service.PromotionService;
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
 * 促銷活動控制器測試
 *
 * @author Kamesan
 * @version 1.0.0
 */
@WebMvcTest(PromotionController.class)
@DisplayName("PromotionController 測試")
class PromotionControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private PromotionService promotionService;

    private Promotion testPromotion;

    @BeforeEach
    void setUp() {
        testPromotion = Promotion.builder()
                .code("PROMO001")
                .name("新年特惠")
                .type(Promotion.PromotionType.DISCOUNT)
                .discountType(Promotion.DiscountType.PERCENTAGE)
                .discountValue(new BigDecimal("0.8"))
                .startDate(LocalDateTime.now().minusDays(5))
                .endDate(LocalDateTime.now().plusDays(25))
                .isActive(true)
                .build();
        ReflectionTestUtils.setField(testPromotion, "id", 1L);
    }

    @Test
    @WithMockUser
    @DisplayName("GET /promotions - 促銷活動列表頁面")
    void list_shouldReturnListPage() throws Exception {
        when(promotionService.findAll(any(Pageable.class)))
                .thenReturn(new PageImpl<>(Arrays.asList(testPromotion)));

        mockMvc.perform(get("/promotions"))
                .andExpect(status().isOk())
                .andExpect(view().name("sales/promotions/list"))
                .andExpect(model().attributeExists("promotions"));
    }

    @Test
    @WithMockUser
    @DisplayName("GET /promotions/new - 新增促銷活動表單")
    void createForm_shouldReturnForm() throws Exception {
        mockMvc.perform(get("/promotions/new"))
                .andExpect(status().isOk())
                .andExpect(view().name("sales/promotions/form"))
                .andExpect(model().attributeExists("promotion"))
                .andExpect(model().attributeExists("types"))
                .andExpect(model().attributeExists("discountTypes"))
                .andExpect(model().attribute("isNew", true));
    }

    @Test
    @WithMockUser
    @DisplayName("GET /promotions/{id}/edit - 編輯促銷活動表單")
    void editForm_whenExists_shouldReturnForm() throws Exception {
        when(promotionService.findById(1L)).thenReturn(Optional.of(testPromotion));

        mockMvc.perform(get("/promotions/1/edit"))
                .andExpect(status().isOk())
                .andExpect(view().name("sales/promotions/form"))
                .andExpect(model().attributeExists("promotion"))
                .andExpect(model().attribute("isNew", false));
    }

    @Test
    @WithMockUser
    @DisplayName("GET /promotions/{id}/edit - 促銷活動不存在時重導向")
    void editForm_whenNotExists_shouldRedirect() throws Exception {
        when(promotionService.findById(99L)).thenReturn(Optional.empty());

        mockMvc.perform(get("/promotions/99/edit"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/promotions"));
    }

    @Test
    @WithMockUser
    @DisplayName("POST /promotions/save - 儲存促銷活動")
    void save_shouldRedirect() throws Exception {
        when(promotionService.existsByCode(anyString())).thenReturn(false);
        when(promotionService.save(any(Promotion.class))).thenReturn(testPromotion);

        mockMvc.perform(post("/promotions/save")
                        .with(csrf())
                        .param("code", "PROMO002")
                        .param("name", "新促銷")
                        .param("type", "DISCOUNT")
                        .param("discountType", "PERCENTAGE")
                        .param("discountValue", "0.9")
                        .param("startDate", LocalDateTime.now().toString())
                        .param("endDate", LocalDateTime.now().plusDays(30).toString()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/promotions"));

        verify(promotionService).save(any(Promotion.class));
    }

    @Test
    @WithMockUser
    @DisplayName("POST /promotions/save - 代碼重複時返回表單")
    void save_duplicateCode_shouldReturnForm() throws Exception {
        when(promotionService.existsByCode("PROMO001")).thenReturn(true);

        mockMvc.perform(post("/promotions/save")
                        .with(csrf())
                        .param("code", "PROMO001")
                        .param("name", "新促銷")
                        .param("type", "DISCOUNT")
                        .param("discountType", "PERCENTAGE")
                        .param("discountValue", "0.9")
                        .param("startDate", LocalDateTime.now().toString())
                        .param("endDate", LocalDateTime.now().plusDays(30).toString()))
                .andExpect(status().isOk())
                .andExpect(view().name("sales/promotions/form"));

        verify(promotionService, never()).save(any(Promotion.class));
    }

    @Test
    @WithMockUser
    @DisplayName("POST /promotions/{id}/delete - 刪除促銷活動")
    void delete_shouldRedirect() throws Exception {
        doNothing().when(promotionService).delete(1L);

        mockMvc.perform(post("/promotions/1/delete").with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/promotions"));

        verify(promotionService).delete(1L);
    }
}
