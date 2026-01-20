package com.kamesan.erpdemo.suppliers.repository;

import com.kamesan.erpdemo.suppliers.entity.Supplier;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 供應商資料存取層
 *
 * @author Kamesan
 * @version 1.0.0
 */
@Repository
public interface SupplierRepository extends JpaRepository<Supplier, Long> {

    /**
     * 根據供應商代碼查詢
     *
     * @param code 供應商代碼
     * @return 供應商（如存在）
     */
    Optional<Supplier> findByCode(String code);

    /**
     * 檢查供應商代碼是否存在
     *
     * @param code 供應商代碼
     * @return 是否存在
     */
    boolean existsByCode(String code);

    /**
     * 根據關鍵字搜尋供應商
     *
     * @param keyword  關鍵字（代碼或名稱）
     * @param pageable 分頁參數
     * @return 供應商分頁結果
     */
    @Query("SELECT s FROM Supplier s WHERE s.code LIKE %:keyword% OR s.name LIKE %:keyword%")
    Page<Supplier> searchByKeyword(@Param("keyword") String keyword, Pageable pageable);

    /**
     * 查詢所有啟用的供應商
     *
     * @return 供應商列表
     */
    List<Supplier> findByIsActiveTrue();

    /**
     * 查詢所有啟用的供應商（依名稱排序）
     *
     * @return 供應商列表
     */
    List<Supplier> findByIsActiveTrueOrderByName();
}
