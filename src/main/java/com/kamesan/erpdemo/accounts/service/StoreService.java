package com.kamesan.erpdemo.accounts.service;

import com.kamesan.erpdemo.accounts.entity.Store;
import com.kamesan.erpdemo.accounts.repository.StoreRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * 門市服務層
 *
 * @author Kamesan
 * @version 1.0.0
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class StoreService {

    private final StoreRepository storeRepository;

    /**
     * 分頁查詢所有門市
     */
    @Transactional(readOnly = true)
    public Page<Store> findAll(Pageable pageable) {
        return storeRepository.findAll(pageable);
    }

    /**
     * 查詢所有啟用的門市
     */
    @Transactional(readOnly = true)
    public List<Store> findAllActive() {
        return storeRepository.findByIsActiveTrueOrderByName();
    }

    /**
     * 根據 ID 查詢
     */
    @Transactional(readOnly = true)
    public Optional<Store> findById(Long id) {
        return storeRepository.findById(id);
    }

    /**
     * 根據代碼查詢
     */
    @Transactional(readOnly = true)
    public Optional<Store> findByCode(String code) {
        return storeRepository.findByCode(code);
    }

    /**
     * 儲存門市
     */
    @Transactional
    public Store save(Store store) {
        log.info("儲存門市: {}", store.getCode());
        return storeRepository.save(store);
    }

    /**
     * 刪除門市
     */
    @Transactional
    public void delete(Long id) {
        log.info("刪除門市: {}", id);
        storeRepository.deleteById(id);
    }

    /**
     * 檢查代碼是否存在
     */
    public boolean existsByCode(String code) {
        return storeRepository.existsByCode(code);
    }

    /**
     * 統計門市總數
     */
    @Transactional(readOnly = true)
    public long count() {
        return storeRepository.count();
    }
}
