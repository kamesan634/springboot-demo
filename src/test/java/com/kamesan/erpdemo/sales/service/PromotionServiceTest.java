package com.kamesan.erpdemo.sales.service;

import com.kamesan.erpdemo.sales.entity.Promotion;
import com.kamesan.erpdemo.sales.repository.PromotionRepository;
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
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * 促銷活動服務層測試
 *
 * @author Kamesan
 * @version 1.0.0
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("PromotionService 單元測試")
class PromotionServiceTest {

    @Mock
    private PromotionRepository promotionRepository;

    @InjectMocks
    private PromotionService promotionService;

    private Promotion testPromotion;
    private Pageable pageable;

    @BeforeEach
    void setUp() {
        testPromotion = Promotion.builder()
                .code("PROMO001")
                .name("新年特惠")
                .type(Promotion.PromotionType.DISCOUNT)
                .discountType(Promotion.DiscountType.PERCENTAGE)
                .discountValue(new BigDecimal("0.8"))
                .startDate(LocalDateTime.now().minusDays(5))
                .endDate(LocalDateTime.now().plusDays(25))
                .isActive(true)
                .build();
        ReflectionTestUtils.setField(testPromotion, "id", 1L);
        pageable = PageRequest.of(0, 10);
    }

    @Test
    @DisplayName("查詢所有促銷 - 成功返回分頁結果")
    void findAll_shouldReturnPageOfPromotions() {
        // Given
        Page<Promotion> expectedPage = new PageImpl<>(Arrays.asList(testPromotion), pageable, 1);
        when(promotionRepository.findAll(pageable)).thenReturn(expectedPage);

        // When
        Page<Promotion> result = promotionService.findAll(pageable);

        // Then
        assertThat(result.getContent()).hasSize(1);
    }

    @Test
    @DisplayName("根據 ID 查詢 - 存在時返回促銷")
    void findById_whenExists_shouldReturnPromotion() {
        // Given
        when(promotionRepository.findById(1L)).thenReturn(Optional.of(testPromotion));

        // When
        Optional<Promotion> result = promotionService.findById(1L);

        // Then
        assertThat(result).isPresent();
        assertThat(result.get().getName()).isEqualTo("新年特惠");
    }

    @Test
    @DisplayName("根據代碼查詢 - 存在時返回促銷")
    void findByCode_whenExists_shouldReturnPromotion() {
        // Given
        when(promotionRepository.findByCode("PROMO001")).thenReturn(Optional.of(testPromotion));

        // When
        Optional<Promotion> result = promotionService.findByCode("PROMO001");

        // Then
        assertThat(result).isPresent();
    }

    @Test
    @DisplayName("儲存促銷 - 成功儲存並返回")
    void save_shouldSaveAndReturnPromotion() {
        // Given
        when(promotionRepository.save(any(Promotion.class))).thenReturn(testPromotion);

        // When
        Promotion result = promotionService.save(testPromotion);

        // Then
        assertThat(result.getCode()).isEqualTo("PROMO001");
    }

    @Test
    @DisplayName("刪除促銷 - 成功刪除")
    void delete_shouldDeletePromotion() {
        // Given
        doNothing().when(promotionRepository).deleteById(1L);

        // When
        promotionService.delete(1L);

        // Then
        verify(promotionRepository, times(1)).deleteById(1L);
    }

    @Test
    @DisplayName("查詢有效促銷 - 返回目前有效的促銷活動")
    void findActivePromotions_shouldReturnActivePromotions() {
        // Given
        when(promotionRepository.findActivePromotions(any(LocalDateTime.class)))
                .thenReturn(Arrays.asList(testPromotion));

        // When
        List<Promotion> result = promotionService.findActivePromotions();

        // Then
        assertThat(result).hasSize(1);
    }

    @Test
    @DisplayName("檢查代碼是否存在 - 存在時返回 true")
    void existsByCode_whenExists_shouldReturnTrue() {
        // Given
        when(promotionRepository.existsByCode("PROMO001")).thenReturn(true);

        // When
        boolean result = promotionService.existsByCode("PROMO001");

        // Then
        assertThat(result).isTrue();
    }
}
