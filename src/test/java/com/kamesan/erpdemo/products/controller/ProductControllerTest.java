package com.kamesan.erpdemo.products.controller;

import com.kamesan.erpdemo.products.entity.Product;
import com.kamesan.erpdemo.products.repository.CategoryRepository;
import com.kamesan.erpdemo.products.service.ProductService;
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
import java.util.Collections;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * 商品控制器測試
 *
 * @author Kamesan
 * @version 1.0.0
 */
@WebMvcTest(ProductController.class)
@DisplayName("ProductController 測試")
class ProductControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ProductService productService;

    @MockBean
    private CategoryRepository categoryRepository;

    private Product testProduct;

    @BeforeEach
    void setUp() {
        testProduct = Product.builder()
                .sku("TEST001")
                .name("測試商品")
                .sellingPrice(new BigDecimal("100.00"))
                .costPrice(new BigDecimal("50.00"))
                .isActive(true)
                .build();
        ReflectionTestUtils.setField(testProduct, "id", 1L);
    }

    @Test
    @WithMockUser
    @DisplayName("GET /products - 商品列表頁面")
    void list_shouldReturnListPage() throws Exception {
        when(productService.findAll(any(Pageable.class)))
                .thenReturn(new PageImpl<>(Arrays.asList(testProduct)));
        when(categoryRepository.findByIsActiveTrueOrderBySortOrder()).thenReturn(Collections.emptyList());

        mockMvc.perform(get("/products"))
                .andExpect(status().isOk())
                .andExpect(view().name("products/list"))
                .andExpect(model().attributeExists("products"));
    }

    @Test
    @WithMockUser
    @DisplayName("GET /products - 搜尋商品")
    void list_withKeyword_shouldSearch() throws Exception {
        when(productService.searchByKeyword(eq("test"), any(Pageable.class)))
                .thenReturn(new PageImpl<>(Arrays.asList(testProduct)));
        when(categoryRepository.findByIsActiveTrueOrderBySortOrder()).thenReturn(Collections.emptyList());

        mockMvc.perform(get("/products").param("keyword", "test"))
                .andExpect(status().isOk())
                .andExpect(view().name("products/list"))
                .andExpect(model().attribute("keyword", "test"));

        verify(productService).searchByKeyword(eq("test"), any(Pageable.class));
    }

    @Test
    @WithMockUser
    @DisplayName("GET /products/new - 新增商品表單")
    void newProduct_shouldReturnForm() throws Exception {
        when(categoryRepository.findByIsActiveTrueOrderBySortOrder()).thenReturn(Collections.emptyList());

        mockMvc.perform(get("/products/new"))
                .andExpect(status().isOk())
                .andExpect(view().name("products/form"))
                .andExpect(model().attributeExists("product"));
    }

    @Test
    @WithMockUser
    @DisplayName("GET /products/{id}/edit - 編輯商品表單")
    void edit_whenExists_shouldReturnForm() throws Exception {
        when(productService.findById(1L)).thenReturn(Optional.of(testProduct));
        when(categoryRepository.findByIsActiveTrueOrderBySortOrder()).thenReturn(Collections.emptyList());

        mockMvc.perform(get("/products/1/edit"))
                .andExpect(status().isOk())
                .andExpect(view().name("products/form"))
                .andExpect(model().attributeExists("product"));
    }

    @Test
    @WithMockUser
    @DisplayName("GET /products/{id}/edit - 商品不存在時重導向")
    void edit_whenNotExists_shouldRedirect() throws Exception {
        when(productService.findById(99L)).thenReturn(Optional.empty());

        mockMvc.perform(get("/products/99/edit"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/products"));
    }

    @Test
    @WithMockUser
    @DisplayName("POST /products/save - 儲存新商品")
    void save_newProduct_shouldRedirect() throws Exception {
        when(productService.existsBySku(anyString())).thenReturn(false);
        when(productService.save(any(Product.class))).thenReturn(testProduct);

        mockMvc.perform(post("/products/save")
                        .with(csrf())
                        .param("sku", "NEW001")
                        .param("name", "新商品")
                        .param("sellingPrice", "100")
                        .param("costPrice", "50"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/products"));

        verify(productService).save(any(Product.class));
    }

    @Test
    @WithMockUser
    @DisplayName("POST /products/save - SKU 重複時返回表單")
    void save_duplicateSku_shouldReturnForm() throws Exception {
        when(productService.existsBySku("TEST001")).thenReturn(true);

        mockMvc.perform(post("/products/save")
                        .with(csrf())
                        .param("sku", "TEST001")
                        .param("name", "測試商品")
                        .param("sellingPrice", "100")
                        .param("costPrice", "50"))
                .andExpect(status().isOk())
                .andExpect(view().name("products/form"));

        verify(productService, never()).save(any(Product.class));
    }

    @Test
    @WithMockUser
    @DisplayName("POST /products/{id}/delete - 刪除商品")
    void delete_shouldRedirect() throws Exception {
        doNothing().when(productService).delete(1L);

        mockMvc.perform(post("/products/1/delete").with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/products"));

        verify(productService).delete(1L);
    }

    @Test
    @WithMockUser
    @DisplayName("POST /products/{id}/delete - 刪除失敗時顯示錯誤")
    void delete_whenError_shouldShowError() throws Exception {
        doThrow(new RuntimeException("關聯資料")).when(productService).delete(1L);

        mockMvc.perform(post("/products/1/delete").with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/products"))
                .andExpect(flash().attributeExists("error"));
    }
}
