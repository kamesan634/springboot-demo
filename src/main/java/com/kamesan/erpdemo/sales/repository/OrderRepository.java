package com.kamesan.erpdemo.sales.repository;

import com.kamesan.erpdemo.sales.entity.Order;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * 訂單資料存取層
 *
 * @author Kamesan
 * @version 1.0.0
 */
@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {

    /**
     * 根據訂單編號查詢
     *
     * @param orderNo 訂單編號
     * @return 訂單（如存在）
     */
    Optional<Order> findByOrderNo(String orderNo);

    /**
     * 根據狀態查詢訂單
     *
     * @param status   訂單狀態
     * @param pageable 分頁參數
     * @return 訂單分頁結果
     */
    Page<Order> findByStatus(Order.OrderStatus status, Pageable pageable);

    /**
     * 根據門市查詢訂單
     *
     * @param storeId  門市 ID
     * @param pageable 分頁參數
     * @return 訂單分頁結果
     */
    Page<Order> findByStoreId(Long storeId, Pageable pageable);

    /**
     * 根據客戶查詢訂單
     *
     * @param customerId 客戶 ID
     * @param pageable   分頁參數
     * @return 訂單分頁結果
     */
    Page<Order> findByCustomerId(Long customerId, Pageable pageable);

    /**
     * 搜尋訂單（根據訂單編號）
     *
     * @param keyword  關鍵字
     * @param pageable 分頁參數
     * @return 訂單分頁結果
     */
    @Query("SELECT o FROM Order o WHERE o.orderNo LIKE %:keyword%")
    Page<Order> searchByKeyword(@Param("keyword") String keyword, Pageable pageable);

    /**
     * 查詢指定日期範圍的訂單
     *
     * @param startDate 開始日期
     * @param endDate   結束日期
     * @param pageable  分頁參數
     * @return 訂單分頁結果
     */
    Page<Order> findByOrderDateBetween(LocalDateTime startDate, LocalDateTime endDate, Pageable pageable);

    /**
     * 統計今日訂單數
     *
     * @param startOfDay 當日開始時間
     * @param endOfDay   當日結束時間
     * @return 訂單數
     */
    @Query("SELECT COUNT(o) FROM Order o WHERE o.orderDate BETWEEN :startOfDay AND :endOfDay AND o.status = 'COMPLETED'")
    long countTodayOrders(@Param("startOfDay") LocalDateTime startOfDay, @Param("endOfDay") LocalDateTime endOfDay);

    /**
     * 統計今日銷售額
     *
     * @param startOfDay 當日開始時間
     * @param endOfDay   當日結束時間
     * @return 銷售額
     */
    @Query("SELECT COALESCE(SUM(o.totalAmount), 0) FROM Order o WHERE o.orderDate BETWEEN :startOfDay AND :endOfDay AND o.status = 'COMPLETED'")
    BigDecimal sumTodaySales(@Param("startOfDay") LocalDateTime startOfDay, @Param("endOfDay") LocalDateTime endOfDay);

    /**
     * 統計待處理訂單數
     *
     * @return 待處理訂單數
     */
    long countByStatus(Order.OrderStatus status);

    /**
     * 查詢最近的訂單
     *
     * @param pageable 分頁參數
     * @return 訂單列表
     */
    @Query("SELECT o FROM Order o ORDER BY o.orderDate DESC")
    List<Order> findRecentOrders(Pageable pageable);
}
