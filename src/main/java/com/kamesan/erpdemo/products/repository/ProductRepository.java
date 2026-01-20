package com.kamesan.erpdemo.products.repository;

import com.kamesan.erpdemo.products.entity.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 商品資料存取層
 *
 * @author Kamesan
 * @version 1.0.0
 */
@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {

    /*
     * ============================================================
     * @EntityGraph 使用說明（Demo 展示用）
     * ============================================================
     * 因為設定了 spring.jpa.open-in-view=false（正確做法），
     * 當 Controller 返回資料給 View 時，Hibernate Session 已關閉，
     * 若 View 嘗試存取懶加載的關聯物件會拋出 LazyInitializationException。
     *
     * @EntityGraph 可在查詢時指定要一併載入的關聯，
     * 透過 LEFT JOIN 一次撈回，避免 N+1 問題。
     *
     * 注意：此 Demo 為簡化起見，統一載入所有關聯。
     * 正式環境應依據各頁面需求，建立不同的查詢方法或 DTO 投影。
     * ============================================================
     */

    /**
     * 查詢所有商品（含關聯）
     *
     * @param pageable 分頁參數
     * @return 商品分頁結果
     */
    @Override
    @EntityGraph(attributePaths = {"category", "unit", "taxType"})
    Page<Product> findAll(Pageable pageable);

    /**
     * 根據 SKU 查詢商品
     *
     * @param sku 商品編號
     * @return 商品（如存在）
     */
    Optional<Product> findBySku(String sku);

    /**
     * 檢查 SKU 是否存在
     *
     * @param sku 商品編號
     * @return 是否存在
     */
    boolean existsBySku(String sku);

    /**
     * 根據關鍵字搜尋商品（含關聯）
     *
     * @param keyword  關鍵字（SKU 或名稱）
     * @param pageable 分頁參數
     * @return 商品分頁結果
     */
    @EntityGraph(attributePaths = {"category", "unit", "taxType"})
    @Query("SELECT p FROM Product p WHERE p.sku LIKE %:keyword% OR p.name LIKE %:keyword%")
    Page<Product> searchByKeyword(@Param("keyword") String keyword, Pageable pageable);

    /**
     * 根據分類查詢商品（含關聯）
     *
     * @param categoryId 分類 ID
     * @param pageable   分頁參數
     * @return 商品分頁結果
     */
    @EntityGraph(attributePaths = {"category", "unit", "taxType"})
    Page<Product> findByCategoryId(Long categoryId, Pageable pageable);

    /**
     * 查詢所有啟用的商品
     *
     * @return 啟用的商品列表
     */
    List<Product> findByIsActiveTrue();

    /**
     * 根據條碼查詢商品
     *
     * @param barcode 條碼
     * @return 商品（如存在）
     */
    @Query("SELECT p FROM Product p JOIN p.barcodes b WHERE b.barcode = :barcode")
    Optional<Product> findByBarcode(@Param("barcode") String barcode);
}
