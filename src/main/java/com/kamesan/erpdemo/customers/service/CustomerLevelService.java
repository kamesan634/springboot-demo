package com.kamesan.erpdemo.customers.service;

import com.kamesan.erpdemo.customers.entity.CustomerLevel;
import com.kamesan.erpdemo.customers.repository.CustomerLevelRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * 會員等級服務層
 *
 * @author Kamesan
 * @version 1.0.0
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CustomerLevelService {

    private final CustomerLevelRepository customerLevelRepository;

    /**
     * 分頁查詢所有會員等級
     */
    @Transactional(readOnly = true)
    public Page<CustomerLevel> findAll(Pageable pageable) {
        return customerLevelRepository.findAll(pageable);
    }

    /**
     * 查詢所有會員等級（依門檻排序）
     */
    @Transactional(readOnly = true)
    public List<CustomerLevel> findAllOrderByThreshold() {
        return customerLevelRepository.findAllByOrderByMinPointsAsc();
    }

    /**
     * 根據 ID 查詢
     */
    @Transactional(readOnly = true)
    public Optional<CustomerLevel> findById(Long id) {
        return customerLevelRepository.findById(id);
    }

    /**
     * 儲存會員等級
     */
    @Transactional
    public CustomerLevel save(CustomerLevel level) {
        log.info("儲存會員等級: {}", level.getCode());
        return customerLevelRepository.save(level);
    }

    /**
     * 刪除會員等級
     */
    @Transactional
    public void delete(Long id) {
        log.info("刪除會員等級: {}", id);
        customerLevelRepository.deleteById(id);
    }

    /**
     * 檢查代碼是否存在
     */
    public boolean existsByCode(String code) {
        return customerLevelRepository.existsByCode(code);
    }
}
