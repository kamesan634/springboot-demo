package com.kamesan.erpdemo.products.controller;

import com.kamesan.erpdemo.products.entity.TaxType;
import com.kamesan.erpdemo.products.service.TaxTypeService;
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
 * 稅別控制器測試
 *
 * @author Kamesan
 * @version 1.0.0
 */
@WebMvcTest(TaxTypeController.class)
@DisplayName("TaxTypeController 測試")
class TaxTypeControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private TaxTypeService taxTypeService;

    private TaxType testTaxType;

    @BeforeEach
    void setUp() {
        testTaxType = TaxType.builder()
                .code("TAX5")
                .name("5%營業稅")
                .rate(new BigDecimal("0.05"))
                .build();
        ReflectionTestUtils.setField(testTaxType, "id", 1L);
    }

    @Test
    @WithMockUser
    @DisplayName("GET /tax-types - 稅別列表頁面")
    void list_shouldReturnListPage() throws Exception {
        when(taxTypeService.findAll(any(Pageable.class)))
                .thenReturn(new PageImpl<>(Arrays.asList(testTaxType)));

        mockMvc.perform(get("/tax-types"))
                .andExpect(status().isOk())
                .andExpect(view().name("products/tax-types/list"))
                .andExpect(model().attributeExists("taxTypes"));
    }

    @Test
    @WithMockUser
    @DisplayName("GET /tax-types/new - 新增稅別表單")
    void createForm_shouldReturnForm() throws Exception {
        mockMvc.perform(get("/tax-types/new"))
                .andExpect(status().isOk())
                .andExpect(view().name("products/tax-types/form"))
                .andExpect(model().attributeExists("taxType"))
                .andExpect(model().attribute("isNew", true));
    }

    @Test
    @WithMockUser
    @DisplayName("GET /tax-types/{id}/edit - 編輯稅別表單")
    void editForm_whenExists_shouldReturnForm() throws Exception {
        when(taxTypeService.findById(1L)).thenReturn(Optional.of(testTaxType));

        mockMvc.perform(get("/tax-types/1/edit"))
                .andExpect(status().isOk())
                .andExpect(view().name("products/tax-types/form"))
                .andExpect(model().attributeExists("taxType"))
                .andExpect(model().attribute("isNew", false));
    }

    @Test
    @WithMockUser
    @DisplayName("GET /tax-types/{id}/edit - 稅別不存在時重導向")
    void editForm_whenNotExists_shouldRedirect() throws Exception {
        when(taxTypeService.findById(99L)).thenReturn(Optional.empty());

        mockMvc.perform(get("/tax-types/99/edit"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/tax-types"));
    }

    @Test
    @WithMockUser
    @DisplayName("POST /tax-types/save - 儲存稅別")
    void save_shouldRedirect() throws Exception {
        when(taxTypeService.existsByCode(anyString())).thenReturn(false);
        when(taxTypeService.save(any(TaxType.class))).thenReturn(testTaxType);

        mockMvc.perform(post("/tax-types/save")
                        .with(csrf())
                        .param("code", "TAX10")
                        .param("name", "10%營業稅")
                        .param("rate", "0.10"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/tax-types"));

        verify(taxTypeService).save(any(TaxType.class));
    }

    @Test
    @WithMockUser
    @DisplayName("POST /tax-types/save - 代碼重複時返回表單")
    void save_duplicateCode_shouldReturnForm() throws Exception {
        when(taxTypeService.existsByCode("TAX5")).thenReturn(true);

        mockMvc.perform(post("/tax-types/save")
                        .with(csrf())
                        .param("code", "TAX5")
                        .param("name", "5%營業稅")
                        .param("rate", "0.05"))
                .andExpect(status().isOk())
                .andExpect(view().name("products/tax-types/form"));

        verify(taxTypeService, never()).save(any(TaxType.class));
    }

    @Test
    @WithMockUser
    @DisplayName("POST /tax-types/{id}/delete - 刪除稅別")
    void delete_shouldRedirect() throws Exception {
        doNothing().when(taxTypeService).delete(1L);

        mockMvc.perform(post("/tax-types/1/delete").with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/tax-types"))
                .andExpect(flash().attributeExists("success"));

        verify(taxTypeService).delete(1L);
    }

    @Test
    @WithMockUser
    @DisplayName("POST /tax-types/{id}/delete - 刪除失敗時顯示錯誤")
    void delete_whenError_shouldShowError() throws Exception {
        doThrow(new RuntimeException("關聯商品")).when(taxTypeService).delete(1L);

        mockMvc.perform(post("/tax-types/1/delete").with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/tax-types"))
                .andExpect(flash().attributeExists("error"));
    }
}
