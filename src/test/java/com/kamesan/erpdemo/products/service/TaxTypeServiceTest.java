package com.kamesan.erpdemo.products.service;

import com.kamesan.erpdemo.products.entity.TaxType;
import com.kamesan.erpdemo.products.repository.TaxTypeRepository;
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
 * 稅別服務層測試
 *
 * @author Kamesan
 * @version 1.0.0
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("TaxTypeService 單元測試")
class TaxTypeServiceTest {

    @Mock
    private TaxTypeRepository taxTypeRepository;

    @InjectMocks
    private TaxTypeService taxTypeService;

    private TaxType testTaxType;
    private Pageable pageable;

    @BeforeEach
    void setUp() {
        testTaxType = TaxType.builder()
                .code("TAX5")
                .name("營業稅5%")
                .rate(new BigDecimal("0.05"))
                .isActive(true)
                .build();
        ReflectionTestUtils.setField(testTaxType, "id", 1L);
        pageable = PageRequest.of(0, 10);
    }

    @Test
    @DisplayName("查詢所有稅別 - 成功返回分頁結果")
    void findAll_shouldReturnPageOfTaxTypes() {
        // Given
        Page<TaxType> expectedPage = new PageImpl<>(Arrays.asList(testTaxType), pageable, 1);
        when(taxTypeRepository.findAll(pageable)).thenReturn(expectedPage);

        // When
        Page<TaxType> result = taxTypeService.findAll(pageable);

        // Then
        assertThat(result.getContent()).hasSize(1);
    }

    @Test
    @DisplayName("根據 ID 查詢 - 存在時返回稅別")
    void findById_whenExists_shouldReturnTaxType() {
        // Given
        when(taxTypeRepository.findById(1L)).thenReturn(Optional.of(testTaxType));

        // When
        Optional<TaxType> result = taxTypeService.findById(1L);

        // Then
        assertThat(result).isPresent();
        assertThat(result.get().getCode()).isEqualTo("TAX5");
    }

    @Test
    @DisplayName("查詢所有啟用的稅別 - 返回啟用稅別列表")
    void findAllActive_shouldReturnActiveTaxTypes() {
        // Given
        when(taxTypeRepository.findByIsActiveTrueOrderByName()).thenReturn(Arrays.asList(testTaxType));

        // When
        List<TaxType> result = taxTypeService.findAllActive();

        // Then
        assertThat(result).hasSize(1);
    }

    @Test
    @DisplayName("儲存稅別 - 成功儲存並返回")
    void save_shouldSaveAndReturnTaxType() {
        // Given
        when(taxTypeRepository.save(any(TaxType.class))).thenReturn(testTaxType);

        // When
        TaxType result = taxTypeService.save(testTaxType);

        // Then
        assertThat(result.getCode()).isEqualTo("TAX5");
    }

    @Test
    @DisplayName("刪除稅別 - 成功刪除")
    void delete_shouldDeleteTaxType() {
        // Given
        doNothing().when(taxTypeRepository).deleteById(1L);

        // When
        taxTypeService.delete(1L);

        // Then
        verify(taxTypeRepository, times(1)).deleteById(1L);
    }

    @Test
    @DisplayName("檢查代碼是否存在 - 存在時返回 true")
    void existsByCode_whenExists_shouldReturnTrue() {
        // Given
        when(taxTypeRepository.existsByCode("TAX5")).thenReturn(true);

        // When
        boolean result = taxTypeService.existsByCode("TAX5");

        // Then
        assertThat(result).isTrue();
    }
}
