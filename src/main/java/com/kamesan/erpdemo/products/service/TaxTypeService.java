package com.kamesan.erpdemo.products.service;

import com.kamesan.erpdemo.products.entity.TaxType;
import com.kamesan.erpdemo.products.repository.TaxTypeRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * 稅別服務層
 *
 * @author Kamesan
 * @version 1.0.0
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class TaxTypeService {

    private final TaxTypeRepository taxTypeRepository;

    /**
     * 分頁查詢所有稅別
     */
    @Transactional(readOnly = true)
    public Page<TaxType> findAll(Pageable pageable) {
        return taxTypeRepository.findAll(pageable);
    }

    /**
     * 查詢所有啟用的稅別
     */
    @Transactional(readOnly = true)
    public List<TaxType> findAllActive() {
        return taxTypeRepository.findByIsActiveTrueOrderByName();
    }

    /**
     * 根據 ID 查詢
     */
    @Transactional(readOnly = true)
    public Optional<TaxType> findById(Long id) {
        return taxTypeRepository.findById(id);
    }

    /**
     * 儲存稅別
     */
    @Transactional
    public TaxType save(TaxType taxType) {
        log.info("儲存稅別: {}", taxType.getCode());
        return taxTypeRepository.save(taxType);
    }

    /**
     * 刪除稅別
     */
    @Transactional
    public void delete(Long id) {
        log.info("刪除稅別: {}", id);
        taxTypeRepository.deleteById(id);
    }

    /**
     * 檢查代碼是否存在
     */
    public boolean existsByCode(String code) {
        return taxTypeRepository.existsByCode(code);
    }
}
