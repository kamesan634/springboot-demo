package com.kamesan.erpdemo.products.service;

import com.kamesan.erpdemo.products.entity.Product;
import com.kamesan.erpdemo.products.repository.ProductRepository;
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
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * 商品服務層測試
 *
 * @author Kamesan
 * @version 1.0.0
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("ProductService 單元測試")
class ProductServiceTest {

    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private ProductService productService;

    private Product testProduct;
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
        pageable = PageRequest.of(0, 10);
    }

    @Test
    @DisplayName("查詢所有商品 - 成功返回分頁結果")
    void findAll_shouldReturnPageOfProducts() {
        // Given
        Page<Product> expectedPage = new PageImpl<>(Arrays.asList(testProduct), pageable, 1);
        when(productRepository.findAll(pageable)).thenReturn(expectedPage);

        // When
        Page<Product> result = productService.findAll(pageable);

        // Then
        assertThat(result.getContent()).hasSize(1);
    }

    @Test
    @DisplayName("根據 ID 查詢 - 存在時返回商品")
    void findById_whenExists_shouldReturnProduct() {
        // Given
        when(productRepository.findById(1L)).thenReturn(Optional.of(testProduct));

        // When
        Optional<Product> result = productService.findById(1L);

        // Then
        assertThat(result).isPresent();
        assertThat(result.get().getSku()).isEqualTo("TEST001");
    }

    @Test
    @DisplayName("根據 SKU 查詢 - 存在時返回商品")
    void findBySku_whenExists_shouldReturnProduct() {
        // Given
        when(productRepository.findBySku("TEST001")).thenReturn(Optional.of(testProduct));

        // When
        Optional<Product> result = productService.findBySku("TEST001");

        // Then
        assertThat(result).isPresent();
    }

    @Test
    @DisplayName("根據關鍵字搜尋商品 - 返回匹配結果")
    void searchByKeyword_shouldReturnMatchingProducts() {
        // Given
        Page<Product> expectedPage = new PageImpl<>(Arrays.asList(testProduct), pageable, 1);
        when(productRepository.searchByKeyword("測試", pageable)).thenReturn(expectedPage);

        // When
        Page<Product> result = productService.searchByKeyword("測試", pageable);

        // Then
        assertThat(result.getContent()).hasSize(1);
    }

    @Test
    @DisplayName("查詢所有啟用商品 - 返回啟用的商品列表")
    void findAllActive_shouldReturnActiveProducts() {
        // Given
        when(productRepository.findByIsActiveTrue()).thenReturn(Arrays.asList(testProduct));

        // When
        List<Product> result = productService.findAllActive();

        // Then
        assertThat(result).hasSize(1);
    }

    @Test
    @DisplayName("儲存商品 - 成功儲存並返回")
    void save_shouldSaveAndReturnProduct() {
        // Given
        when(productRepository.save(any(Product.class))).thenReturn(testProduct);

        // When
        Product result = productService.save(testProduct);

        // Then
        assertThat(result.getSku()).isEqualTo("TEST001");
    }

    @Test
    @DisplayName("刪除商品 - 成功刪除")
    void delete_shouldDeleteProduct() {
        // Given
        doNothing().when(productRepository).deleteById(1L);

        // When
        productService.delete(1L);

        // Then
        verify(productRepository, times(1)).deleteById(1L);
    }

    @Test
    @DisplayName("檢查 SKU 是否存在 - 存在時返回 true")
    void existsBySku_whenExists_shouldReturnTrue() {
        // Given
        when(productRepository.existsBySku("TEST001")).thenReturn(true);

        // When
        boolean result = productService.existsBySku("TEST001");

        // Then
        assertThat(result).isTrue();
    }

    @Test
    @DisplayName("統計商品總數 - 返回正確數量")
    void count_shouldReturnCount() {
        // Given
        when(productRepository.count()).thenReturn(100L);

        // When
        long result = productService.count();

        // Then
        assertThat(result).isEqualTo(100L);
    }
}
