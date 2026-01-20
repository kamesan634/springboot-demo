package com.kamesan.erpdemo.accounts.repository;

import com.kamesan.erpdemo.accounts.entity.Store;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * 門市資料存取層測試
 *
 * @author Kamesan
 * @version 1.0.0
 */
@DataJpaTest
@ActiveProfiles("test")
@DisplayName("StoreRepository 整合測試")
class StoreRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private StoreRepository storeRepository;

    private Store testStore;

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
        entityManager.persist(testStore);
        entityManager.flush();
    }

    @Test
    @DisplayName("根據代碼查詢 - 存在時返回門市")
    void findByCode_whenExists_shouldReturnStore() {
        // When
        Optional<Store> result = storeRepository.findByCode("STORE001");

        // Then
        assertThat(result).isPresent();
        assertThat(result.get().getName()).isEqualTo("台北總店");
    }

    @Test
    @DisplayName("根據代碼查詢 - 不存在時返回空")
    void findByCode_whenNotExists_shouldReturnEmpty() {
        // When
        Optional<Store> result = storeRepository.findByCode("NONEXIST");

        // Then
        assertThat(result).isEmpty();
    }

    @Test
    @DisplayName("檢查代碼是否存在 - 存在時返回 true")
    void existsByCode_whenExists_shouldReturnTrue() {
        // When
        boolean result = storeRepository.existsByCode("STORE001");

        // Then
        assertThat(result).isTrue();
    }

    @Test
    @DisplayName("查詢啟用門市 - 返回所有啟用的門市")
    void findByIsActiveTrue_shouldReturnActiveStores() {
        // Given
        Store inactiveStore = Store.builder()
                .code("STORE002")
                .name("停用門市")
                .type(Store.StoreType.STORE)
                .isActive(false)
                .build();
        entityManager.persist(inactiveStore);
        entityManager.flush();

        // When
        List<Store> result = storeRepository.findByIsActiveTrue();

        // Then
        assertThat(result).hasSize(1);
        assertThat(result.get(0).getIsActive()).isTrue();
    }
}
