package com.kamesan.erpdemo.inventory.repository;

import com.kamesan.erpdemo.inventory.entity.Inventory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 庫存資料存取層
 *
 * @author Kamesan
 * @version 1.0.0
 */
@Repository
public interface InventoryRepository extends JpaRepository<Inventory, Long> {

    /**
     * 根據商品和門市查詢庫存
     *
     * @param productId 商品 ID
     * @param storeId   門市 ID
     * @return 庫存（如存在）
     */
    Optional<Inventory> findByProductIdAndStoreId(Long productId, Long storeId);

    /**
     * 根據門市查詢所有庫存
     *
     * @param storeId  門市 ID
     * @param pageable 分頁參數
     * @return 庫存分頁結果
     */
    Page<Inventory> findByStoreId(Long storeId, Pageable pageable);

    /**
     * 根據商品查詢所有庫存
     *
     * @param productId 商品 ID
     * @return 庫存列表
     */
    List<Inventory> findByProductId(Long productId);

    /**
     * 搜尋庫存（根據商品編號或名稱）
     *
     * @param keyword  關鍵字
     * @param pageable 分頁參數
     * @return 庫存分頁結果
     */
    @Query("SELECT i FROM Inventory i WHERE i.product.sku LIKE %:keyword% OR i.product.name LIKE %:keyword%")
    Page<Inventory> searchByKeyword(@Param("keyword") String keyword, Pageable pageable);

    /**
     * 查詢低庫存商品
     *
     * @param pageable 分頁參數
     * @return 低庫存商品列表
     */
    @Query("SELECT i FROM Inventory i WHERE i.quantity <= i.safetyStock")
    Page<Inventory> findLowStock(Pageable pageable);

    /**
     * 統計低庫存商品數量
     *
     * @return 低庫存商品數量
     */
    @Query("SELECT COUNT(i) FROM Inventory i WHERE i.quantity <= i.safetyStock")
    long countLowStock();

    /**
     * 查詢低庫存商品列表
     *
     * @return 低庫存商品列表
     */
    @Query("SELECT i FROM Inventory i WHERE i.quantity <= i.safetyStock")
    List<Inventory> findLowStockItems();
}
