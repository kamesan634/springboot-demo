package com.kamesan.erpdemo.purchasing.repository;

import com.kamesan.erpdemo.purchasing.entity.PurchaseOrder;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * 採購單資料存取層
 *
 * @author Kamesan
 * @version 1.0.0
 */
@Repository
public interface PurchaseOrderRepository extends JpaRepository<PurchaseOrder, Long> {

    /*
     * ============================================================
     * 方案 D：JPQL Fetch Join（Demo 展示用）
     * ============================================================
     * 使用 JOIN FETCH 在 JPQL 查詢中一次載入關聯實體，
     * 避免 N+1 查詢問題和 LazyInitializationException。
     *
     * 優點：查詢效能好，一次 SQL 取得所有需要的資料
     * 缺點：需要為每種查詢條件撰寫專用方法，較難維護
     *
     * 注意：JOIN FETCH 與分頁一起使用時，Hibernate 會在記憶體中分頁
     *      （會有警告：HHH90003004），大資料量時不建議使用
     *
     * 正式環境建議：使用 @EntityGraph 較為簡潔
     * ============================================================
     */

    /**
     * 查詢所有採購單（含 Fetch Join 預載入關聯）
     *
     * @param pageable 分頁參數
     * @return 採購單分頁結果
     */
    @Query("SELECT DISTINCT po FROM PurchaseOrder po " +
           "LEFT JOIN FETCH po.supplier " +
           "LEFT JOIN FETCH po.store")
    Page<PurchaseOrder> findAllWithAssociations(Pageable pageable);

    /**
     * 根據狀態查詢採購單（含 Fetch Join）
     *
     * @param status   採購單狀態
     * @param pageable 分頁參數
     * @return 採購單分頁結果
     */
    @Query("SELECT DISTINCT po FROM PurchaseOrder po " +
           "LEFT JOIN FETCH po.supplier " +
           "LEFT JOIN FETCH po.store " +
           "WHERE po.status = :status")
    Page<PurchaseOrder> findByStatusWithAssociations(@Param("status") PurchaseOrder.POStatus status, Pageable pageable);

    /**
     * 搜尋採購單（含 Fetch Join）
     *
     * @param keyword  關鍵字
     * @param pageable 分頁參數
     * @return 採購單分頁結果
     */
    @Query("SELECT DISTINCT po FROM PurchaseOrder po " +
           "LEFT JOIN FETCH po.supplier " +
           "LEFT JOIN FETCH po.store " +
           "WHERE po.poNo LIKE %:keyword%")
    Page<PurchaseOrder> searchByKeywordWithAssociations(@Param("keyword") String keyword, Pageable pageable);

    /**
     * 根據採購單號查詢
     *
     * @param poNo 採購單號
     * @return 採購單（如存在）
     */
    Optional<PurchaseOrder> findByPoNo(String poNo);

    /**
     * 根據狀態查詢採購單
     *
     * @param status   採購單狀態
     * @param pageable 分頁參數
     * @return 採購單分頁結果
     */
    Page<PurchaseOrder> findByStatus(PurchaseOrder.POStatus status, Pageable pageable);

    /**
     * 根據供應商查詢採購單
     *
     * @param supplierId 供應商 ID
     * @param pageable   分頁參數
     * @return 採購單分頁結果
     */
    Page<PurchaseOrder> findBySupplierId(Long supplierId, Pageable pageable);

    /**
     * 搜尋採購單（根據採購單號）
     *
     * @param keyword  關鍵字
     * @param pageable 分頁參數
     * @return 採購單分頁結果
     */
    @Query("SELECT p FROM PurchaseOrder p WHERE p.poNo LIKE %:keyword%")
    Page<PurchaseOrder> searchByKeyword(@Param("keyword") String keyword, Pageable pageable);
}
