package com.kamesan.erpdemo.products.service;

import com.kamesan.erpdemo.products.entity.Unit;
import com.kamesan.erpdemo.products.repository.UnitRepository;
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
 * 計量單位服務層測試
 *
 * @author Kamesan
 * @version 1.0.0
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("UnitService 單元測試")
class UnitServiceTest {

    @Mock
    private UnitRepository unitRepository;

    @InjectMocks
    private UnitService unitService;

    private Unit testUnit;
    private Pageable pageable;

    @BeforeEach
    void setUp() {
        testUnit = Unit.builder()
                .code("PCS")
                .name("個")
                .isActive(true)
                .build();
        ReflectionTestUtils.setField(testUnit, "id", 1L);
        pageable = PageRequest.of(0, 10);
    }

    @Test
    @DisplayName("查詢所有單位 - 成功返回分頁結果")
    void findAll_shouldReturnPageOfUnits() {
        // Given
        Page<Unit> expectedPage = new PageImpl<>(Arrays.asList(testUnit), pageable, 1);
        when(unitRepository.findAll(pageable)).thenReturn(expectedPage);

        // When
        Page<Unit> result = unitService.findAll(pageable);

        // Then
        assertThat(result.getContent()).hasSize(1);
    }

    @Test
    @DisplayName("根據 ID 查詢 - 存在時返回單位")
    void findById_whenExists_shouldReturnUnit() {
        // Given
        when(unitRepository.findById(1L)).thenReturn(Optional.of(testUnit));

        // When
        Optional<Unit> result = unitService.findById(1L);

        // Then
        assertThat(result).isPresent();
        assertThat(result.get().getCode()).isEqualTo("PCS");
    }

    @Test
    @DisplayName("查詢所有啟用的單位 - 返回啟用單位列表")
    void findAllActive_shouldReturnActiveUnits() {
        // Given
        when(unitRepository.findByIsActiveTrueOrderByName()).thenReturn(Arrays.asList(testUnit));

        // When
        List<Unit> result = unitService.findAllActive();

        // Then
        assertThat(result).hasSize(1);
    }

    @Test
    @DisplayName("儲存單位 - 成功儲存並返回")
    void save_shouldSaveAndReturnUnit() {
        // Given
        when(unitRepository.save(any(Unit.class))).thenReturn(testUnit);

        // When
        Unit result = unitService.save(testUnit);

        // Then
        assertThat(result.getCode()).isEqualTo("PCS");
    }

    @Test
    @DisplayName("刪除單位 - 成功刪除")
    void delete_shouldDeleteUnit() {
        // Given
        doNothing().when(unitRepository).deleteById(1L);

        // When
        unitService.delete(1L);

        // Then
        verify(unitRepository, times(1)).deleteById(1L);
    }

    @Test
    @DisplayName("檢查代碼是否存在 - 存在時返回 true")
    void existsByCode_whenExists_shouldReturnTrue() {
        // Given
        when(unitRepository.existsByCode("PCS")).thenReturn(true);

        // When
        boolean result = unitService.existsByCode("PCS");

        // Then
        assertThat(result).isTrue();
    }
}
