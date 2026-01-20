package com.kamesan.erpdemo.inventory.service;

import com.kamesan.erpdemo.inventory.entity.Inventory;
import com.kamesan.erpdemo.inventory.entity.InventoryMovement;
import com.kamesan.erpdemo.inventory.repository.InventoryMovementRepository;
import com.kamesan.erpdemo.inventory.repository.InventoryRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * 庫存服務層
 *
 * @author Kamesan
 * @version 1.0.0
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class InventoryService {

    private final InventoryRepository inventoryRepository;
    private final InventoryMovementRepository movementRepository;

    /*
     * ============================================================
     * 方案 B：Service 層手動初始化關聯（Demo 展示用）
     * ============================================================
     * 在 @Transactional 範圍內，手動觸發懶加載關聯的載入。
     * 這樣當資料傳到 View 層時，關聯物件已經被初始化，
     * 不會拋出 LazyInitializationException。
     *
     * 優點：不需要修改 Repository，邏輯集中在 Service 層
     * 缺點：會有 N+1 查詢問題（每個 Inventory 都會觸發關聯查詢）
     *
     * 適用場景：資料量小、關聯簡單的情況
     * 正式環境建議：使用 @EntityGraph 或 DTO 投影以獲得更好效能
     * ============================================================
     */

    /**
     * 分頁查詢所有庫存（含手動初始化關聯）
     */
    @Transactional(readOnly = true)
    public Page<Inventory> findAll(Pageable pageable) {
        Page<Inventory> inventories = inventoryRepository.findAll(pageable);
        initializeInventoryAssociations(inventories.getContent());
        return inventories;
    }

    /**
     * 搜尋庫存（根據商品名稱或 SKU，含手動初始化關聯）
     */
    @Transactional(readOnly = true)
    public Page<Inventory> search(String keyword, Pageable pageable) {
        Page<Inventory> inventories = inventoryRepository.searchByKeyword(keyword, pageable);
        initializeInventoryAssociations(inventories.getContent());
        return inventories;
    }

    /**
     * 查詢低庫存商品（含手動初始化關聯）
     */
    @Transactional(readOnly = true)
    public List<Inventory> findLowStock() {
        List<Inventory> inventories = inventoryRepository.findLowStockItems();
        initializeInventoryAssociations(inventories);
        return inventories;
    }

    /**
     * 手動初始化庫存的關聯物件
     *
     * <p>在 Transaction 內觸發懶加載，避免 View 層發生 LazyInitializationException</p>
     *
     * @param inventories 庫存列表
     */
    private void initializeInventoryAssociations(List<Inventory> inventories) {
        inventories.forEach(inv -> {
            // 初始化 Product 關聯
            if (inv.getProduct() != null) {
                inv.getProduct().getName(); // 觸發載入
                inv.getProduct().getSku();
                inv.getProduct().getMinStock();
                // 初始化 Product 的 Unit 關聯
                if (inv.getProduct().getUnit() != null) {
                    inv.getProduct().getUnit().getName();
                }
            }
            // 初始化 Store 關聯
            if (inv.getStore() != null) {
                inv.getStore().getName();
            }
        });
    }

    /**
     * 根據 ID 查詢
     */
    @Transactional(readOnly = true)
    public Optional<Inventory> findById(Long id) {
        return inventoryRepository.findById(id);
    }

    /**
     * 根據商品和門市查詢庫存
     */
    @Transactional(readOnly = true)
    public Optional<Inventory> findByProductAndStore(Long productId, Long storeId) {
        return inventoryRepository.findByProductIdAndStoreId(productId, storeId);
    }

    /**
     * 庫存調整
     */
    @Transactional
    public Inventory adjust(Long inventoryId, Integer adjustmentQty, String reason, String operator) {
        Inventory inventory = inventoryRepository.findById(inventoryId)
                .orElseThrow(() -> new RuntimeException("找不到該庫存記錄"));

        int beforeQty = inventory.getQuantity();
        int afterQty = beforeQty + adjustmentQty;

        if (afterQty < 0) {
            throw new RuntimeException("調整後庫存不可為負數");
        }

        inventory.setQuantity(afterQty);
        inventoryRepository.save(inventory);

        // 建立異動記錄
        InventoryMovement movement = InventoryMovement.builder()
                .product(inventory.getProduct())
                .store(inventory.getStore())
                .type(InventoryMovement.MovementType.ADJUST)
                .quantity(Math.abs(adjustmentQty))
                .beforeQty(beforeQty)
                .afterQty(afterQty)
                .note(reason)
                .createdBy(operator)
                .build();
        movementRepository.save(movement);

        log.info("庫存調整: inventory={}, adjustment={}, before={}, after={}",
                inventoryId, adjustmentQty, beforeQty, afterQty);

        return inventory;
    }

    /**
     * 查詢庫存異動記錄
     */
    @Transactional(readOnly = true)
    public Page<InventoryMovement> findMovements(Pageable pageable) {
        return movementRepository.findAll(pageable);
    }

    /**
     * 根據商品查詢異動記錄
     */
    @Transactional(readOnly = true)
    public Page<InventoryMovement> findMovementsByProduct(Long productId, Pageable pageable) {
        return movementRepository.findByProductId(productId, pageable);
    }

    /**
     * 統計庫存總項目數
     */
    @Transactional(readOnly = true)
    public long countItems() {
        return inventoryRepository.count();
    }

    /**
     * 統計低庫存項目數
     */
    @Transactional(readOnly = true)
    public long countLowStock() {
        return inventoryRepository.countLowStock();
    }
}
