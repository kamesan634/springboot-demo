package com.kamesan.erpdemo.inventory.repository;

import com.kamesan.erpdemo.inventory.entity.InventoryMovement;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 庫存異動資料存取層
 *
 * @author Kamesan
 * @version 1.0.0
 */
@Repository
public interface InventoryMovementRepository extends JpaRepository<InventoryMovement, Long> {

    /**
     * 根據商品 ID 查詢異動記錄
     *
     * @param productId 商品 ID
     * @param pageable  分頁參數
     * @return 異動記錄分頁
     */
    Page<InventoryMovement> findByProductIdOrderByCreatedAtDesc(Long productId, Pageable pageable);

    /**
     * 根據門市 ID 查詢異動記錄
     *
     * @param storeId  門市 ID
     * @param pageable 分頁參數
     * @return 異動記錄分頁
     */
    Page<InventoryMovement> findByStoreIdOrderByCreatedAtDesc(Long storeId, Pageable pageable);

    /**
     * 根據異動類型查詢
     *
     * @param type     異動類型
     * @param pageable 分頁參數
     * @return 異動記錄分頁
     */
    Page<InventoryMovement> findByTypeOrderByCreatedAtDesc(InventoryMovement.MovementType type, Pageable pageable);

    /**
     * 根據日期範圍查詢異動記錄
     *
     * @param startDate 開始日期
     * @param endDate   結束日期
     * @param pageable  分頁參數
     * @return 異動記錄分頁
     */
    Page<InventoryMovement> findByCreatedAtBetweenOrderByCreatedAtDesc(
            LocalDateTime startDate, LocalDateTime endDate, Pageable pageable);

    /**
     * 根據來源類型和來源 ID 查詢
     *
     * @param referenceType 來源類型
     * @param referenceId   來源 ID
     * @return 異動記錄列表
     */
    List<InventoryMovement> findByReferenceTypeAndReferenceIdOrderByCreatedAtDesc(
            String referenceType, Long referenceId);

    /**
     * 根據商品和門市查詢最新異動記錄
     *
     * @param productId 商品 ID
     * @param storeId   門市 ID
     * @param pageable  分頁參數
     * @return 異動記錄列表
     */
    @Query("SELECT m FROM InventoryMovement m WHERE m.product.id = :productId AND m.store.id = :storeId ORDER BY m.createdAt DESC")
    List<InventoryMovement> findLatestByProductAndStore(
            @Param("productId") Long productId,
            @Param("storeId") Long storeId,
            Pageable pageable);

    /**
     * 查詢所有異動記錄（按時間倒序）
     *
     * @param pageable 分頁參數
     * @return 異動記錄分頁
     */
    Page<InventoryMovement> findAllByOrderByCreatedAtDesc(Pageable pageable);

    /**
     * 根據商品 ID 查詢異動記錄（分頁）
     *
     * @param productId 商品 ID
     * @param pageable  分頁參數
     * @return 異動記錄分頁
     */
    Page<InventoryMovement> findByProductId(Long productId, Pageable pageable);
}
