package com.kamesan.erpdemo.products.repository;

import com.kamesan.erpdemo.products.entity.TaxType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 稅別資料存取層
 *
 * @author Kamesan
 * @version 1.0.0
 */
@Repository
public interface TaxTypeRepository extends JpaRepository<TaxType, Long> {

    /**
     * 根據稅別代碼查詢
     *
     * @param code 稅別代碼
     * @return 稅別（如存在）
     */
    Optional<TaxType> findByCode(String code);

    /**
     * 檢查稅別代碼是否存在
     *
     * @param code 稅別代碼
     * @return 是否存在
     */
    boolean existsByCode(String code);

    /**
     * 查詢所有啟用的稅別
     *
     * @return 啟用的稅別列表
     */
    List<TaxType> findByIsActiveTrueOrderByName();

    /**
     * 根據名稱模糊查詢
     *
     * @param name 名稱關鍵字
     * @return 稅別列表
     */
    List<TaxType> findByNameContaining(String name);
}
