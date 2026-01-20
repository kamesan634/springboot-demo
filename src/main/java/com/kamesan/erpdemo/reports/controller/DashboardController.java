package com.kamesan.erpdemo.reports.controller;

import com.kamesan.erpdemo.customers.service.CustomerService;
import com.kamesan.erpdemo.inventory.service.InventoryService;
import com.kamesan.erpdemo.products.service.ProductService;
import com.kamesan.erpdemo.sales.service.OrderService;
import com.kamesan.erpdemo.suppliers.service.SupplierService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.math.BigDecimal;

/**
 * Dashboard 控制器
 *
 * <p>顯示首頁儀表板，包含銷售統計、庫存警示等資訊</p>
 *
 * @author Kamesan
 * @version 1.0.0
 */
@Slf4j
@Controller
@RequiredArgsConstructor
public class DashboardController {

    private final OrderService orderService;
    private final InventoryService inventoryService;
    private final ProductService productService;
    private final CustomerService customerService;
    private final SupplierService supplierService;

    /**
     * 顯示 Dashboard 首頁
     *
     * @param model 模型物件
     * @return Dashboard 視圖名稱
     */
    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        log.debug("載入 Dashboard 頁面");

        // 設定當前選單
        model.addAttribute("activeMenu", "dashboard");

        // 今日銷售統計
        BigDecimal todaySales = orderService.getTodaySales();
        model.addAttribute("todaySales", todaySales != null ? todaySales : BigDecimal.ZERO);
        model.addAttribute("todayOrders", orderService.countToday());

        // 總訂單數
        model.addAttribute("totalOrders", orderService.count());

        // 庫存警示
        model.addAttribute("lowStockCount", inventoryService.countLowStock());
        model.addAttribute("lowStockItems", inventoryService.findLowStock());

        // 統計資訊
        model.addAttribute("totalProducts", productService.count());
        model.addAttribute("totalCustomers", customerService.count());
        model.addAttribute("totalSuppliers", supplierService.count());

        return "dashboard/index";
    }
}
