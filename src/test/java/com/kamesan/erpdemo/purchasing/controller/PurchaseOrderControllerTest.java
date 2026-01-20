package com.kamesan.erpdemo.purchasing.controller;

import com.kamesan.erpdemo.accounts.entity.Store;
import com.kamesan.erpdemo.purchasing.entity.PurchaseOrder;
import com.kamesan.erpdemo.purchasing.service.PurchaseOrderService;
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

import java.math.BigDecimal;
import java.time.LocalDate;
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
 * 採購單控制器測試
 *
 * @author Kamesan
 * @version 1.0.0
 */
@WebMvcTest(PurchaseOrderController.class)
@DisplayName("PurchaseOrderController 測試")
class PurchaseOrderControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private PurchaseOrderService purchaseOrderService;

    @MockBean
    private SupplierService supplierService;

    private PurchaseOrder testPurchaseOrder;

    @BeforeEach
    void setUp() {
        Supplier supplier = Supplier.builder()
                .code("SUP001")
                .name("測試供應商")
                .build();
        ReflectionTestUtils.setField(supplier, "id", 1L);

        Store store = Store.builder()
                .code("STORE001")
                .name("台北總店")
                .type(Store.StoreType.STORE)
                .build();
        ReflectionTestUtils.setField(store, "id", 1L);

        testPurchaseOrder = PurchaseOrder.builder()
                .poNo("PO20240101001")
                .supplier(supplier)
                .store(store)
                .status(PurchaseOrder.POStatus.DRAFT)
                .orderDate(LocalDate.now())
                .totalAmount(new BigDecimal("10000.00"))
                .build();
        ReflectionTestUtils.setField(testPurchaseOrder, "id", 1L);
    }

    @Test
    @WithMockUser
    @DisplayName("GET /purchase-orders - 採購單列表頁面")
    void list_shouldReturnListPage() throws Exception {
        when(purchaseOrderService.findAll(any(Pageable.class)))
                .thenReturn(new PageImpl<>(Arrays.asList(testPurchaseOrder)));

        mockMvc.perform(get("/purchase-orders"))
                .andExpect(status().isOk())
                .andExpect(view().name("purchasing/list"))
                .andExpect(model().attributeExists("purchaseOrders"))
                .andExpect(model().attributeExists("statuses"));
    }

    @Test
    @WithMockUser
    @DisplayName("GET /purchase-orders - 搜尋採購單")
    void list_withKeyword_shouldSearch() throws Exception {
        when(purchaseOrderService.search(eq("PO"), any(Pageable.class)))
                .thenReturn(new PageImpl<>(Arrays.asList(testPurchaseOrder)));

        mockMvc.perform(get("/purchase-orders").param("keyword", "PO"))
                .andExpect(status().isOk())
                .andExpect(view().name("purchasing/list"))
                .andExpect(model().attribute("keyword", "PO"));

        verify(purchaseOrderService).search(eq("PO"), any(Pageable.class));
    }

    @Test
    @WithMockUser
    @DisplayName("GET /purchase-orders - 依狀態篩選採購單")
    void list_withStatus_shouldFilter() throws Exception {
        when(purchaseOrderService.findByStatus(eq(PurchaseOrder.POStatus.DRAFT), any(Pageable.class)))
                .thenReturn(new PageImpl<>(Arrays.asList(testPurchaseOrder)));

        mockMvc.perform(get("/purchase-orders").param("status", "DRAFT"))
                .andExpect(status().isOk())
                .andExpect(view().name("purchasing/list"))
                .andExpect(model().attribute("status", "DRAFT"));

        verify(purchaseOrderService).findByStatus(eq(PurchaseOrder.POStatus.DRAFT), any(Pageable.class));
    }

    @Test
    @WithMockUser
    @DisplayName("GET /purchase-orders/{id} - 採購單詳細頁面")
    void detail_whenExists_shouldReturnPage() throws Exception {
        when(purchaseOrderService.findById(1L)).thenReturn(Optional.of(testPurchaseOrder));

        mockMvc.perform(get("/purchase-orders/1"))
                .andExpect(status().isOk())
                .andExpect(view().name("purchasing/detail"))
                .andExpect(model().attributeExists("purchaseOrder"))
                .andExpect(model().attributeExists("statuses"));
    }

    @Test
    @WithMockUser
    @DisplayName("GET /purchase-orders/{id} - 採購單不存在時重導向")
    void detail_whenNotExists_shouldRedirect() throws Exception {
        when(purchaseOrderService.findById(99L)).thenReturn(Optional.empty());

        mockMvc.perform(get("/purchase-orders/99"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/purchase-orders"));
    }

    @Test
    @WithMockUser
    @DisplayName("GET /purchase-orders/new - 新增採購單表單")
    void createForm_shouldReturnForm() throws Exception {
        when(supplierService.findAllActive()).thenReturn(Collections.emptyList());

        mockMvc.perform(get("/purchase-orders/new"))
                .andExpect(status().isOk())
                .andExpect(view().name("purchasing/form"))
                .andExpect(model().attributeExists("purchaseOrder"))
                .andExpect(model().attributeExists("suppliers"))
                .andExpect(model().attribute("isNew", true));
    }

    @Test
    @WithMockUser
    @DisplayName("POST /purchase-orders/{id}/status - 更新採購單狀態")
    void updateStatus_shouldRedirect() throws Exception {
        when(purchaseOrderService.updateStatus(1L, PurchaseOrder.POStatus.SUBMITTED))
                .thenReturn(testPurchaseOrder);

        mockMvc.perform(post("/purchase-orders/1/status")
                        .with(csrf())
                        .param("status", "SUBMITTED"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/purchase-orders/1"))
                .andExpect(flash().attributeExists("success"));

        verify(purchaseOrderService).updateStatus(1L, PurchaseOrder.POStatus.SUBMITTED);
    }

    @Test
    @WithMockUser
    @DisplayName("POST /purchase-orders/{id}/status - 更新失敗時顯示錯誤")
    void updateStatus_whenError_shouldShowError() throws Exception {
        when(purchaseOrderService.updateStatus(eq(99L), any()))
                .thenThrow(new RuntimeException("找不到該採購單"));

        mockMvc.perform(post("/purchase-orders/99/status")
                        .with(csrf())
                        .param("status", "SUBMITTED"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/purchase-orders/99"))
                .andExpect(flash().attributeExists("error"));
    }

    @Test
    @WithMockUser
    @DisplayName("POST /purchase-orders/{id}/delete - 刪除採購單")
    void delete_shouldRedirect() throws Exception {
        doNothing().when(purchaseOrderService).delete(1L);

        mockMvc.perform(post("/purchase-orders/1/delete").with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/purchase-orders"))
                .andExpect(flash().attributeExists("success"));

        verify(purchaseOrderService).delete(1L);
    }

    @Test
    @WithMockUser
    @DisplayName("POST /purchase-orders/{id}/delete - 刪除失敗時顯示錯誤")
    void delete_whenError_shouldShowError() throws Exception {
        doThrow(new RuntimeException("刪除失敗")).when(purchaseOrderService).delete(1L);

        mockMvc.perform(post("/purchase-orders/1/delete").with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/purchase-orders"))
                .andExpect(flash().attributeExists("error"));
    }
}
