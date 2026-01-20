package com.kamesan.erpdemo.sales.controller;

import com.kamesan.erpdemo.sales.entity.Order;
import com.kamesan.erpdemo.sales.service.OrderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * 訂單控制器
 *
 * @author Kamesan
 * @version 1.0.0
 */
@Slf4j
@Controller
@RequestMapping("/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    /**
     * 訂單列表頁面
     */
    @GetMapping
    public String list(@RequestParam(defaultValue = "0") int page,
                       @RequestParam(defaultValue = "20") int size,
                       @RequestParam(required = false) String keyword,
                       @RequestParam(required = false) String status,
                       Model model) {
        Page<Order> orders;
        if (keyword != null && !keyword.isBlank()) {
            orders = orderService.search(keyword.trim(),
                    PageRequest.of(page, size, Sort.by("createdAt").descending()));
            model.addAttribute("keyword", keyword);
        } else if (status != null && !status.isBlank()) {
            Order.OrderStatus orderStatus = Order.OrderStatus.valueOf(status);
            orders = orderService.findByStatus(orderStatus,
                    PageRequest.of(page, size, Sort.by("createdAt").descending()));
            model.addAttribute("status", status);
        } else {
            orders = orderService.findAll(
                    PageRequest.of(page, size, Sort.by("createdAt").descending()));
        }
        model.addAttribute("orders", orders);
        model.addAttribute("statuses", Order.OrderStatus.values());
        return "sales/orders/list";
    }

    /**
     * 訂單詳細頁面
     */
    @GetMapping("/{id}")
    public String detail(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        return orderService.findById(id)
                .map(order -> {
                    model.addAttribute("order", order);
                    model.addAttribute("statuses", Order.OrderStatus.values());
                    return "sales/orders/detail";
                })
                .orElseGet(() -> {
                    redirectAttributes.addFlashAttribute("error", "找不到該訂單");
                    return "redirect:/orders";
                });
    }

    /**
     * 更新訂單狀態
     */
    @PostMapping("/{id}/status")
    public String updateStatus(@PathVariable Long id,
                               @RequestParam String status,
                               RedirectAttributes redirectAttributes) {
        try {
            Order.OrderStatus newStatus = Order.OrderStatus.valueOf(status);
            orderService.updateStatus(id, newStatus);
            redirectAttributes.addFlashAttribute("success", "訂單狀態已更新");
        } catch (Exception e) {
            log.error("更新訂單狀態失敗: {}", e.getMessage());
            redirectAttributes.addFlashAttribute("error", "更新失敗: " + e.getMessage());
        }
        return "redirect:/orders/" + id;
    }
}
