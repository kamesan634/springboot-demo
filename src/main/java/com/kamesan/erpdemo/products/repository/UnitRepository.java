package com.kamesan.erpdemo.products.repository;

import com.kamesan.erpdemo.products.entity.Unit;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 計量單位資料存取層
 *
 * @author Kamesan
 * @version 1.0.0
 */
@Repository
public interface UnitRepository extends JpaRepository<Unit, Long> {

    /**
     * 根據單位代碼查詢
     *
     * @param code 單位代碼
     * @return 單位（如存在）
     */
    Optional<Unit> findByCode(String code);

    /**
     * 檢查單位代碼是否存在
     *
     * @param code 單位代碼
     * @return 是否存在
     */
    boolean existsByCode(String code);

    /**
     * 查詢所有啟用的單位
     *
     * @return 啟用的單位列表
     */
    List<Unit> findByIsActiveTrueOrderByName();

    /**
     * 根據名稱模糊查詢
     *
     * @param name 名稱關鍵字
     * @return 單位列表
     */
    List<Unit> findByNameContaining(String name);
}
