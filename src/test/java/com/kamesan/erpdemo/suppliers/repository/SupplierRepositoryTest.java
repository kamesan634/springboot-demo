package com.kamesan.erpdemo.suppliers.repository;

import com.kamesan.erpdemo.suppliers.entity.Supplier;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.context.ActiveProfiles;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * 供應商資料存取層測試
 *
 * @author Kamesan
 * @version 1.0.0
 */
@DataJpaTest
@ActiveProfiles("test")
@DisplayName("SupplierRepository 整合測試")
class SupplierRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private SupplierRepository supplierRepository;

    private Supplier testSupplier;

    @BeforeEach
    void setUp() {
        testSupplier = Supplier.builder()
                .code("SUP001")
                .name("測試供應商")
                .contactPerson("王小明")
                .phone("02-12345678")
                .email("supplier@example.com")
                .isActive(true)
                .build();
        entityManager.persist(testSupplier);
        entityManager.flush();
    }

    @Test
    @DisplayName("根據代碼查詢 - 存在時返回供應商")
    void findByCode_whenExists_shouldReturnSupplier() {
        // When
        Optional<Supplier> result = supplierRepository.findByCode("SUP001");

        // Then
        assertThat(result).isPresent();
        assertThat(result.get().getName()).isEqualTo("測試供應商");
    }

    @Test
    @DisplayName("根據代碼查詢 - 不存在時返回空")
    void findByCode_whenNotExists_shouldReturnEmpty() {
        // When
        Optional<Supplier> result = supplierRepository.findByCode("NONEXIST");

        // Then
        assertThat(result).isEmpty();
    }

    @Test
    @DisplayName("檢查代碼是否存在 - 存在時返回 true")
    void existsByCode_whenExists_shouldReturnTrue() {
        // When
        boolean result = supplierRepository.existsByCode("SUP001");

        // Then
        assertThat(result).isTrue();
    }

    @Test
    @DisplayName("關鍵字搜尋 - 返回匹配的供應商")
    void searchByKeyword_shouldReturnMatchingSuppliers() {
        // When
        Page<Supplier> result = supplierRepository.searchByKeyword("測試", PageRequest.of(0, 10));

        // Then
        assertThat(result.getContent()).hasSize(1);
    }

    @Test
    @DisplayName("查詢啟用供應商 - 返回所有啟用的供應商")
    void findByIsActiveTrue_shouldReturnActiveSuppliers() {
        // Given
        Supplier inactiveSupplier = Supplier.builder()
                .code("SUP002")
                .name("停用供應商")
                .isActive(false)
                .build();
        entityManager.persist(inactiveSupplier);
        entityManager.flush();

        // When
        var result = supplierRepository.findByIsActiveTrue();

        // Then
        assertThat(result).hasSize(1);
        assertThat(result.get(0).getIsActive()).isTrue();
    }
}
