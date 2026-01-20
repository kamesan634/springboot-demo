package com.kamesan.erpdemo.inventory.service;

import com.kamesan.erpdemo.accounts.entity.Store;
import com.kamesan.erpdemo.inventory.entity.Inventory;
import com.kamesan.erpdemo.inventory.repository.InventoryMovementRepository;
import com.kamesan.erpdemo.inventory.repository.InventoryRepository;
import com.kamesan.erpdemo.products.entity.Product;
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
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

/**
 * 庫存服務層測試
 *
 * @author Kamesan
 * @version 1.0.0
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("InventoryService 單元測試")
class InventoryServiceTest {

    @Mock
    private InventoryRepository inventoryRepository;

    @Mock
    private InventoryMovementRepository movementRepository;

    @InjectMocks
    private InventoryService inventoryService;

    private Inventory testInventory;
    private Product testProduct;
    private Store testStore;
    private Pageable pageable;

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

        testStore = Store.builder()
                .code("STORE001")
                .name("台北總店")
                .type(Store.StoreType.STORE)
                .isActive(true)
                .build();
        ReflectionTestUtils.setField(testStore, "id", 1L);

        testInventory = Inventory.builder()
                .product(testProduct)
                .store(testStore)
                .quantity(100)
                .safetyStock(10)
                .build();
        ReflectionTestUtils.setField(testInventory, "id", 1L);

        pageable = PageRequest.of(0, 10);
    }

    @Test
    @DisplayName("查詢所有庫存 - 成功返回分頁結果")
    void findAll_shouldReturnPageOfInventories() {
        // Given
        Page<Inventory> expectedPage = new PageImpl<>(Arrays.asList(testInventory), pageable, 1);
        when(inventoryRepository.findAll(pageable)).thenReturn(expectedPage);

        // When
        Page<Inventory> result = inventoryService.findAll(pageable);

        // Then
        assertThat(result.getContent()).hasSize(1);
    }

    @Test
    @DisplayName("搜尋庫存 - 返回匹配結果")
    void search_shouldReturnMatchingInventories() {
        // Given
        Page<Inventory> expectedPage = new PageImpl<>(Arrays.asList(testInventory), pageable, 1);
        when(inventoryRepository.searchByKeyword("TEST", pageable)).thenReturn(expectedPage);

        // When
        Page<Inventory> result = inventoryService.search("TEST", pageable);

        // Then
        assertThat(result.getContent()).hasSize(1);
    }

    @Test
    @DisplayName("根據 ID 查詢 - 存在時返回庫存")
    void findById_whenExists_shouldReturnInventory() {
        // Given
        when(inventoryRepository.findById(1L)).thenReturn(Optional.of(testInventory));

        // When
        Optional<Inventory> result = inventoryService.findById(1L);

        // Then
        assertThat(result).isPresent();
        assertThat(result.get().getQuantity()).isEqualTo(100);
    }

    @Test
    @DisplayName("根據商品和門市查詢 - 存在時返回庫存")
    void findByProductAndStore_whenExists_shouldReturnInventory() {
        // Given
        when(inventoryRepository.findByProductIdAndStoreId(1L, 1L)).thenReturn(Optional.of(testInventory));

        // When
        Optional<Inventory> result = inventoryService.findByProductAndStore(1L, 1L);

        // Then
        assertThat(result).isPresent();
    }

    @Test
    @DisplayName("查詢低庫存商品 - 返回需要補貨的庫存")
    void findLowStock_shouldReturnLowStockItems() {
        // Given
        Inventory lowStockInventory = Inventory.builder()
                .product(testProduct)
                .store(testStore)
                .quantity(5)
                .safetyStock(10)
                .build();
        ReflectionTestUtils.setField(lowStockInventory, "id", 2L);

        when(inventoryRepository.findLowStockItems()).thenReturn(Arrays.asList(lowStockInventory));

        // When
        List<Inventory> result = inventoryService.findLowStock();

        // Then
        assertThat(result).hasSize(1);
        assertThat(result.get(0).getQuantity()).isLessThan(result.get(0).getSafetyStock());
    }

    @Test
    @DisplayName("統計庫存項目數 - 返回正確數量")
    void countItems_shouldReturnCount() {
        // Given
        when(inventoryRepository.count()).thenReturn(500L);

        // When
        long result = inventoryService.countItems();

        // Then
        assertThat(result).isEqualTo(500L);
    }

    @Test
    @DisplayName("統計低庫存項目數 - 返回正確數量")
    void countLowStock_shouldReturnCount() {
        // Given
        when(inventoryRepository.countLowStock()).thenReturn(10L);

        // When
        long result = inventoryService.countLowStock();

        // Then
        assertThat(result).isEqualTo(10L);
    }
}
