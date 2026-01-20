package com.kamesan.erpdemo.purchasing.controller;

import com.kamesan.erpdemo.purchasing.entity.PurchaseOrder;
import com.kamesan.erpdemo.purchasing.service.PurchaseOrderService;
import com.kamesan.erpdemo.suppliers.service.SupplierService;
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
 * 採購單控制器
 *
 * @author Kamesan
 * @version 1.0.0
 */
@Slf4j
@Controller
@RequestMapping("/purchase-orders")
@RequiredArgsConstructor
public class PurchaseOrderController {

    private final PurchaseOrderService purchaseOrderService;
    private final SupplierService supplierService;

    /**
     * 採購單列表頁面
     */
    @GetMapping
    public String list(@RequestParam(defaultValue = "0") int page,
                       @RequestParam(defaultValue = "20") int size,
                       @RequestParam(required = false) String keyword,
                       @RequestParam(required = false) String status,
                       Model model) {
        Page<PurchaseOrder> purchaseOrders;
        if (keyword != null && !keyword.isBlank()) {
            purchaseOrders = purchaseOrderService.search(keyword.trim(),
                    PageRequest.of(page, size, Sort.by("createdAt").descending()));
            model.addAttribute("keyword", keyword);
        } else if (status != null && !status.isBlank()) {
            PurchaseOrder.POStatus poStatus = PurchaseOrder.POStatus.valueOf(status);
            purchaseOrders = purchaseOrderService.findByStatus(poStatus,
                    PageRequest.of(page, size, Sort.by("createdAt").descending()));
            model.addAttribute("status", status);
        } else {
            purchaseOrders = purchaseOrderService.findAll(
                    PageRequest.of(page, size, Sort.by("createdAt").descending()));
        }
        model.addAttribute("purchaseOrders", purchaseOrders);
        model.addAttribute("statuses", PurchaseOrder.POStatus.values());
        return "purchasing/list";
    }

    /**
     * 採購單詳細頁面
     */
    @GetMapping("/{id}")
    public String detail(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        return purchaseOrderService.findById(id)
                .map(po -> {
                    model.addAttribute("purchaseOrder", po);
                    model.addAttribute("statuses", PurchaseOrder.POStatus.values());
                    return "purchasing/detail";
                })
                .orElseGet(() -> {
                    redirectAttributes.addFlashAttribute("error", "找不到該採購單");
                    return "redirect:/purchase-orders";
                });
    }

    /**
     * 新增採購單表單
     */
    @GetMapping("/new")
    public String createForm(Model model) {
        model.addAttribute("purchaseOrder", new PurchaseOrder());
        model.addAttribute("suppliers", supplierService.findAllActive());
        model.addAttribute("isNew", true);
        return "purchasing/form";
    }

    /**
     * 更新採購單狀態
     */
    @PostMapping("/{id}/status")
    public String updateStatus(@PathVariable Long id,
                               @RequestParam String status,
                               RedirectAttributes redirectAttributes) {
        try {
            PurchaseOrder.POStatus newStatus = PurchaseOrder.POStatus.valueOf(status);
            purchaseOrderService.updateStatus(id, newStatus);
            redirectAttributes.addFlashAttribute("success", "採購單狀態已更新");
        } catch (Exception e) {
            log.error("更新採購單狀態失敗: {}", e.getMessage());
            redirectAttributes.addFlashAttribute("error", "更新失敗: " + e.getMessage());
        }
        return "redirect:/purchase-orders/" + id;
    }

    /**
     * 刪除採購單
     */
    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            purchaseOrderService.delete(id);
            redirectAttributes.addFlashAttribute("success", "採購單刪除成功");
        } catch (Exception e) {
            log.error("刪除採購單失敗: {}", e.getMessage());
            redirectAttributes.addFlashAttribute("error", "刪除失敗: " + e.getMessage());
        }
        return "redirect:/purchase-orders";
    }
}
