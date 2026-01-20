package com.kamesan.erpdemo.customers.repository;

import com.kamesan.erpdemo.customers.entity.CustomerLevel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 會員等級資料存取層
 *
 * @author Kamesan
 * @version 1.0.0
 */
@Repository
public interface CustomerLevelRepository extends JpaRepository<CustomerLevel, Long> {

    /**
     * 根據等級代碼查詢
     *
     * @param code 等級代碼
     * @return 會員等級（如存在）
     */
    Optional<CustomerLevel> findByCode(String code);

    /**
     * 檢查等級代碼是否存在
     *
     * @param code 等級代碼
     * @return 是否存在
     */
    boolean existsByCode(String code);

    /**
     * 查詢所有啟用的會員等級
     *
     * @return 會員等級列表
     */
    List<CustomerLevel> findByIsActiveTrueOrderByMinPoints();

    /**
     * 查詢所有會員等級（依點數門檻排序）
     *
     * @return 會員等級列表
     */
    List<CustomerLevel> findAllByOrderByMinPointsAsc();
}
