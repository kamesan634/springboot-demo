package com.kamesan.erpdemo.suppliers.controller;

import com.kamesan.erpdemo.suppliers.entity.Supplier;
import com.kamesan.erpdemo.suppliers.service.SupplierService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * 供應商控制器
 *
 * @author Kamesan
 * @version 1.0.0
 */
@Slf4j
@Controller
@RequestMapping("/suppliers")
@RequiredArgsConstructor
public class SupplierController {

    private final SupplierService supplierService;

    /**
     * 供應商列表頁面
     */
    @GetMapping
    public String list(@RequestParam(defaultValue = "0") int page,
                       @RequestParam(defaultValue = "20") int size,
                       @RequestParam(required = false) String keyword,
                       Model model) {
        Page<Supplier> suppliers;
        if (keyword != null && !keyword.isBlank()) {
            suppliers = supplierService.search(keyword.trim(),
                    PageRequest.of(page, size, Sort.by("name").ascending()));
            model.addAttribute("keyword", keyword);
        } else {
            suppliers = supplierService.findAll(
                    PageRequest.of(page, size, Sort.by("name").ascending()));
        }
        model.addAttribute("suppliers", suppliers);
        return "suppliers/list";
    }

    /**
     * 新增供應商表單
     */
    @GetMapping("/new")
    public String createForm(Model model) {
        model.addAttribute("supplier", new Supplier());
        model.addAttribute("isNew", true);
        return "suppliers/form";
    }

    /**
     * 編輯供應商表單
     */
    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        return supplierService.findById(id)
                .map(supplier -> {
                    model.addAttribute("supplier", supplier);
                    model.addAttribute("isNew", false);
                    return "suppliers/form";
                })
                .orElseGet(() -> {
                    redirectAttributes.addFlashAttribute("error", "找不到該供應商");
                    return "redirect:/suppliers";
                });
    }

    /**
     * 儲存供應商
     */
    @PostMapping("/save")
    public String save(@Valid @ModelAttribute Supplier supplier,
                       BindingResult result,
                       Model model,
                       RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            model.addAttribute("isNew", supplier.getId() == null);
            return "suppliers/form";
        }

        // 檢查代碼是否重複
        if (supplier.getId() == null && supplierService.existsByCode(supplier.getCode())) {
            result.rejectValue("code", "duplicate", "供應商代碼已存在");
            model.addAttribute("isNew", true);
            return "suppliers/form";
        }

        supplierService.save(supplier);
        redirectAttributes.addFlashAttribute("success",
                supplier.getId() == null ? "供應商新增成功" : "供應商更新成功");
        return "redirect:/suppliers";
    }

    /**
     * 刪除供應商
     */
    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            supplierService.delete(id);
            redirectAttributes.addFlashAttribute("success", "供應商刪除成功");
        } catch (Exception e) {
            log.error("刪除供應商失敗: {}", e.getMessage());
            redirectAttributes.addFlashAttribute("error", "刪除失敗，該供應商可能有關聯採購單");
        }
        return "redirect:/suppliers";
    }
}
