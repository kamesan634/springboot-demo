package com.kamesan.erpdemo.customers.repository;

import com.kamesan.erpdemo.customers.entity.CustomerLevel;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * 會員等級資料存取層測試
 *
 * @author Kamesan
 * @version 1.0.0
 */
@DataJpaTest
@ActiveProfiles("test")
@DisplayName("CustomerLevelRepository 整合測試")
class CustomerLevelRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private CustomerLevelRepository customerLevelRepository;

    private CustomerLevel testLevel;

    @BeforeEach
    void setUp() {
        testLevel = CustomerLevel.builder()
                .code("VIP")
                .name("VIP 會員")
                .minPoints(1000)
                .discountRate(new BigDecimal("0.9"))
                .build();
        entityManager.persist(testLevel);
        entityManager.flush();
    }

    @Test
    @DisplayName("根據代碼查詢 - 存在時返回會員等級")
    void findByCode_whenExists_shouldReturnCustomerLevel() {
        // When
        Optional<CustomerLevel> result = customerLevelRepository.findByCode("VIP");

        // Then
        assertThat(result).isPresent();
        assertThat(result.get().getName()).isEqualTo("VIP 會員");
    }

    @Test
    @DisplayName("根據代碼查詢 - 不存在時返回空")
    void findByCode_whenNotExists_shouldReturnEmpty() {
        // When
        Optional<CustomerLevel> result = customerLevelRepository.findByCode("NONEXIST");

        // Then
        assertThat(result).isEmpty();
    }

    @Test
    @DisplayName("檢查代碼是否存在 - 存在時返回 true")
    void existsByCode_whenExists_shouldReturnTrue() {
        // When
        boolean result = customerLevelRepository.existsByCode("VIP");

        // Then
        assertThat(result).isTrue();
    }

    @Test
    @DisplayName("檢查代碼是否存在 - 不存在時返回 false")
    void existsByCode_whenNotExists_shouldReturnFalse() {
        // When
        boolean result = customerLevelRepository.existsByCode("NONEXIST");

        // Then
        assertThat(result).isFalse();
    }
}
