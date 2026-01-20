package com.kamesan.erpdemo.products.repository;

import com.kamesan.erpdemo.products.entity.Category;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 商品分類資料存取層
 *
 * @author Kamesan
 * @version 1.0.0
 */
@Repository
public interface CategoryRepository extends JpaRepository<Category, Long> {

    /**
     * 根據分類代碼查詢
     *
     * @param code 分類代碼
     * @return 分類（如存在）
     */
    Optional<Category> findByCode(String code);

    /**
     * 檢查分類代碼是否存在
     *
     * @param code 分類代碼
     * @return 是否存在
     */
    boolean existsByCode(String code);

    /**
     * 查詢所有頂層分類
     *
     * @return 頂層分類列表
     */
    List<Category> findByParentIsNullOrderBySortOrder();

    /**
     * 根據父分類查詢子分類
     *
     * @param parentId 父分類 ID
     * @return 子分類列表
     */
    List<Category> findByParentIdOrderBySortOrder(Long parentId);

    /**
     * 查詢所有啟用的分類
     *
     * @return 啟用的分類列表
     */
    List<Category> findByIsActiveTrueOrderBySortOrder();
}
