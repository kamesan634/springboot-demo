package com.kamesan.erpdemo.customers.service;

import com.kamesan.erpdemo.customers.dto.CustomerListDTO;
import com.kamesan.erpdemo.customers.entity.Customer;
import com.kamesan.erpdemo.customers.repository.CustomerRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

/**
 * 客戶服務層
 *
 * @author Kamesan
 * @version 1.0.0
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CustomerService {

    private final CustomerRepository customerRepository;

    /**
     * 分頁查詢所有客戶（DTO 投影，用於列表頁面）
     */
    @Transactional(readOnly = true)
    public Page<CustomerListDTO> findAllForList(Pageable pageable) {
        return customerRepository.findAllAsDTO(pageable);
    }

    /**
     * 搜尋客戶（DTO 投影，用於列表頁面）
     */
    @Transactional(readOnly = true)
    public Page<CustomerListDTO> searchForList(String keyword, Pageable pageable) {
        return customerRepository.searchByKeywordAsDTO(keyword, pageable);
    }

    /**
     * 分頁查詢所有客戶（完整 Entity，用於需要修改的場景）
     */
    @Transactional(readOnly = true)
    public Page<Customer> findAll(Pageable pageable) {
        return customerRepository.findAll(pageable);
    }

    /**
     * 搜尋客戶（完整 Entity）
     */
    @Transactional(readOnly = true)
    public Page<Customer> search(String keyword, Pageable pageable) {
        return customerRepository.searchByKeyword(keyword, pageable);
    }

    /**
     * 根據 ID 查詢
     */
    @Transactional(readOnly = true)
    public Optional<Customer> findById(Long id) {
        return customerRepository.findById(id);
    }

    /**
     * 根據會員編號查詢
     */
    @Transactional(readOnly = true)
    public Optional<Customer> findByMemberNo(String memberNo) {
        return customerRepository.findByMemberNo(memberNo);
    }

    /**
     * 儲存客戶
     */
    @Transactional
    public Customer save(Customer customer) {
        log.info("儲存客戶: {}", customer.getMemberNo());
        return customerRepository.save(customer);
    }

    /**
     * 刪除客戶
     */
    @Transactional
    public void delete(Long id) {
        log.info("刪除客戶: {}", id);
        customerRepository.deleteById(id);
    }

    /**
     * 檢查會員編號是否存在
     */
    public boolean existsByMemberNo(String memberNo) {
        return customerRepository.existsByMemberNo(memberNo);
    }

    /**
     * 檢查手機是否存在
     */
    public boolean existsByPhone(String phone) {
        return customerRepository.existsByPhone(phone);
    }

    /**
     * 檢查 Email 是否存在
     */
    public boolean existsByEmail(String email) {
        return customerRepository.existsByEmail(email);
    }

    /**
     * 統計客戶總數
     */
    @Transactional(readOnly = true)
    public long count() {
        return customerRepository.count();
    }
}
