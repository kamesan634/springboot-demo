package com.kamesan.erpdemo.inventory.controller;

import com.kamesan.erpdemo.accounts.entity.Store;
import com.kamesan.erpdemo.inventory.entity.Inventory;
import com.kamesan.erpdemo.inventory.entity.InventoryMovement;
import com.kamesan.erpdemo.inventory.service.InventoryService;
import com.kamesan.erpdemo.products.entity.Product;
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
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * 庫存控制器測試
 *
 * @author Kamesan
 * @version 1.0.0
 */
@WebMvcTest(InventoryController.class)
@DisplayName("InventoryController 測試")
class InventoryControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private InventoryService inventoryService;

    private Inventory testInventory;
    private Product testProduct;
    private Store testStore;

    @BeforeEach
    void setUp() {
        testProduct = Product.builder()
                .sku("TEST001")
                .name("測試商品")
                .sellingPrice(new BigDecimal("100.00"))
                .build();
        ReflectionTestUtils.setField(testProduct, "id", 1L);

        testStore = Store.builder()
                .code("STORE001")
                .name("台北總店")
                .type(Store.StoreType.STORE)
                .build();
        ReflectionTestUtils.setField(testStore, "id", 1L);

        testInventory = Inventory.builder()
                .product(testProduct)
                .store(testStore)
                .quantity(100)
                .safetyStock(10)
                .build();
        ReflectionTestUtils.setField(testInventory, "id", 1L);
    }

    @Test
    @WithMockUser
    @DisplayName("GET /inventory - 庫存列表頁面")
    void list_shouldReturnListPage() throws Exception {
        when(inventoryService.findAll(any(Pageable.class)))
                .thenReturn(new PageImpl<>(Arrays.asList(testInventory)));
        when(inventoryService.findLowStock()).thenReturn(Collections.emptyList());

        mockMvc.perform(get("/inventory"))
                .andExpect(status().isOk())
                .andExpect(view().name("inventory/list"))
                .andExpect(model().attributeExists("inventories"))
                .andExpect(model().attributeExists("lowStockItems"));
    }

    @Test
    @WithMockUser
    @DisplayName("GET /inventory - 搜尋庫存")
    void list_withKeyword_shouldSearch() throws Exception {
        when(inventoryService.search(eq("test"), any(Pageable.class)))
                .thenReturn(new PageImpl<>(Arrays.asList(testInventory)));
        when(inventoryService.findLowStock()).thenReturn(Collections.emptyList());

        mockMvc.perform(get("/inventory").param("keyword", "test"))
                .andExpect(status().isOk())
                .andExpect(view().name("inventory/list"))
                .andExpect(model().attribute("keyword", "test"));

        verify(inventoryService).search(eq("test"), any(Pageable.class));
    }

    @Test
    @WithMockUser
    @DisplayName("GET /inventory/movements - 庫存異動記錄頁面")
    void movements_shouldReturnPage() throws Exception {
        when(inventoryService.findMovements(any(Pageable.class)))
                .thenReturn(new PageImpl<>(Collections.emptyList()));

        mockMvc.perform(get("/inventory/movements"))
                .andExpect(status().isOk())
                .andExpect(view().name("inventory/movements"))
                .andExpect(model().attributeExists("movements"));
    }

    @Test
    @WithMockUser
    @DisplayName("GET /inventory/movements - 依商品查詢異動記錄")
    void movements_withProductId_shouldFilter() throws Exception {
        when(inventoryService.findMovementsByProduct(eq(1L), any(Pageable.class)))
                .thenReturn(new PageImpl<>(Collections.emptyList()));

        mockMvc.perform(get("/inventory/movements").param("productId", "1"))
                .andExpect(status().isOk())
                .andExpect(view().name("inventory/movements"))
                .andExpect(model().attribute("productId", 1L));

        verify(inventoryService).findMovementsByProduct(eq(1L), any(Pageable.class));
    }

    @Test
    @WithMockUser
    @DisplayName("GET /inventory/{id}/adjust - 庫存調整表單")
    void adjustForm_whenExists_shouldReturnForm() throws Exception {
        when(inventoryService.findById(1L)).thenReturn(Optional.of(testInventory));

        mockMvc.perform(get("/inventory/1/adjust"))
                .andExpect(status().isOk())
                .andExpect(view().name("inventory/adjust"))
                .andExpect(model().attributeExists("inventory"));
    }

    @Test
    @WithMockUser
    @DisplayName("GET /inventory/{id}/adjust - 庫存不存在時重導向")
    void adjustForm_whenNotExists_shouldRedirect() throws Exception {
        when(inventoryService.findById(99L)).thenReturn(Optional.empty());

        mockMvc.perform(get("/inventory/99/adjust"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/inventory"));
    }

    @Test
    @WithMockUser
    @DisplayName("POST /inventory/{id}/adjust - 執行庫存調整")
    void adjust_shouldRedirect() throws Exception {
        when(inventoryService.adjust(eq(1L), eq(10), anyString(), anyString()))
                .thenReturn(testInventory);

        mockMvc.perform(post("/inventory/1/adjust")
                        .with(csrf())
                        .param("adjustmentQty", "10")
                        .param("reason", "補貨"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/inventory"))
                .andExpect(flash().attributeExists("success"));

        verify(inventoryService).adjust(eq(1L), eq(10), eq("補貨"), anyString());
    }

    @Test
    @WithMockUser
    @DisplayName("POST /inventory/{id}/adjust - 調整失敗時顯示錯誤")
    void adjust_whenError_shouldShowError() throws Exception {
        when(inventoryService.adjust(eq(1L), eq(-200), anyString(), anyString()))
                .thenThrow(new RuntimeException("調整後庫存不可為負數"));

        mockMvc.perform(post("/inventory/1/adjust")
                        .with(csrf())
                        .param("adjustmentQty", "-200")
                        .param("reason", "出貨"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/inventory"))
                .andExpect(flash().attributeExists("error"));
    }
}
