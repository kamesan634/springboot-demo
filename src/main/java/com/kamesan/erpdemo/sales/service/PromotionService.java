package com.kamesan.erpdemo.sales.service;

import com.kamesan.erpdemo.sales.entity.Promotion;
import com.kamesan.erpdemo.sales.repository.PromotionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * 促銷活動服務層
 *
 * @author Kamesan
 * @version 1.0.0
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PromotionService {

    private final PromotionRepository promotionRepository;

    /**
     * 分頁查詢所有促銷活動
     */
    @Transactional(readOnly = true)
    public Page<Promotion> findAll(Pageable pageable) {
        return promotionRepository.findAll(pageable);
    }

    /**
     * 查詢進行中的促銷活動
     */
    @Transactional(readOnly = true)
    public List<Promotion> findActivePromotions() {
        return promotionRepository.findActivePromotions(LocalDateTime.now());
    }

    /**
     * 根據 ID 查詢
     */
    @Transactional(readOnly = true)
    public Optional<Promotion> findById(Long id) {
        return promotionRepository.findById(id);
    }

    /**
     * 根據代碼查詢
     */
    @Transactional(readOnly = true)
    public Optional<Promotion> findByCode(String code) {
        return promotionRepository.findByCode(code);
    }

    /**
     * 儲存促銷活動
     */
    @Transactional
    public Promotion save(Promotion promotion) {
        log.info("儲存促銷活動: {}", promotion.getCode());
        return promotionRepository.save(promotion);
    }

    /**
     * 刪除促銷活動
     */
    @Transactional
    public void delete(Long id) {
        log.info("刪除促銷活動: {}", id);
        promotionRepository.deleteById(id);
    }

    /**
     * 檢查代碼是否存在
     */
    public boolean existsByCode(String code) {
        return promotionRepository.existsByCode(code);
    }
}
