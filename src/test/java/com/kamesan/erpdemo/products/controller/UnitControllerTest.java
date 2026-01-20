package com.kamesan.erpdemo.products.controller;

import com.kamesan.erpdemo.products.entity.Unit;
import com.kamesan.erpdemo.products.service.UnitService;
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
 * 計量單位控制器測試
 *
 * @author Kamesan
 * @version 1.0.0
 */
@WebMvcTest(UnitController.class)
@DisplayName("UnitController 測試")
class UnitControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private UnitService unitService;

    private Unit testUnit;

    @BeforeEach
    void setUp() {
        testUnit = Unit.builder()
                .code("PCS")
                .name("個")
                .build();
        ReflectionTestUtils.setField(testUnit, "id", 1L);
    }

    @Test
    @WithMockUser
    @DisplayName("GET /units - 單位列表頁面")
    void list_shouldReturnListPage() throws Exception {
        when(unitService.findAll(any(Pageable.class)))
                .thenReturn(new PageImpl<>(Arrays.asList(testUnit)));

        mockMvc.perform(get("/units"))
                .andExpect(status().isOk())
                .andExpect(view().name("products/units/list"))
                .andExpect(model().attributeExists("units"));
    }

    @Test
    @WithMockUser
    @DisplayName("GET /units/new - 新增單位表單")
    void createForm_shouldReturnForm() throws Exception {
        mockMvc.perform(get("/units/new"))
                .andExpect(status().isOk())
                .andExpect(view().name("products/units/form"))
                .andExpect(model().attributeExists("unit"))
                .andExpect(model().attribute("isNew", true));
    }

    @Test
    @WithMockUser
    @DisplayName("GET /units/{id}/edit - 編輯單位表單")
    void editForm_whenExists_shouldReturnForm() throws Exception {
        when(unitService.findById(1L)).thenReturn(Optional.of(testUnit));

        mockMvc.perform(get("/units/1/edit"))
                .andExpect(status().isOk())
                .andExpect(view().name("products/units/form"))
                .andExpect(model().attributeExists("unit"))
                .andExpect(model().attribute("isNew", false));
    }

    @Test
    @WithMockUser
    @DisplayName("GET /units/{id}/edit - 單位不存在時重導向")
    void editForm_whenNotExists_shouldRedirect() throws Exception {
        when(unitService.findById(99L)).thenReturn(Optional.empty());

        mockMvc.perform(get("/units/99/edit"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/units"));
    }

    @Test
    @WithMockUser
    @DisplayName("POST /units/save - 儲存單位")
    void save_shouldRedirect() throws Exception {
        when(unitService.existsByCode(anyString())).thenReturn(false);
        when(unitService.save(any(Unit.class))).thenReturn(testUnit);

        mockMvc.perform(post("/units/save")
                        .with(csrf())
                        .param("code", "BOX")
                        .param("name", "箱"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/units"));

        verify(unitService).save(any(Unit.class));
    }

    @Test
    @WithMockUser
    @DisplayName("POST /units/save - 代碼重複時返回表單")
    void save_duplicateCode_shouldReturnForm() throws Exception {
        when(unitService.existsByCode("PCS")).thenReturn(true);

        mockMvc.perform(post("/units/save")
                        .with(csrf())
                        .param("code", "PCS")
                        .param("name", "個"))
                .andExpect(status().isOk())
                .andExpect(view().name("products/units/form"));

        verify(unitService, never()).save(any(Unit.class));
    }

    @Test
    @WithMockUser
    @DisplayName("POST /units/{id}/delete - 刪除單位")
    void delete_shouldRedirect() throws Exception {
        doNothing().when(unitService).delete(1L);

        mockMvc.perform(post("/units/1/delete").with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/units"))
                .andExpect(flash().attributeExists("success"));

        verify(unitService).delete(1L);
    }

    @Test
    @WithMockUser
    @DisplayName("POST /units/{id}/delete - 刪除失敗時顯示錯誤")
    void delete_whenError_shouldShowError() throws Exception {
        doThrow(new RuntimeException("關聯商品")).when(unitService).delete(1L);

        mockMvc.perform(post("/units/1/delete").with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/units"))
                .andExpect(flash().attributeExists("error"));
    }
}
