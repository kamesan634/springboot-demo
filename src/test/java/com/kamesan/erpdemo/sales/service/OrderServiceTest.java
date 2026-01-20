package com.kamesan.erpdemo.sales.service;

import com.kamesan.erpdemo.accounts.entity.Store;
import com.kamesan.erpdemo.customers.entity.Customer;
import com.kamesan.erpdemo.sales.entity.Order;
import com.kamesan.erpdemo.sales.repository.OrderRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * 訂單服務層測試
 *
 * @author Kamesan
 * @version 1.0.0
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("OrderService 單元測試")
class OrderServiceTest {

    @Mock
    private OrderRepository orderRepository;

    @InjectMocks
    private OrderService orderService;

    private Order testOrder;
    private Customer testCustomer;
    private Store testStore;
    private Pageable pageable;

    @BeforeEach
    void setUp() {
        testCustomer = Customer.builder()
                .memberNo("M0001")
                .name("測試客戶")
                .build();
        ReflectionTestUtils.setField(testCustomer, "id", 1L);

        testStore = Store.builder()
                .code("STORE001")
                .name("台北總店")
                .type(Store.StoreType.STORE)
                .build();
        ReflectionTestUtils.setField(testStore, "id", 1L);

        testOrder = Order.builder()
                .orderNo("ORD20240101001")
                .customer(testCustomer)
                .store(testStore)
                .status(Order.OrderStatus.PENDING)
                .totalAmount(new BigDecimal("1000.00"))
                .orderDate(LocalDateTime.now())
                .build();
        ReflectionTestUtils.setField(testOrder, "id", 1L);

        pageable = PageRequest.of(0, 10);
    }

    @Test
    @DisplayName("查詢所有訂單 - 成功返回分頁結果")
    void findAll_shouldReturnPageOfOrders() {
        // Given
        Page<Order> expectedPage = new PageImpl<>(Arrays.asList(testOrder), pageable, 1);
        when(orderRepository.findAll(pageable)).thenReturn(expectedPage);

        // When
        Page<Order> result = orderService.findAll(pageable);

        // Then
        assertThat(result.getContent()).hasSize(1);
    }

    @Test
    @DisplayName("搜尋訂單 - 返回匹配結果")
    void search_shouldReturnMatchingOrders() {
        // Given
        Page<Order> expectedPage = new PageImpl<>(Arrays.asList(testOrder), pageable, 1);
        when(orderRepository.searchByKeyword("ORD", pageable)).thenReturn(expectedPage);

        // When
        Page<Order> result = orderService.search("ORD", pageable);

        // Then
        assertThat(result.getContent()).hasSize(1);
    }

    @Test
    @DisplayName("根據狀態查詢訂單 - 返回匹配結果")
    void findByStatus_shouldReturnMatchingOrders() {
        // Given
        Page<Order> expectedPage = new PageImpl<>(Arrays.asList(testOrder), pageable, 1);
        when(orderRepository.findByStatus(Order.OrderStatus.PENDING, pageable)).thenReturn(expectedPage);

        // When
        Page<Order> result = orderService.findByStatus(Order.OrderStatus.PENDING, pageable);

        // Then
        assertThat(result.getContent()).hasSize(1);
    }

    @Test
    @DisplayName("根據 ID 查詢 - 存在時返回訂單")
    void findById_whenExists_shouldReturnOrder() {
        // Given
        when(orderRepository.findById(1L)).thenReturn(Optional.of(testOrder));

        // When
        Optional<Order> result = orderService.findById(1L);

        // Then
        assertThat(result).isPresent();
        assertThat(result.get().getOrderNo()).isEqualTo("ORD20240101001");
    }

    @Test
    @DisplayName("根據訂單號查詢 - 存在時返回訂單")
    void findByOrderNo_whenExists_shouldReturnOrder() {
        // Given
        when(orderRepository.findByOrderNo("ORD20240101001")).thenReturn(Optional.of(testOrder));

        // When
        Optional<Order> result = orderService.findByOrderNo("ORD20240101001");

        // Then
        assertThat(result).isPresent();
    }

    @Test
    @DisplayName("儲存訂單 - 成功儲存並返回")
    void save_shouldSaveAndReturnOrder() {
        // Given
        when(orderRepository.save(any(Order.class))).thenReturn(testOrder);

        // When
        Order result = orderService.save(testOrder);

        // Then
        assertThat(result.getOrderNo()).isEqualTo("ORD20240101001");
    }

    @Test
    @DisplayName("更新訂單狀態 - 成功更新")
    void updateStatus_shouldUpdateAndReturnOrder() {
        // Given
        when(orderRepository.findById(1L)).thenReturn(Optional.of(testOrder));
        when(orderRepository.save(any(Order.class))).thenReturn(testOrder);

        // When
        Order result = orderService.updateStatus(1L, Order.OrderStatus.COMPLETED);

        // Then
        assertThat(result).isNotNull();
        verify(orderRepository, times(1)).save(any(Order.class));
    }

    @Test
    @DisplayName("統計訂單數量 - 返回正確數量")
    void count_shouldReturnCount() {
        // Given
        when(orderRepository.count()).thenReturn(200L);

        // When
        long result = orderService.count();

        // Then
        assertThat(result).isEqualTo(200L);
    }
}
