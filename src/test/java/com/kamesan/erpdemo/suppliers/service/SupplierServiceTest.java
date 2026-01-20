package com.kamesan.erpdemo.suppliers.service;

import com.kamesan.erpdemo.suppliers.entity.Supplier;
import com.kamesan.erpdemo.suppliers.repository.SupplierRepository;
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

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * 供應商服務層測試
 *
 * @author Kamesan
 * @version 1.0.0
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("SupplierService 單元測試")
class SupplierServiceTest {

    @Mock
    private SupplierRepository supplierRepository;

    @InjectMocks
    private SupplierService supplierService;

    private Supplier testSupplier;
    private Pageable pageable;

    @BeforeEach
    void setUp() {
        testSupplier = Supplier.builder()
                .code("SUP001")
                .name("測試供應商")
                .isActive(true)
                .build();
        ReflectionTestUtils.setField(testSupplier, "id", 1L);
        pageable = PageRequest.of(0, 10);
    }

    @Test
    @DisplayName("查詢所有供應商 - 成功返回分頁結果")
    void findAll_shouldReturnPageOfSuppliers() {
        // Given
        Page<Supplier> expectedPage = new PageImpl<>(Arrays.asList(testSupplier), pageable, 1);
        when(supplierRepository.findAll(pageable)).thenReturn(expectedPage);

        // When
        Page<Supplier> result = supplierService.findAll(pageable);

        // Then
        assertThat(result.getContent()).hasSize(1);
    }

    @Test
    @DisplayName("搜尋供應商 - 返回匹配結果")
    void search_shouldReturnMatchingSuppliers() {
        // Given
        Page<Supplier> expectedPage = new PageImpl<>(Arrays.asList(testSupplier), pageable, 1);
        when(supplierRepository.searchByKeyword("測試", pageable)).thenReturn(expectedPage);

        // When
        Page<Supplier> result = supplierService.search("測試", pageable);

        // Then
        assertThat(result.getContent()).hasSize(1);
    }

    @Test
    @DisplayName("查詢所有啟用的供應商 - 返回啟用供應商列表")
    void findAllActive_shouldReturnActiveSuppliers() {
        // Given
        when(supplierRepository.findByIsActiveTrueOrderByName()).thenReturn(Arrays.asList(testSupplier));

        // When
        List<Supplier> result = supplierService.findAllActive();

        // Then
        assertThat(result).hasSize(1);
    }

    @Test
    @DisplayName("根據 ID 查詢 - 存在時返回供應商")
    void findById_whenExists_shouldReturnSupplier() {
        // Given
        when(supplierRepository.findById(1L)).thenReturn(Optional.of(testSupplier));

        // When
        Optional<Supplier> result = supplierService.findById(1L);

        // Then
        assertThat(result).isPresent();
        assertThat(result.get().getName()).isEqualTo("測試供應商");
    }

    @Test
    @DisplayName("儲存供應商 - 成功儲存並返回")
    void save_shouldSaveAndReturnSupplier() {
        // Given
        when(supplierRepository.save(any(Supplier.class))).thenReturn(testSupplier);

        // When
        Supplier result = supplierService.save(testSupplier);

        // Then
        assertThat(result.getCode()).isEqualTo("SUP001");
    }

    @Test
    @DisplayName("刪除供應商 - 成功刪除")
    void delete_shouldDeleteSupplier() {
        // Given
        doNothing().when(supplierRepository).deleteById(1L);

        // When
        supplierService.delete(1L);

        // Then
        verify(supplierRepository, times(1)).deleteById(1L);
    }

    @Test
    @DisplayName("檢查代碼是否存在 - 存在時返回 true")
    void existsByCode_whenExists_shouldReturnTrue() {
        // Given
        when(supplierRepository.existsByCode("SUP001")).thenReturn(true);

        // When
        boolean result = supplierService.existsByCode("SUP001");

        // Then
        assertThat(result).isTrue();
    }

    @Test
    @DisplayName("統計供應商總數 - 返回正確數量")
    void count_shouldReturnCount() {
        // Given
        when(supplierRepository.count()).thenReturn(50L);

        // When
        long result = supplierService.count();

        // Then
        assertThat(result).isEqualTo(50L);
    }
}
