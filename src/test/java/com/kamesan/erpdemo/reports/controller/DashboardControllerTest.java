package com.kamesan.erpdemo.reports.controller;

import com.kamesan.erpdemo.customers.service.CustomerService;
import com.kamesan.erpdemo.inventory.service.InventoryService;
import com.kamesan.erpdemo.products.service.ProductService;
import com.kamesan.erpdemo.sales.service.OrderService;
import com.kamesan.erpdemo.suppliers.service.SupplierService;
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
 * Dashboard 控制器測試
 *
 * @author Kamesan
 * @version 1.0.0
 */
@WebMvcTest(DashboardController.class)
@DisplayName("DashboardController 測試")
class DashboardControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private OrderService orderService;

    @MockBean
    private InventoryService inventoryService;

    @MockBean
    private ProductService productService;

    @MockBean
    private CustomerService customerService;

    @MockBean
    private SupplierService supplierService;

    @Test
    @WithMockUser
    @DisplayName("GET /dashboard - Dashboard 頁面")
    void dashboard_shouldReturnDashboardPage() throws Exception {
        when(orderService.getTodaySales()).thenReturn(new BigDecimal("10000.00"));
        when(orderService.countToday()).thenReturn(5L);
        when(orderService.count()).thenReturn(100L);
        when(inventoryService.countLowStock()).thenReturn(3L);
        when(inventoryService.findLowStock()).thenReturn(Collections.emptyList());
        when(productService.count()).thenReturn(50L);
        when(customerService.count()).thenReturn(20L);
        when(supplierService.count()).thenReturn(10L);

        mockMvc.perform(get("/dashboard"))
                .andExpect(status().isOk())
                .andExpect(view().name("dashboard/index"))
                .andExpect(model().attribute("activeMenu", "dashboard"))
                .andExpect(model().attributeExists("todaySales"))
                .andExpect(model().attributeExists("todayOrders"))
                .andExpect(model().attributeExists("totalOrders"))
                .andExpect(model().attributeExists("lowStockCount"))
                .andExpect(model().attributeExists("lowStockItems"))
                .andExpect(model().attributeExists("totalProducts"))
                .andExpect(model().attributeExists("totalCustomers"))
                .andExpect(model().attributeExists("totalSuppliers"));
    }

    @Test
    @WithMockUser
    @DisplayName("GET /dashboard - 今日銷售為 null 時顯示 0")
    void dashboard_whenTodaySalesNull_shouldShowZero() throws Exception {
        when(orderService.getTodaySales()).thenReturn(null);
        when(orderService.countToday()).thenReturn(0L);
        when(orderService.count()).thenReturn(0L);
        when(inventoryService.countLowStock()).thenReturn(0L);
        when(inventoryService.findLowStock()).thenReturn(Collections.emptyList());
        when(productService.count()).thenReturn(0L);
        when(customerService.count()).thenReturn(0L);
        when(supplierService.count()).thenReturn(0L);

        mockMvc.perform(get("/dashboard"))
                .andExpect(status().isOk())
                .andExpect(view().name("dashboard/index"))
                .andExpect(model().attribute("todaySales", BigDecimal.ZERO));
    }
}
