package com.kamesan.erpdemo.products.service;

import com.kamesan.erpdemo.products.entity.Category;
import com.kamesan.erpdemo.products.repository.CategoryRepository;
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
 * 商品分類服務層測試
 *
 * @author Kamesan
 * @version 1.0.0
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("CategoryService 單元測試")
class CategoryServiceTest {

    @Mock
    private CategoryRepository categoryRepository;

    @InjectMocks
    private CategoryService categoryService;

    private Category testCategory;
    private Pageable pageable;

    @BeforeEach
    void setUp() {
        testCategory = Category.builder()
                .code("FOOD")
                .name("食品類")
                .sortOrder(1)
                .isActive(true)
                .build();
        ReflectionTestUtils.setField(testCategory, "id", 1L);
        pageable = PageRequest.of(0, 10);
    }

    @Test
    @DisplayName("查詢所有分類 - 成功返回分頁結果")
    void findAll_shouldReturnPageOfCategories() {
        // Given
        Page<Category> expectedPage = new PageImpl<>(Arrays.asList(testCategory), pageable, 1);
        when(categoryRepository.findAll(pageable)).thenReturn(expectedPage);

        // When
        Page<Category> result = categoryService.findAll(pageable);

        // Then
        assertThat(result.getContent()).hasSize(1);
    }

    @Test
    @DisplayName("根據 ID 查詢 - 存在時返回分類")
    void findById_whenExists_shouldReturnCategory() {
        // Given
        when(categoryRepository.findById(1L)).thenReturn(Optional.of(testCategory));

        // When
        Optional<Category> result = categoryService.findById(1L);

        // Then
        assertThat(result).isPresent();
        assertThat(result.get().getCode()).isEqualTo("FOOD");
    }

    @Test
    @DisplayName("查詢所有啟用的分類 - 返回啟用分類列表")
    void findAllActive_shouldReturnActiveCategories() {
        // Given
        when(categoryRepository.findByIsActiveTrueOrderBySortOrder()).thenReturn(Arrays.asList(testCategory));

        // When
        List<Category> result = categoryService.findAllActive();

        // Then
        assertThat(result).hasSize(1);
    }

    @Test
    @DisplayName("查詢頂層分類 - 返回無父分類的分類列表")
    void findTopLevel_shouldReturnTopLevelCategories() {
        // Given
        when(categoryRepository.findByParentIsNullOrderBySortOrder()).thenReturn(Arrays.asList(testCategory));

        // When
        List<Category> result = categoryService.findTopLevel();

        // Then
        assertThat(result).hasSize(1);
    }

    @Test
    @DisplayName("儲存分類 - 成功儲存並返回")
    void save_shouldSaveAndReturnCategory() {
        // Given
        when(categoryRepository.save(any(Category.class))).thenReturn(testCategory);

        // When
        Category result = categoryService.save(testCategory);

        // Then
        assertThat(result.getCode()).isEqualTo("FOOD");
    }

    @Test
    @DisplayName("刪除分類 - 成功刪除")
    void delete_shouldDeleteCategory() {
        // Given
        doNothing().when(categoryRepository).deleteById(1L);

        // When
        categoryService.delete(1L);

        // Then
        verify(categoryRepository, times(1)).deleteById(1L);
    }

    @Test
    @DisplayName("檢查代碼是否存在 - 存在時返回 true")
    void existsByCode_whenExists_shouldReturnTrue() {
        // Given
        when(categoryRepository.existsByCode("FOOD")).thenReturn(true);

        // When
        boolean result = categoryService.existsByCode("FOOD");

        // Then
        assertThat(result).isTrue();
    }
}
