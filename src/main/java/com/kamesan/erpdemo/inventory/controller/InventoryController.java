package com.kamesan.erpdemo.inventory.controller;

import com.kamesan.erpdemo.inventory.entity.Inventory;
import com.kamesan.erpdemo.inventory.entity.InventoryMovement;
import com.kamesan.erpdemo.inventory.service.InventoryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * 庫存控制器
 *
 * @author Kamesan
 * @version 1.0.0
 */
@Slf4j
@Controller
@RequestMapping("/inventory")
@RequiredArgsConstructor
public class InventoryController {

    private final InventoryService inventoryService;

    /**
     * 庫存列表頁面
     */
    @GetMapping
    public String list(@RequestParam(defaultValue = "0") int page,
                       @RequestParam(defaultValue = "20") int size,
                       @RequestParam(required = false) String keyword,
                       @RequestParam(required = false) Boolean lowStock,
                       Model model) {
        Page<Inventory> inventories;
        if (keyword != null && !keyword.isBlank()) {
            inventories = inventoryService.search(keyword.trim(),
                    PageRequest.of(page, size, Sort.by("product.name").ascending()));
            model.addAttribute("keyword", keyword);
        } else {
            inventories = inventoryService.findAll(
                    PageRequest.of(page, size, Sort.by("product.name").ascending()));
        }

        model.addAttribute("inventories", inventories);
        model.addAttribute("lowStockItems", inventoryService.findLowStock());
        model.addAttribute("lowStock", lowStock);
        return "inventory/list";
    }

    /**
     * 庫存異動記錄頁面
     */
    @GetMapping("/movements")
    public String movements(@RequestParam(defaultValue = "0") int page,
                            @RequestParam(defaultValue = "20") int size,
                            @RequestParam(required = false) Long productId,
                            Model model) {
        Page<InventoryMovement> movements;
        if (productId != null) {
            movements = inventoryService.findMovementsByProduct(productId,
                    PageRequest.of(page, size, Sort.by("createdAt").descending()));
            model.addAttribute("productId", productId);
        } else {
            movements = inventoryService.findMovements(
                    PageRequest.of(page, size, Sort.by("createdAt").descending()));
        }
        model.addAttribute("movements", movements);
        return "inventory/movements";
    }

    /**
     * 庫存調整表單
     */
    @GetMapping("/{id}/adjust")
    public String adjustForm(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        return inventoryService.findById(id)
                .map(inventory -> {
                    model.addAttribute("inventory", inventory);
                    return "inventory/adjust";
                })
                .orElseGet(() -> {
                    redirectAttributes.addFlashAttribute("error", "找不到該庫存記錄");
                    return "redirect:/inventory";
                });
    }

    /**
     * 執行庫存調整
     */
    @PostMapping("/{id}/adjust")
    public String adjust(@PathVariable Long id,
                         @RequestParam Integer adjustmentQty,
                         @RequestParam(required = false) String reason,
                         @AuthenticationPrincipal UserDetails userDetails,
                         RedirectAttributes redirectAttributes) {
        try {
            String operator = userDetails != null ? userDetails.getUsername() : "system";
            inventoryService.adjust(id, adjustmentQty, reason, operator);
            redirectAttributes.addFlashAttribute("success", "庫存調整成功");
        } catch (Exception e) {
            log.error("庫存調整失敗: {}", e.getMessage());
            redirectAttributes.addFlashAttribute("error", "庫存調整失敗: " + e.getMessage());
        }
        return "redirect:/inventory";
    }
}
