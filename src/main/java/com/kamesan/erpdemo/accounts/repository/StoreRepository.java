package com.kamesan.erpdemo.accounts.repository;

import com.kamesan.erpdemo.accounts.entity.Store;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 門市資料存取層
 *
 * @author Kamesan
 * @version 1.0.0
 */
@Repository
public interface StoreRepository extends JpaRepository<Store, Long> {

    /**
     * 根據門市代碼查詢
     *
     * @param code 門市代碼
     * @return 門市（如存在）
     */
    Optional<Store> findByCode(String code);

    /**
     * 檢查門市代碼是否存在
     *
     * @param code 門市代碼
     * @return 是否存在
     */
    boolean existsByCode(String code);

    /**
     * 查詢所有啟用的門市
     *
     * @return 啟用的門市列表
     */
    List<Store> findByIsActiveTrue();

    /**
     * 查詢所有啟用的門市（依名稱排序）
     *
     * @return 啟用的門市列表
     */
    List<Store> findByIsActiveTrueOrderByName();

    /**
     * 根據類型查詢門市
     *
     * @param type 門市類型
     * @return 門市列表
     */
    List<Store> findByType(Store.StoreType type);

    /**
     * 根據類型查詢啟用的門市
     *
     * @param type 門市類型
     * @return 門市列表
     */
    List<Store> findByTypeAndIsActiveTrue(Store.StoreType type);
}
