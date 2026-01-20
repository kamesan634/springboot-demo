package com.kamesan.erpdemo.customers.service;

import com.kamesan.erpdemo.customers.entity.Customer;
import com.kamesan.erpdemo.customers.repository.CustomerRepository;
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
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * 客戶服務層測試
 *
 * @author Kamesan
 * @version 1.0.0
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("CustomerService 單元測試")
class CustomerServiceTest {

    @Mock
    private CustomerRepository customerRepository;

    @InjectMocks
    private CustomerService customerService;

    private Customer testCustomer;
    private Pageable pageable;

    @BeforeEach
    void setUp() {
        testCustomer = Customer.builder()
                .memberNo("M0001")
                .name("測試客戶")
                .phone("0912345678")
                .email("test@example.com")
                .build();
        ReflectionTestUtils.setField(testCustomer, "id", 1L);
        pageable = PageRequest.of(0, 10);
    }

    @Test
    @DisplayName("查詢所有客戶 - 成功返回分頁結果")
    void findAll_shouldReturnPageOfCustomers() {
        // Given
        Page<Customer> expectedPage = new PageImpl<>(Arrays.asList(testCustomer), pageable, 1);
        when(customerRepository.findAll(pageable)).thenReturn(expectedPage);

        // When
        Page<Customer> result = customerService.findAll(pageable);

        // Then
        assertThat(result.getContent()).hasSize(1);
    }

    @Test
    @DisplayName("搜尋客戶 - 返回匹配結果")
    void search_shouldReturnMatchingCustomers() {
        // Given
        Page<Customer> expectedPage = new PageImpl<>(Arrays.asList(testCustomer), pageable, 1);
        when(customerRepository.searchByKeyword("測試", pageable)).thenReturn(expectedPage);

        // When
        Page<Customer> result = customerService.search("測試", pageable);

        // Then
        assertThat(result.getContent()).hasSize(1);
    }

    @Test
    @DisplayName("根據 ID 查詢 - 存在時返回客戶")
    void findById_whenExists_shouldReturnCustomer() {
        // Given
        when(customerRepository.findById(1L)).thenReturn(Optional.of(testCustomer));

        // When
        Optional<Customer> result = customerService.findById(1L);

        // Then
        assertThat(result).isPresent();
        assertThat(result.get().getName()).isEqualTo("測試客戶");
    }

    @Test
    @DisplayName("根據會員編號查詢 - 存在時返回客戶")
    void findByMemberNo_whenExists_shouldReturnCustomer() {
        // Given
        when(customerRepository.findByMemberNo("M0001")).thenReturn(Optional.of(testCustomer));

        // When
        Optional<Customer> result = customerService.findByMemberNo("M0001");

        // Then
        assertThat(result).isPresent();
    }

    @Test
    @DisplayName("儲存客戶 - 成功儲存並返回")
    void save_shouldSaveAndReturnCustomer() {
        // Given
        when(customerRepository.save(any(Customer.class))).thenReturn(testCustomer);

        // When
        Customer result = customerService.save(testCustomer);

        // Then
        assertThat(result.getMemberNo()).isEqualTo("M0001");
    }

    @Test
    @DisplayName("刪除客戶 - 成功刪除")
    void delete_shouldDeleteCustomer() {
        // Given
        doNothing().when(customerRepository).deleteById(1L);

        // When
        customerService.delete(1L);

        // Then
        verify(customerRepository, times(1)).deleteById(1L);
    }

    @Test
    @DisplayName("檢查會員編號是否存在 - 存在時返回 true")
    void existsByMemberNo_whenExists_shouldReturnTrue() {
        // Given
        when(customerRepository.existsByMemberNo("M0001")).thenReturn(true);

        // When
        boolean result = customerService.existsByMemberNo("M0001");

        // Then
        assertThat(result).isTrue();
    }

    @Test
    @DisplayName("檢查手機是否存在 - 存在時返回 true")
    void existsByPhone_whenExists_shouldReturnTrue() {
        // Given
        when(customerRepository.existsByPhone("0912345678")).thenReturn(true);

        // When
        boolean result = customerService.existsByPhone("0912345678");

        // Then
        assertThat(result).isTrue();
    }

    @Test
    @DisplayName("統計客戶總數 - 返回正確數量")
    void count_shouldReturnCount() {
        // Given
        when(customerRepository.count()).thenReturn(100L);

        // When
        long result = customerService.count();

        // Then
        assertThat(result).isEqualTo(100L);
    }
}
