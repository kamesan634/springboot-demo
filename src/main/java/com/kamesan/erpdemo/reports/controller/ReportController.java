package com.kamesan.erpdemo.reports.controller;

import com.kamesan.erpdemo.inventory.service.InventoryService;
import com.kamesan.erpdemo.products.service.ProductService;
import com.kamesan.erpdemo.purchasing.service.PurchaseOrderService;
import com.kamesan.erpdemo.sales.service.OrderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.math.BigDecimal;

/**
 * 報表控制器
 *
 * @author Kamesan
 * @version 1.0.0
 */
@Slf4j
@Controller
@RequestMapping("/reports")
@RequiredArgsConstructor
public class ReportController {

    private final OrderService orderService;
    private final InventoryService inventoryService;
    private final PurchaseOrderService purchaseOrderService;
    private final ProductService productService;

    /**
     * 銷售報表頁面
     */
    @GetMapping("/sales")
    public String salesReport(Model model) {
        model.addAttribute("todayOrders", orderService.countToday());
        BigDecimal todaySales = orderService.getTodaySales();
        model.addAttribute("todaySales", todaySales != null ? todaySales : BigDecimal.ZERO);
        model.addAttribute("totalOrders", orderService.count());
        return "reports/sales";
    }

    /**
     * 庫存報表頁面
     */
    @GetMapping("/inventory")
    public String inventoryReport(Model model) {
        model.addAttribute("totalItems", inventoryService.countItems());
        model.addAttribute("lowStockCount", inventoryService.countLowStock());
        model.addAttribute("lowStockItems", inventoryService.findLowStock());
        model.addAttribute("totalProducts", productService.count());
        return "reports/inventory";
    }

    /**
     * 採購報表頁面
     */
    @GetMapping("/purchasing")
    public String purchasingReport(Model model) {
        model.addAttribute("totalPurchaseOrders", purchaseOrderService.count());
        return "reports/purchasing";
    }
}
