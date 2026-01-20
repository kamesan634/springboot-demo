package com.kamesan.erpdemo.products.service;

import com.kamesan.erpdemo.products.entity.Product;
import com.kamesan.erpdemo.products.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * 商品服務層
 *
 * <p>處理商品相關的業務邏輯</p>
 *
 * @author Kamesan
 * @version 1.0.0
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;

    /**
     * 查詢所有商品（分頁）
     *
     * @param pageable 分頁參數
     * @return 商品分頁結果
     */
    @Transactional(readOnly = true)
    public Page<Product> findAll(Pageable pageable) {
        return productRepository.findAll(pageable);
    }

    /**
     * 根據 ID 查詢商品
     *
     * @param id 商品 ID
     * @return 商品（如存在）
     */
    @Transactional(readOnly = true)
    public Optional<Product> findById(Long id) {
        return productRepository.findById(id);
    }

    /**
     * 根據 SKU 查詢商品
     *
     * @param sku 商品編號
     * @return 商品（如存在）
     */
    @Transactional(readOnly = true)
    public Optional<Product> findBySku(String sku) {
        return productRepository.findBySku(sku);
    }

    /**
     * 根據關鍵字搜尋商品
     *
     * @param keyword  關鍵字
     * @param pageable 分頁參數
     * @return 商品分頁結果
     */
    @Transactional(readOnly = true)
    public Page<Product> searchByKeyword(String keyword, Pageable pageable) {
        return productRepository.searchByKeyword(keyword, pageable);
    }

    /**
     * 根據分類查詢商品
     *
     * @param categoryId 分類 ID
     * @param pageable   分頁參數
     * @return 商品分頁結果
     */
    @Transactional(readOnly = true)
    public Page<Product> findByCategory(Long categoryId, Pageable pageable) {
        return productRepository.findByCategoryId(categoryId, pageable);
    }

    /**
     * 查詢所有啟用的商品
     *
     * @return 商品列表
     */
    @Transactional(readOnly = true)
    public List<Product> findAllActive() {
        return productRepository.findByIsActiveTrue();
    }

    /**
     * 根據條碼查詢商品
     *
     * @param barcode 條碼
     * @return 商品（如存在）
     */
    @Transactional(readOnly = true)
    public Optional<Product> findByBarcode(String barcode) {
        return productRepository.findByBarcode(barcode);
    }

    /**
     * 儲存商品
     *
     * @param product 商品實體
     * @return 儲存後的商品
     */
    @Transactional
    public Product save(Product product) {
        log.info("儲存商品: {}", product.getSku());
        return productRepository.save(product);
    }

    /**
     * 刪除商品
     *
     * @param id 商品 ID
     */
    @Transactional
    public void delete(Long id) {
        log.info("刪除商品: {}", id);
        productRepository.deleteById(id);
    }

    /**
     * 檢查 SKU 是否存在
     *
     * @param sku 商品編號
     * @return 是否存在
     */
    @Transactional(readOnly = true)
    public boolean existsBySku(String sku) {
        return productRepository.existsBySku(sku);
    }

    /**
     * 檢查 SKU 是否存在（排除指定 ID）
     *
     * @param sku 商品編號
     * @param id  要排除的商品 ID
     * @return 是否存在
     */
    @Transactional(readOnly = true)
    public boolean existsBySkuAndIdNot(String sku, Long id) {
        return productRepository.findBySku(sku)
                .map(p -> !p.getId().equals(id))
                .orElse(false);
    }

    /**
     * 統計商品總數
     *
     * @return 商品總數
     */
    @Transactional(readOnly = true)
    public long count() {
        return productRepository.count();
    }
}
