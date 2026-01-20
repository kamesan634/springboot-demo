package com.kamesan.erpdemo.suppliers.service;

import com.kamesan.erpdemo.suppliers.entity.Supplier;
import com.kamesan.erpdemo.suppliers.repository.SupplierRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * 供應商服務層
 *
 * @author Kamesan
 * @version 1.0.0
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SupplierService {

    private final SupplierRepository supplierRepository;

    /**
     * 分頁查詢所有供應商
     */
    @Transactional(readOnly = true)
    public Page<Supplier> findAll(Pageable pageable) {
        return supplierRepository.findAll(pageable);
    }

    /**
     * 搜尋供應商
     */
    @Transactional(readOnly = true)
    public Page<Supplier> search(String keyword, Pageable pageable) {
        return supplierRepository.searchByKeyword(keyword, pageable);
    }

    /**
     * 查詢所有啟用的供應商
     */
    @Transactional(readOnly = true)
    public List<Supplier> findAllActive() {
        return supplierRepository.findByIsActiveTrueOrderByName();
    }

    /**
     * 根據 ID 查詢
     */
    @Transactional(readOnly = true)
    public Optional<Supplier> findById(Long id) {
        return supplierRepository.findById(id);
    }

    /**
     * 儲存供應商
     */
    @Transactional
    public Supplier save(Supplier supplier) {
        log.info("儲存供應商: {}", supplier.getCode());
        return supplierRepository.save(supplier);
    }

    /**
     * 刪除供應商
     */
    @Transactional
    public void delete(Long id) {
        log.info("刪除供應商: {}", id);
        supplierRepository.deleteById(id);
    }

    /**
     * 檢查代碼是否存在
     */
    public boolean existsByCode(String code) {
        return supplierRepository.existsByCode(code);
    }

    /**
     * 統計供應商總數
     */
    @Transactional(readOnly = true)
    public long count() {
        return supplierRepository.count();
    }
}
