package com.kamesan.erpdemo.purchasing.service;

import com.kamesan.erpdemo.purchasing.entity.PurchaseOrder;
import com.kamesan.erpdemo.purchasing.repository.PurchaseOrderRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

/**
 * 採購單服務層
 *
 * @author Kamesan
 * @version 1.0.0
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PurchaseOrderService {

    private final PurchaseOrderRepository purchaseOrderRepository;

    /*
     * ============================================================
     * 使用 Fetch Join 預載入關聯（Demo 展示用）
     * ============================================================
     * 呼叫 Repository 中的 *WithAssociations 方法，
     * 這些方法使用 JPQL JOIN FETCH 一次載入關聯實體。
     *
     * 正式環境建議：使用 @EntityGraph 較為簡潔
     * ============================================================
     */

    /**
     * 分頁查詢所有採購單（使用 Fetch Join）
     */
    @Transactional(readOnly = true)
    public Page<PurchaseOrder> findAll(Pageable pageable) {
        return purchaseOrderRepository.findAllWithAssociations(pageable);
    }

    /**
     * 搜尋採購單（使用 Fetch Join）
     */
    @Transactional(readOnly = true)
    public Page<PurchaseOrder> search(String keyword, Pageable pageable) {
        return purchaseOrderRepository.searchByKeywordWithAssociations(keyword, pageable);
    }

    /**
     * 根據狀態查詢採購單（使用 Fetch Join）
     */
    @Transactional(readOnly = true)
    public Page<PurchaseOrder> findByStatus(PurchaseOrder.POStatus status, Pageable pageable) {
        return purchaseOrderRepository.findByStatusWithAssociations(status, pageable);
    }

    /**
     * 根據供應商查詢採購單
     */
    @Transactional(readOnly = true)
    public Page<PurchaseOrder> findBySupplier(Long supplierId, Pageable pageable) {
        return purchaseOrderRepository.findBySupplierId(supplierId, pageable);
    }

    /**
     * 根據 ID 查詢
     */
    @Transactional(readOnly = true)
    public Optional<PurchaseOrder> findById(Long id) {
        return purchaseOrderRepository.findById(id);
    }

    /**
     * 根據採購單號查詢
     */
    @Transactional(readOnly = true)
    public Optional<PurchaseOrder> findByPoNo(String poNo) {
        return purchaseOrderRepository.findByPoNo(poNo);
    }

    /**
     * 儲存採購單
     */
    @Transactional
    public PurchaseOrder save(PurchaseOrder purchaseOrder) {
        log.info("儲存採購單: {}", purchaseOrder.getPoNo());
        return purchaseOrderRepository.save(purchaseOrder);
    }

    /**
     * 更新採購單狀態
     */
    @Transactional
    public PurchaseOrder updateStatus(Long id, PurchaseOrder.POStatus newStatus) {
        PurchaseOrder po = purchaseOrderRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("找不到該採購單"));
        po.setStatus(newStatus);
        log.info("採購單狀態更新: {} -> {}", po.getPoNo(), newStatus);
        return purchaseOrderRepository.save(po);
    }

    /**
     * 刪除採購單
     */
    @Transactional
    public void delete(Long id) {
        log.info("刪除採購單: {}", id);
        purchaseOrderRepository.deleteById(id);
    }

    /**
     * 統計採購單總數
     */
    @Transactional(readOnly = true)
    public long count() {
        return purchaseOrderRepository.count();
    }
}
