package com.kamesan.erpdemo.customers.service;

import com.kamesan.erpdemo.customers.entity.CustomerLevel;
import com.kamesan.erpdemo.customers.repository.CustomerLevelRepository;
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
 * 會員等級服務層測試
 *
 * @author Kamesan
 * @version 1.0.0
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("CustomerLevelService 單元測試")
class CustomerLevelServiceTest {

    @Mock
    private CustomerLevelRepository customerLevelRepository;

    @InjectMocks
    private CustomerLevelService customerLevelService;

    private CustomerLevel testLevel;
    private Pageable pageable;

    @BeforeEach
    void setUp() {
        testLevel = CustomerLevel.builder()
                .code("GOLD")
                .name("黃金會員")
                .discountRate(new BigDecimal("0.9"))
                .minPoints(1000)
                .build();
        ReflectionTestUtils.setField(testLevel, "id", 1L);
        pageable = PageRequest.of(0, 10);
    }

    @Test
    @DisplayName("查詢所有會員等級 - 成功返回分頁結果")
    void findAll_shouldReturnPageOfLevels() {
        // Given
        Page<CustomerLevel> expectedPage = new PageImpl<>(Arrays.asList(testLevel), pageable, 1);
        when(customerLevelRepository.findAll(pageable)).thenReturn(expectedPage);

        // When
        Page<CustomerLevel> result = customerLevelService.findAll(pageable);

        // Then
        assertThat(result.getContent()).hasSize(1);
    }

    @Test
    @DisplayName("查詢所有會員等級（依門檻排序） - 返回排序後的列表")
    void findAllOrderByThreshold_shouldReturnOrderedList() {
        // Given
        when(customerLevelRepository.findAllByOrderByMinPointsAsc()).thenReturn(Arrays.asList(testLevel));

        // When
        List<CustomerLevel> result = customerLevelService.findAllOrderByThreshold();

        // Then
        assertThat(result).hasSize(1);
    }

    @Test
    @DisplayName("根據 ID 查詢 - 存在時返回會員等級")
    void findById_whenExists_shouldReturnLevel() {
        // Given
        when(customerLevelRepository.findById(1L)).thenReturn(Optional.of(testLevel));

        // When
        Optional<CustomerLevel> result = customerLevelService.findById(1L);

        // Then
        assertThat(result).isPresent();
        assertThat(result.get().getName()).isEqualTo("黃金會員");
    }

    @Test
    @DisplayName("儲存會員等級 - 成功儲存並返回")
    void save_shouldSaveAndReturnLevel() {
        // Given
        when(customerLevelRepository.save(any(CustomerLevel.class))).thenReturn(testLevel);

        // When
        CustomerLevel result = customerLevelService.save(testLevel);

        // Then
        assertThat(result.getCode()).isEqualTo("GOLD");
    }

    @Test
    @DisplayName("刪除會員等級 - 成功刪除")
    void delete_shouldDeleteLevel() {
        // Given
        doNothing().when(customerLevelRepository).deleteById(1L);

        // When
        customerLevelService.delete(1L);

        // Then
        verify(customerLevelRepository, times(1)).deleteById(1L);
    }

    @Test
    @DisplayName("檢查代碼是否存在 - 存在時返回 true")
    void existsByCode_whenExists_shouldReturnTrue() {
        // Given
        when(customerLevelRepository.existsByCode("GOLD")).thenReturn(true);

        // When
        boolean result = customerLevelService.existsByCode("GOLD");

        // Then
        assertThat(result).isTrue();
    }
}
