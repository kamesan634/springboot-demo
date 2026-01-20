package com.kamesan.erpdemo.accounts.service;

import com.kamesan.erpdemo.accounts.entity.Store;
import com.kamesan.erpdemo.accounts.repository.StoreRepository;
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
 * 門市服務層測試
 *
 * @author Kamesan
 * @version 1.0.0
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("StoreService 單元測試")
class StoreServiceTest {

    @Mock
    private StoreRepository storeRepository;

    @InjectMocks
    private StoreService storeService;

    private Store testStore;
    private Pageable pageable;

    @BeforeEach
    void setUp() {
        testStore = Store.builder()
                .code("STORE001")
                .name("台北總店")
                .type(Store.StoreType.STORE)
                .address("台北市中正區")
                .phone("02-12345678")
                .isActive(true)
                .build();
        ReflectionTestUtils.setField(testStore, "id", 1L);
        pageable = PageRequest.of(0, 10);
    }

    @Test
    @DisplayName("查詢所有門市 - 成功返回分頁結果")
    void findAll_shouldReturnPageOfStores() {
        // Given
        Page<Store> expectedPage = new PageImpl<>(Arrays.asList(testStore), pageable, 1);
        when(storeRepository.findAll(pageable)).thenReturn(expectedPage);

        // When
        Page<Store> result = storeService.findAll(pageable);

        // Then
        assertThat(result.getContent()).hasSize(1);
    }

    @Test
    @DisplayName("根據 ID 查詢 - 存在時返回門市")
    void findById_whenExists_shouldReturnStore() {
        // Given
        when(storeRepository.findById(1L)).thenReturn(Optional.of(testStore));

        // When
        Optional<Store> result = storeService.findById(1L);

        // Then
        assertThat(result).isPresent();
        assertThat(result.get().getName()).isEqualTo("台北總店");
    }

    @Test
    @DisplayName("根據代碼查詢 - 存在時返回門市")
    void findByCode_whenExists_shouldReturnStore() {
        // Given
        when(storeRepository.findByCode("STORE001")).thenReturn(Optional.of(testStore));

        // When
        Optional<Store> result = storeService.findByCode("STORE001");

        // Then
        assertThat(result).isPresent();
    }

    @Test
    @DisplayName("儲存門市 - 成功儲存並返回")
    void save_shouldSaveAndReturnStore() {
        // Given
        when(storeRepository.save(any(Store.class))).thenReturn(testStore);

        // When
        Store result = storeService.save(testStore);

        // Then
        assertThat(result.getCode()).isEqualTo("STORE001");
    }

    @Test
    @DisplayName("刪除門市 - 成功刪除")
    void delete_shouldDeleteStore() {
        // Given
        doNothing().when(storeRepository).deleteById(1L);

        // When
        storeService.delete(1L);

        // Then
        verify(storeRepository, times(1)).deleteById(1L);
    }

    @Test
    @DisplayName("查詢啟用門市 - 返回所有啟用的門市")
    void findAllActive_shouldReturnActiveStores() {
        // Given
        when(storeRepository.findByIsActiveTrueOrderByName()).thenReturn(Arrays.asList(testStore));

        // When
        List<Store> result = storeService.findAllActive();

        // Then
        assertThat(result).hasSize(1);
    }

    @Test
    @DisplayName("檢查代碼是否存在 - 存在時返回 true")
    void existsByCode_whenExists_shouldReturnTrue() {
        // Given
        when(storeRepository.existsByCode("STORE001")).thenReturn(true);

        // When
        boolean result = storeService.existsByCode("STORE001");

        // Then
        assertThat(result).isTrue();
    }
}
