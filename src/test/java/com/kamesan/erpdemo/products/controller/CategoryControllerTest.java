package com.kamesan.erpdemo.products.controller;

import com.kamesan.erpdemo.products.entity.Category;
import com.kamesan.erpdemo.products.service.CategoryService;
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
import java.util.Collections;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * 商品分類控制器測試
 *
 * @author Kamesan
 * @version 1.0.0
 */
@WebMvcTest(CategoryController.class)
@DisplayName("CategoryController 測試")
class CategoryControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private CategoryService categoryService;

    private Category testCategory;

    @BeforeEach
    void setUp() {
        testCategory = Category.builder()
                .code("CAT001")
                .name("電子產品")
                .sortOrder(1)
                .build();
        ReflectionTestUtils.setField(testCategory, "id", 1L);
    }

    @Test
    @WithMockUser
    @DisplayName("GET /categories - 分類列表頁面")
    void list_shouldReturnListPage() throws Exception {
        when(categoryService.findAll(any(Pageable.class)))
                .thenReturn(new PageImpl<>(Arrays.asList(testCategory)));
        when(categoryService.findTopLevel()).thenReturn(Collections.emptyList());

        mockMvc.perform(get("/categories"))
                .andExpect(status().isOk())
                .andExpect(view().name("products/categories/list"))
                .andExpect(model().attributeExists("categories"))
                .andExpect(model().attributeExists("topLevelCategories"));
    }

    @Test
    @WithMockUser
    @DisplayName("GET /categories/new - 新增分類表單")
    void createForm_shouldReturnForm() throws Exception {
        when(categoryService.findTopLevel()).thenReturn(Collections.emptyList());

        mockMvc.perform(get("/categories/new"))
                .andExpect(status().isOk())
                .andExpect(view().name("products/categories/form"))
                .andExpect(model().attributeExists("category"))
                .andExpect(model().attributeExists("parentCategories"))
                .andExpect(model().attribute("isNew", true));
    }

    @Test
    @WithMockUser
    @DisplayName("GET /categories/{id}/edit - 編輯分類表單")
    void editForm_whenExists_shouldReturnForm() throws Exception {
        when(categoryService.findById(1L)).thenReturn(Optional.of(testCategory));
        when(categoryService.findTopLevel()).thenReturn(Collections.emptyList());

        mockMvc.perform(get("/categories/1/edit"))
                .andExpect(status().isOk())
                .andExpect(view().name("products/categories/form"))
                .andExpect(model().attributeExists("category"))
                .andExpect(model().attribute("isNew", false));
    }

    @Test
    @WithMockUser
    @DisplayName("GET /categories/{id}/edit - 分類不存在時重導向")
    void editForm_whenNotExists_shouldRedirect() throws Exception {
        when(categoryService.findById(99L)).thenReturn(Optional.empty());

        mockMvc.perform(get("/categories/99/edit"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/categories"));
    }

    @Test
    @WithMockUser
    @DisplayName("POST /categories/save - 儲存分類")
    void save_shouldRedirect() throws Exception {
        when(categoryService.existsByCode(anyString())).thenReturn(false);
        when(categoryService.save(any(Category.class))).thenReturn(testCategory);

        mockMvc.perform(post("/categories/save")
                        .with(csrf())
                        .param("code", "CAT002")
                        .param("name", "新分類")
                        .param("sortOrder", "1"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/categories"));

        verify(categoryService).save(any(Category.class));
    }

    @Test
    @WithMockUser
    @DisplayName("POST /categories/save - 代碼重複時返回表單")
    void save_duplicateCode_shouldReturnForm() throws Exception {
        when(categoryService.existsByCode("CAT001")).thenReturn(true);
        when(categoryService.findTopLevel()).thenReturn(Collections.emptyList());

        mockMvc.perform(post("/categories/save")
                        .with(csrf())
                        .param("code", "CAT001")
                        .param("name", "重複分類")
                        .param("sortOrder", "1"))
                .andExpect(status().isOk())
                .andExpect(view().name("products/categories/form"));

        verify(categoryService, never()).save(any(Category.class));
    }

    @Test
    @WithMockUser
    @DisplayName("POST /categories/{id}/delete - 刪除分類")
    void delete_shouldRedirect() throws Exception {
        doNothing().when(categoryService).delete(1L);

        mockMvc.perform(post("/categories/1/delete").with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/categories"))
                .andExpect(flash().attributeExists("success"));

        verify(categoryService).delete(1L);
    }

    @Test
    @WithMockUser
    @DisplayName("POST /categories/{id}/delete - 刪除失敗時顯示錯誤")
    void delete_whenError_shouldShowError() throws Exception {
        doThrow(new RuntimeException("關聯商品")).when(categoryService).delete(1L);

        mockMvc.perform(post("/categories/1/delete").with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/categories"))
                .andExpect(flash().attributeExists("error"));
    }
}
