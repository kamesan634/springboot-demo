package com.kamesan.erpdemo.products.service;

import com.kamesan.erpdemo.products.entity.Unit;
import com.kamesan.erpdemo.products.repository.UnitRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * 計量單位服務層
 *
 * @author Kamesan
 * @version 1.0.0
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class UnitService {

    private final UnitRepository unitRepository;

    /**
     * 分頁查詢所有單位
     */
    @Transactional(readOnly = true)
    public Page<Unit> findAll(Pageable pageable) {
        return unitRepository.findAll(pageable);
    }

    /**
     * 查詢所有啟用的單位
     */
    @Transactional(readOnly = true)
    public List<Unit> findAllActive() {
        return unitRepository.findByIsActiveTrueOrderByName();
    }

    /**
     * 根據 ID 查詢
     */
    @Transactional(readOnly = true)
    public Optional<Unit> findById(Long id) {
        return unitRepository.findById(id);
    }

    /**
     * 儲存單位
     */
    @Transactional
    public Unit save(Unit unit) {
        log.info("儲存單位: {}", unit.getCode());
        return unitRepository.save(unit);
    }

    /**
     * 刪除單位
     */
    @Transactional
    public void delete(Long id) {
        log.info("刪除單位: {}", id);
        unitRepository.deleteById(id);
    }

    /**
     * 檢查代碼是否存在
     */
    public boolean existsByCode(String code) {
        return unitRepository.existsByCode(code);
    }
}
