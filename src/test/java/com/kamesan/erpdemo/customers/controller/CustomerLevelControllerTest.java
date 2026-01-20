package com.kamesan.erpdemo.customers.controller;

import com.kamesan.erpdemo.customers.entity.CustomerLevel;
import com.kamesan.erpdemo.customers.service.CustomerLevelService;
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
import java.util.Arrays;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * 會員等級控制器測試
 *
 * @author Kamesan
 * @version 1.0.0
 */
@WebMvcTest(CustomerLevelController.class)
@DisplayName("CustomerLevelController 測試")
class CustomerLevelControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private CustomerLevelService customerLevelService;

    private CustomerLevel testLevel;

    @BeforeEach
    void setUp() {
        testLevel = CustomerLevel.builder()
                .code("VIP")
                .name("VIP會員")
                .minPoints(1000)
                .discountRate(new BigDecimal("0.9"))
                .build();
        ReflectionTestUtils.setField(testLevel, "id", 1L);
    }

    @Test
    @WithMockUser
    @DisplayName("GET /customer-levels - 會員等級列表頁面")
    void list_shouldReturnListPage() throws Exception {
        when(customerLevelService.findAll(any(Pageable.class)))
                .thenReturn(new PageImpl<>(Arrays.asList(testLevel)));

        mockMvc.perform(get("/customer-levels"))
                .andExpect(status().isOk())
                .andExpect(view().name("customers/levels/list"))
                .andExpect(model().attributeExists("levels"));
    }

    @Test
    @WithMockUser
    @DisplayName("GET /customer-levels/new - 新增會員等級表單")
    void createForm_shouldReturnForm() throws Exception {
        mockMvc.perform(get("/customer-levels/new"))
                .andExpect(status().isOk())
                .andExpect(view().name("customers/levels/form"))
                .andExpect(model().attributeExists("level"))
                .andExpect(model().attribute("isNew", true));
    }

    @Test
    @WithMockUser
    @DisplayName("GET /customer-levels/{id}/edit - 編輯會員等級表單")
    void editForm_whenExists_shouldReturnForm() throws Exception {
        when(customerLevelService.findById(1L)).thenReturn(Optional.of(testLevel));

        mockMvc.perform(get("/customer-levels/1/edit"))
                .andExpect(status().isOk())
                .andExpect(view().name("customers/levels/form"))
                .andExpect(model().attributeExists("level"))
                .andExpect(model().attribute("isNew", false));
    }

    @Test
    @WithMockUser
    @DisplayName("GET /customer-levels/{id}/edit - 會員等級不存在時重導向")
    void editForm_whenNotExists_shouldRedirect() throws Exception {
        when(customerLevelService.findById(99L)).thenReturn(Optional.empty());

        mockMvc.perform(get("/customer-levels/99/edit"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/customer-levels"));
    }

    @Test
    @WithMockUser
    @DisplayName("POST /customer-levels/save - 儲存會員等級")
    void save_shouldRedirect() throws Exception {
        when(customerLevelService.existsByCode(anyString())).thenReturn(false);
        when(customerLevelService.save(any(CustomerLevel.class))).thenReturn(testLevel);

        mockMvc.perform(post("/customer-levels/save")
                        .with(csrf())
                        .param("code", "GOLD")
                        .param("name", "金卡會員")
                        .param("minPoints", "500")
                        .param("discountRate", "0.95"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/customer-levels"));

        verify(customerLevelService).save(any(CustomerLevel.class));
    }

    @Test
    @WithMockUser
    @DisplayName("POST /customer-levels/save - 代碼重複時返回表單")
    void save_duplicateCode_shouldReturnForm() throws Exception {
        when(customerLevelService.existsByCode("VIP")).thenReturn(true);

        mockMvc.perform(post("/customer-levels/save")
                        .with(csrf())
                        .param("code", "VIP")
                        .param("name", "VIP會員")
                        .param("minPoints", "1000")
                        .param("discountRate", "0.9"))
                .andExpect(status().isOk())
                .andExpect(view().name("customers/levels/form"));

        verify(customerLevelService, never()).save(any(CustomerLevel.class));
    }

    @Test
    @WithMockUser
    @DisplayName("POST /customer-levels/{id}/delete - 刪除會員等級")
    void delete_shouldRedirect() throws Exception {
        doNothing().when(customerLevelService).delete(1L);

        mockMvc.perform(post("/customer-levels/1/delete").with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/customer-levels"))
                .andExpect(flash().attributeExists("success"));

        verify(customerLevelService).delete(1L);
    }

    @Test
    @WithMockUser
    @DisplayName("POST /customer-levels/{id}/delete - 刪除失敗時顯示錯誤")
    void delete_whenError_shouldShowError() throws Exception {
        doThrow(new RuntimeException("關聯會員")).when(customerLevelService).delete(1L);

        mockMvc.perform(post("/customer-levels/1/delete").with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/customer-levels"))
                .andExpect(flash().attributeExists("error"));
    }
}
