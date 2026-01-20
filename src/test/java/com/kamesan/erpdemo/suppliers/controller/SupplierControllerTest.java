package com.kamesan.erpdemo.suppliers.controller;

import com.kamesan.erpdemo.suppliers.entity.Supplier;
import com.kamesan.erpdemo.suppliers.service.SupplierService;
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

import java.util.Arrays;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * 供應商控制器測試
 *
 * @author Kamesan
 * @version 1.0.0
 */
@WebMvcTest(SupplierController.class)
@DisplayName("SupplierController 測試")
class SupplierControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private SupplierService supplierService;

    private Supplier testSupplier;

    @BeforeEach
    void setUp() {
        testSupplier = Supplier.builder()
                .code("SUP001")
                .name("測試供應商")
                .isActive(true)
                .build();
        ReflectionTestUtils.setField(testSupplier, "id", 1L);
    }

    @Test
    @WithMockUser
    @DisplayName("GET /suppliers - 供應商列表頁面")
    void list_shouldReturnListPage() throws Exception {
        when(supplierService.findAll(any(Pageable.class)))
                .thenReturn(new PageImpl<>(Arrays.asList(testSupplier)));

        mockMvc.perform(get("/suppliers"))
                .andExpect(status().isOk())
                .andExpect(view().name("suppliers/list"))
                .andExpect(model().attributeExists("suppliers"));
    }

    @Test
    @WithMockUser
    @DisplayName("GET /suppliers - 搜尋供應商")
    void list_withKeyword_shouldSearch() throws Exception {
        when(supplierService.search(eq("test"), any(Pageable.class)))
                .thenReturn(new PageImpl<>(Arrays.asList(testSupplier)));

        mockMvc.perform(get("/suppliers").param("keyword", "test"))
                .andExpect(status().isOk())
                .andExpect(view().name("suppliers/list"))
                .andExpect(model().attribute("keyword", "test"));

        verify(supplierService).search(eq("test"), any(Pageable.class));
    }

    @Test
    @WithMockUser
    @DisplayName("GET /suppliers/new - 新增供應商表單")
    void createForm_shouldReturnForm() throws Exception {
        mockMvc.perform(get("/suppliers/new"))
                .andExpect(status().isOk())
                .andExpect(view().name("suppliers/form"))
                .andExpect(model().attributeExists("supplier"))
                .andExpect(model().attribute("isNew", true));
    }

    @Test
    @WithMockUser
    @DisplayName("GET /suppliers/{id}/edit - 編輯供應商表單")
    void editForm_whenExists_shouldReturnForm() throws Exception {
        when(supplierService.findById(1L)).thenReturn(Optional.of(testSupplier));

        mockMvc.perform(get("/suppliers/1/edit"))
                .andExpect(status().isOk())
                .andExpect(view().name("suppliers/form"))
                .andExpect(model().attributeExists("supplier"))
                .andExpect(model().attribute("isNew", false));
    }

    @Test
    @WithMockUser
    @DisplayName("GET /suppliers/{id}/edit - 供應商不存在時重導向")
    void editForm_whenNotExists_shouldRedirect() throws Exception {
        when(supplierService.findById(99L)).thenReturn(Optional.empty());

        mockMvc.perform(get("/suppliers/99/edit"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/suppliers"));
    }

    @Test
    @WithMockUser
    @DisplayName("POST /suppliers/save - 儲存新供應商")
    void save_newSupplier_shouldRedirect() throws Exception {
        when(supplierService.existsByCode(anyString())).thenReturn(false);
        when(supplierService.save(any(Supplier.class))).thenReturn(testSupplier);

        mockMvc.perform(post("/suppliers/save")
                        .with(csrf())
                        .param("code", "SUP002")
                        .param("name", "新供應商"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/suppliers"));

        verify(supplierService).save(any(Supplier.class));
    }

    @Test
    @WithMockUser
    @DisplayName("POST /suppliers/save - 代碼重複時返回表單")
    void save_duplicateCode_shouldReturnForm() throws Exception {
        when(supplierService.existsByCode("SUP001")).thenReturn(true);

        mockMvc.perform(post("/suppliers/save")
                        .with(csrf())
                        .param("code", "SUP001")
                        .param("name", "測試供應商"))
                .andExpect(status().isOk())
                .andExpect(view().name("suppliers/form"));

        verify(supplierService, never()).save(any(Supplier.class));
    }

    @Test
    @WithMockUser
    @DisplayName("POST /suppliers/{id}/delete - 刪除供應商")
    void delete_shouldRedirect() throws Exception {
        doNothing().when(supplierService).delete(1L);

        mockMvc.perform(post("/suppliers/1/delete").with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/suppliers"));

        verify(supplierService).delete(1L);
    }

    @Test
    @WithMockUser
    @DisplayName("POST /suppliers/{id}/delete - 刪除失敗時顯示錯誤")
    void delete_whenError_shouldShowError() throws Exception {
        doThrow(new RuntimeException("關聯採購單")).when(supplierService).delete(1L);

        mockMvc.perform(post("/suppliers/1/delete").with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/suppliers"))
                .andExpect(flash().attributeExists("error"));
    }
}
