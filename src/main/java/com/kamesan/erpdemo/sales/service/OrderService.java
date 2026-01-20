package com.kamesan.erpdemo.sales.service;

import com.kamesan.erpdemo.sales.entity.Order;
import com.kamesan.erpdemo.sales.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * 訂單服務層
 *
 * @author Kamesan
 * @version 1.0.0
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;

    /*
     * ============================================================
     * 方案 B：Service 層手動初始化關聯（Demo 展示用）
     * ============================================================
     * 在 @Transactional 範圍內，手動觸發懶加載關聯的載入。
     * 這樣當資料傳到 View 層時，關聯物件已經被初始化，
     * 不會拋出 LazyInitializationException。
     *
     * 優點：不需要修改 Repository，邏輯集中在 Service 層
     * 缺點：會有 N+1 查詢問題（每個 Order 都會觸發關聯查詢）
     *
     * 適用場景：資料量小、關聯簡單的情況
     * 正式環境建議：使用 @EntityGraph 或 DTO 投影以獲得更好效能
     * ============================================================
     */

    /**
     * 分頁查詢所有訂單（含手動初始化關聯）
     */
    @Transactional(readOnly = true)
    public Page<Order> findAll(Pageable pageable) {
        Page<Order> orders = orderRepository.findAll(pageable);
        initializeOrderAssociations(orders.getContent());
        return orders;
    }

    /**
     * 搜尋訂單（含手動初始化關聯）
     */
    @Transactional(readOnly = true)
    public Page<Order> search(String keyword, Pageable pageable) {
        Page<Order> orders = orderRepository.searchByKeyword(keyword, pageable);
        initializeOrderAssociations(orders.getContent());
        return orders;
    }

    /**
     * 根據狀態查詢訂單（含手動初始化關聯）
     */
    @Transactional(readOnly = true)
    public Page<Order> findByStatus(Order.OrderStatus status, Pageable pageable) {
        Page<Order> orders = orderRepository.findByStatus(status, pageable);
        initializeOrderAssociations(orders.getContent());
        return orders;
    }

    /**
     * 手動初始化訂單的關聯物件
     *
     * <p>在 Transaction 內觸發懶加載，避免 View 層發生 LazyInitializationException</p>
     *
     * @param orders 訂單列表
     */
    private void initializeOrderAssociations(List<Order> orders) {
        orders.forEach(order -> {
            // 初始化 Customer 關聯
            if (order.getCustomer() != null) {
                order.getCustomer().getName();
            }
            // 初始化 Store 關聯
            if (order.getStore() != null) {
                order.getStore().getName();
            }
        });
    }

    /**
     * 根據 ID 查詢
     */
    @Transactional(readOnly = true)
    public Optional<Order> findById(Long id) {
        return orderRepository.findById(id);
    }

    /**
     * 根據訂單編號查詢
     */
    @Transactional(readOnly = true)
    public Optional<Order> findByOrderNo(String orderNo) {
        return orderRepository.findByOrderNo(orderNo);
    }

    /**
     * 儲存訂單
     */
    @Transactional
    public Order save(Order order) {
        log.info("儲存訂單: {}", order.getOrderNo());
        return orderRepository.save(order);
    }

    /**
     * 更新訂單狀態
     */
    @Transactional
    public Order updateStatus(Long id, Order.OrderStatus newStatus) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("找不到該訂單"));
        order.setStatus(newStatus);
        log.info("訂單狀態更新: {} -> {}", order.getOrderNo(), newStatus);
        return orderRepository.save(order);
    }

    /**
     * 統計訂單總數
     */
    @Transactional(readOnly = true)
    public long count() {
        return orderRepository.count();
    }

    /**
     * 統計今日訂單數
     */
    @Transactional(readOnly = true)
    public long countToday() {
        LocalDateTime startOfDay = LocalDate.now().atStartOfDay();
        LocalDateTime endOfDay = startOfDay.plusDays(1);
        return orderRepository.countTodayOrders(startOfDay, endOfDay);
    }

    /**
     * 統計今日銷售額
     */
    @Transactional(readOnly = true)
    public BigDecimal getTodaySales() {
        LocalDateTime startOfDay = LocalDate.now().atStartOfDay();
        LocalDateTime endOfDay = startOfDay.plusDays(1);
        return orderRepository.sumTodaySales(startOfDay, endOfDay);
    }
}
