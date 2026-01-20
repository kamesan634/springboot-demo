package com.kamesan.erpdemo.reports.controller;

import com.kamesan.erpdemo.inventory.service.InventoryService;
import com.kamesan.erpdemo.products.service.ProductService;
import com.kamesan.erpdemo.purchasing.service.PurchaseOrderService;
import com.kamesan.erpdemo.sales.service.OrderService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.Collections;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * 報表控制器測試
 *
 * @author Kamesan
 * @version 1.0.0
 */
@WebMvcTest(ReportController.class)
@DisplayName("ReportController 測試")
class ReportControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private OrderService orderService;

    @MockBean
    private InventoryService inventoryService;

    @MockBean
    private PurchaseOrderService purchaseOrderService;

    @MockBean
    private ProductService productService;

    @Test
    @WithMockUser
    @DisplayName("GET /reports/sales - 銷售報表頁面")
    void salesReport_shouldReturnPage() throws Exception {
        when(orderService.countToday()).thenReturn(10L);
        when(orderService.getTodaySales()).thenReturn(new BigDecimal("50000.00"));
        when(orderService.count()).thenReturn(500L);

        mockMvc.perform(get("/reports/sales"))
                .andExpect(status().isOk())
                .andExpect(view().name("reports/sales"))
                .andExpect(model().attributeExists("todayOrders"))
                .andExpect(model().attributeExists("todaySales"))
                .andExpect(model().attributeExists("totalOrders"));
    }

    @Test
    @WithMockUser
    @DisplayName("GET /reports/sales - 今日銷售為 null 時顯示 0")
    void salesReport_whenTodaySalesNull_shouldShowZero() throws Exception {
        when(orderService.countToday()).thenReturn(0L);
        when(orderService.getTodaySales()).thenReturn(null);
        when(orderService.count()).thenReturn(0L);

        mockMvc.perform(get("/reports/sales"))
                .andExpect(status().isOk())
                .andExpect(view().name("reports/sales"))
                .andExpect(model().attribute("todaySales", BigDecimal.ZERO));
    }

    @Test
    @WithMockUser
    @DisplayName("GET /reports/inventory - 庫存報表頁面")
    void inventoryReport_shouldReturnPage() throws Exception {
        when(inventoryService.countItems()).thenReturn(1000L);
        when(inventoryService.countLowStock()).thenReturn(5L);
        when(inventoryService.findLowStock()).thenReturn(Collections.emptyList());
        when(productService.count()).thenReturn(200L);

        mockMvc.perform(get("/reports/inventory"))
                .andExpect(status().isOk())
                .andExpect(view().name("reports/inventory"))
                .andExpect(model().attributeExists("totalItems"))
                .andExpect(model().attributeExists("lowStockCount"))
                .andExpect(model().attributeExists("lowStockItems"))
                .andExpect(model().attributeExists("totalProducts"));
    }

    @Test
    @WithMockUser
    @DisplayName("GET /reports/purchasing - 採購報表頁面")
    void purchasingReport_shouldReturnPage() throws Exception {
        when(purchaseOrderService.count()).thenReturn(100L);

        mockMvc.perform(get("/reports/purchasing"))
                .andExpect(status().isOk())
                .andExpect(view().name("reports/purchasing"))
                .andExpect(model().attributeExists("totalPurchaseOrders"));
    }
}
