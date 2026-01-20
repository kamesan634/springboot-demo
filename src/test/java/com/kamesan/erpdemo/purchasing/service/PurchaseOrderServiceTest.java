package com.kamesan.erpdemo.purchasing.service;

import com.kamesan.erpdemo.accounts.entity.Store;
import com.kamesan.erpdemo.purchasing.entity.PurchaseOrder;
import com.kamesan.erpdemo.purchasing.repository.PurchaseOrderRepository;
import com.kamesan.erpdemo.suppliers.entity.Supplier;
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
import java.time.LocalDate;
import java.util.Arrays;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * 採購單服務層測試
 *
 * @author Kamesan
 * @version 1.0.0
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("PurchaseOrderService 單元測試")
class PurchaseOrderServiceTest {

    @Mock
    private PurchaseOrderRepository purchaseOrderRepository;

    @InjectMocks
    private PurchaseOrderService purchaseOrderService;

    private PurchaseOrder testPurchaseOrder;
    private Supplier testSupplier;
    private Store testStore;
    private Pageable pageable;

    @BeforeEach
    void setUp() {
        testSupplier = Supplier.builder()
                .code("SUP001")
                .name("測試供應商")
                .isActive(true)
                .build();
        ReflectionTestUtils.setField(testSupplier, "id", 1L);

        testStore = Store.builder()
                .code("STORE001")
                .name("台北總店")
                .type(Store.StoreType.STORE)
                .isActive(true)
                .build();
        ReflectionTestUtils.setField(testStore, "id", 1L);

        testPurchaseOrder = PurchaseOrder.builder()
                .poNo("PO20240101001")
                .supplier(testSupplier)
                .store(testStore)
                .status(PurchaseOrder.POStatus.DRAFT)
                .totalAmount(new BigDecimal("5000.00"))
                .orderDate(LocalDate.now())
                .build();
        ReflectionTestUtils.setField(testPurchaseOrder, "id", 1L);

        pageable = PageRequest.of(0, 10);
    }

    @Test
    @DisplayName("查詢所有採購單 - 成功返回分頁結果")
    void findAll_shouldReturnPageOfPurchaseOrders() {
        // Given
        Page<PurchaseOrder> expectedPage = new PageImpl<>(Arrays.asList(testPurchaseOrder), pageable, 1);
        when(purchaseOrderRepository.findAllWithAssociations(pageable)).thenReturn(expectedPage);

        // When
        Page<PurchaseOrder> result = purchaseOrderService.findAll(pageable);

        // Then
        assertThat(result.getContent()).hasSize(1);
    }

    @Test
    @DisplayName("根據 ID 查詢 - 存在時返回採購單")
    void findById_whenExists_shouldReturnPurchaseOrder() {
        // Given
        when(purchaseOrderRepository.findById(1L)).thenReturn(Optional.of(testPurchaseOrder));

        // When
        Optional<PurchaseOrder> result = purchaseOrderService.findById(1L);

        // Then
        assertThat(result).isPresent();
        assertThat(result.get().getPoNo()).isEqualTo("PO20240101001");
    }

    @Test
    @DisplayName("根據採購單號查詢 - 存在時返回採購單")
    void findByPoNo_whenExists_shouldReturnPurchaseOrder() {
        // Given
        when(purchaseOrderRepository.findByPoNo("PO20240101001")).thenReturn(Optional.of(testPurchaseOrder));

        // When
        Optional<PurchaseOrder> result = purchaseOrderService.findByPoNo("PO20240101001");

        // Then
        assertThat(result).isPresent();
    }

    @Test
    @DisplayName("根據狀態查詢採購單 - 成功返回匹配結果")
    void findByStatus_shouldReturnMatchingPurchaseOrders() {
        // Given
        Page<PurchaseOrder> expectedPage = new PageImpl<>(Arrays.asList(testPurchaseOrder), pageable, 1);
        when(purchaseOrderRepository.findByStatusWithAssociations(PurchaseOrder.POStatus.DRAFT, pageable))
                .thenReturn(expectedPage);

        // When
        Page<PurchaseOrder> result = purchaseOrderService.findByStatus(PurchaseOrder.POStatus.DRAFT, pageable);

        // Then
        assertThat(result.getContent()).hasSize(1);
    }

    @Test
    @DisplayName("儲存採購單 - 成功儲存並返回")
    void save_shouldSaveAndReturnPurchaseOrder() {
        // Given
        when(purchaseOrderRepository.save(any(PurchaseOrder.class))).thenReturn(testPurchaseOrder);

        // When
        PurchaseOrder result = purchaseOrderService.save(testPurchaseOrder);

        // Then
        assertThat(result.getPoNo()).isEqualTo("PO20240101001");
    }

    @Test
    @DisplayName("更新採購單狀態 - 成功更新")
    void updateStatus_shouldUpdateAndReturnPurchaseOrder() {
        // Given
        when(purchaseOrderRepository.findById(1L)).thenReturn(Optional.of(testPurchaseOrder));
        when(purchaseOrderRepository.save(any(PurchaseOrder.class))).thenReturn(testPurchaseOrder);

        // When
        PurchaseOrder result = purchaseOrderService.updateStatus(1L, PurchaseOrder.POStatus.APPROVED);

        // Then
        assertThat(result).isNotNull();
        verify(purchaseOrderRepository, times(1)).save(any(PurchaseOrder.class));
    }

    @Test
    @DisplayName("更新採購單狀態 - 採購單不存在時拋出例外")
    void updateStatus_whenNotExists_shouldThrowException() {
        // Given
        when(purchaseOrderRepository.findById(99L)).thenReturn(Optional.empty());

        // When/Then
        assertThatThrownBy(() -> purchaseOrderService.updateStatus(99L, PurchaseOrder.POStatus.APPROVED))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("找不到該採購單");
    }

    @Test
    @DisplayName("刪除採購單 - 成功刪除")
    void delete_shouldDeletePurchaseOrder() {
        // Given
        doNothing().when(purchaseOrderRepository).deleteById(1L);

        // When
        purchaseOrderService.delete(1L);

        // Then
        verify(purchaseOrderRepository, times(1)).deleteById(1L);
    }

    @Test
    @DisplayName("統計採購單總數 - 返回正確數量")
    void count_shouldReturnCount() {
        // Given
        when(purchaseOrderRepository.count()).thenReturn(200L);

        // When
        long result = purchaseOrderService.count();

        // Then
        assertThat(result).isEqualTo(200L);
    }
}
