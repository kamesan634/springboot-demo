package com.kamesan.erpdemo.sales.controller;

import com.kamesan.erpdemo.accounts.entity.Store;
import com.kamesan.erpdemo.customers.entity.Customer;
import com.kamesan.erpdemo.sales.entity.Order;
import com.kamesan.erpdemo.sales.service.OrderService;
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
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * 訂單控制器測試
 *
 * @author Kamesan
 * @version 1.0.0
 */
@WebMvcTest(OrderController.class)
@DisplayName("OrderController 測試")
class OrderControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private OrderService orderService;

    private Order testOrder;

    @BeforeEach
    void setUp() {
        Customer customer = Customer.builder()
                .memberNo("M0001")
                .name("測試客戶")
                .build();
        ReflectionTestUtils.setField(customer, "id", 1L);

        Store store = Store.builder()
                .code("STORE001")
                .name("台北總店")
                .type(Store.StoreType.STORE)
                .build();
        ReflectionTestUtils.setField(store, "id", 1L);

        testOrder = Order.builder()
                .orderNo("ORD20240101001")
                .customer(customer)
                .store(store)
                .status(Order.OrderStatus.PENDING)
                .totalAmount(new BigDecimal("1000.00"))
                .orderDate(LocalDateTime.now())
                .build();
        ReflectionTestUtils.setField(testOrder, "id", 1L);
    }

    @Test
    @WithMockUser
    @DisplayName("GET /orders - 訂單列表頁面")
    void list_shouldReturnListPage() throws Exception {
        when(orderService.findAll(any(Pageable.class)))
                .thenReturn(new PageImpl<>(Arrays.asList(testOrder)));

        mockMvc.perform(get("/orders"))
                .andExpect(status().isOk())
                .andExpect(view().name("sales/orders/list"))
                .andExpect(model().attributeExists("orders"))
                .andExpect(model().attributeExists("statuses"));
    }

    @Test
    @WithMockUser
    @DisplayName("GET /orders - 搜尋訂單")
    void list_withKeyword_shouldSearch() throws Exception {
        when(orderService.search(eq("ORD"), any(Pageable.class)))
                .thenReturn(new PageImpl<>(Arrays.asList(testOrder)));

        mockMvc.perform(get("/orders").param("keyword", "ORD"))
                .andExpect(status().isOk())
                .andExpect(view().name("sales/orders/list"))
                .andExpect(model().attribute("keyword", "ORD"));

        verify(orderService).search(eq("ORD"), any(Pageable.class));
    }

    @Test
    @WithMockUser
    @DisplayName("GET /orders - 依狀態篩選訂單")
    void list_withStatus_shouldFilter() throws Exception {
        when(orderService.findByStatus(eq(Order.OrderStatus.PENDING), any(Pageable.class)))
                .thenReturn(new PageImpl<>(Arrays.asList(testOrder)));

        mockMvc.perform(get("/orders").param("status", "PENDING"))
                .andExpect(status().isOk())
                .andExpect(view().name("sales/orders/list"))
                .andExpect(model().attribute("status", "PENDING"));

        verify(orderService).findByStatus(eq(Order.OrderStatus.PENDING), any(Pageable.class));
    }

    @Test
    @WithMockUser
    @DisplayName("GET /orders/{id} - 訂單詳細頁面")
    void detail_whenExists_shouldReturnPage() throws Exception {
        when(orderService.findById(1L)).thenReturn(Optional.of(testOrder));

        mockMvc.perform(get("/orders/1"))
                .andExpect(status().isOk())
                .andExpect(view().name("sales/orders/detail"))
                .andExpect(model().attributeExists("order"))
                .andExpect(model().attributeExists("statuses"));
    }

    @Test
    @WithMockUser
    @DisplayName("GET /orders/{id} - 訂單不存在時重導向")
    void detail_whenNotExists_shouldRedirect() throws Exception {
        when(orderService.findById(99L)).thenReturn(Optional.empty());

        mockMvc.perform(get("/orders/99"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/orders"));
    }

    @Test
    @WithMockUser
    @DisplayName("POST /orders/{id}/status - 更新訂單狀態")
    void updateStatus_shouldRedirect() throws Exception {
        when(orderService.updateStatus(1L, Order.OrderStatus.COMPLETED))
                .thenReturn(testOrder);

        mockMvc.perform(post("/orders/1/status")
                        .with(csrf())
                        .param("status", "COMPLETED"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/orders/1"))
                .andExpect(flash().attributeExists("success"));

        verify(orderService).updateStatus(1L, Order.OrderStatus.COMPLETED);
    }

    @Test
    @WithMockUser
    @DisplayName("POST /orders/{id}/status - 更新失敗時顯示錯誤")
    void updateStatus_whenError_shouldShowError() throws Exception {
        when(orderService.updateStatus(eq(99L), any()))
                .thenThrow(new RuntimeException("找不到該訂單"));

        mockMvc.perform(post("/orders/99/status")
                        .with(csrf())
                        .param("status", "COMPLETED"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/orders/99"))
                .andExpect(flash().attributeExists("error"));
    }
}
