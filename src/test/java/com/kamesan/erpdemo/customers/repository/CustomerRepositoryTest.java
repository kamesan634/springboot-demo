package com.kamesan.erpdemo.customers.repository;

import com.kamesan.erpdemo.customers.dto.CustomerListDTO;
import com.kamesan.erpdemo.customers.entity.Customer;
import com.kamesan.erpdemo.customers.entity.CustomerLevel;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * 客戶資料存取層測試
 *
 * @author Kamesan
 * @version 1.0.0
 */
@DataJpaTest
@ActiveProfiles("test")
@DisplayName("CustomerRepository 整合測試")
class CustomerRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private CustomerRepository customerRepository;

    private CustomerLevel testLevel;
    private Customer testCustomer;

    @BeforeEach
    void setUp() {
        // 建立測試會員等級
        testLevel = CustomerLevel.builder()
                .code("VIP")
                .name("VIP 會員")
                .minPoints(1000)
                .discountRate(new BigDecimal("0.9"))
                .build();
        entityManager.persist(testLevel);

        // 建立測試客戶
        testCustomer = Customer.builder()
                .memberNo("M0001")
                .name("測試客戶")
                .phone("0912345678")
                .email("test@example.com")
                .level(testLevel)
                .points(500)
                .isActive(true)
                .build();
        entityManager.persist(testCustomer);
        entityManager.flush();
    }

    @Test
    @DisplayName("根據會員編號查詢 - 存在時返回客戶")
    void findByMemberNo_whenExists_shouldReturnCustomer() {
        // When
        Optional<Customer> result = customerRepository.findByMemberNo("M0001");

        // Then
        assertThat(result).isPresent();
        assertThat(result.get().getName()).isEqualTo("測試客戶");
    }

    @Test
    @DisplayName("檢查會員編號是否存在 - 存在時返回 true")
    void existsByMemberNo_whenExists_shouldReturnTrue() {
        // When
        boolean result = customerRepository.existsByMemberNo("M0001");

        // Then
        assertThat(result).isTrue();
    }

    @Test
    @DisplayName("關鍵字搜尋 - 返回匹配的客戶")
    void searchByKeyword_shouldReturnMatchingCustomers() {
        // When
        Page<Customer> result = customerRepository.searchByKeyword("測試", PageRequest.of(0, 10));

        // Then
        assertThat(result.getContent()).hasSize(1);
    }

    @Test
    @DisplayName("DTO 投影查詢 - 返回 DTO 列表")
    void findAllAsDTO_shouldReturnDTOPage() {
        // When
        Page<CustomerListDTO> result = customerRepository.findAllAsDTO(PageRequest.of(0, 10));

        // Then
        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getContent().get(0).getMemberNo()).isEqualTo("M0001");
        assertThat(result.getContent().get(0).getLevelName()).isEqualTo("VIP 會員");
    }
}
