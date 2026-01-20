package com.kamesan.erpdemo.products.controller;

import com.kamesan.erpdemo.products.entity.TaxType;
import com.kamesan.erpdemo.products.service.TaxTypeService;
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
 * 稅別控制器
 *
 * @author Kamesan
 * @version 1.0.0
 */
@Slf4j
@Controller
@RequestMapping("/tax-types")
@RequiredArgsConstructor
public class TaxTypeController {

    private final TaxTypeService taxTypeService;

    /**
     * 稅別列表頁面
     */
    @GetMapping
    public String list(@RequestParam(defaultValue = "0") int page,
                       @RequestParam(defaultValue = "20") int size,
                       Model model) {
        Page<TaxType> taxTypes = taxTypeService.findAll(
                PageRequest.of(page, size, Sort.by("name").ascending()));
        model.addAttribute("taxTypes", taxTypes);
        return "products/tax-types/list";
    }

    /**
     * 新增稅別表單
     */
    @GetMapping("/new")
    public String createForm(Model model) {
        model.addAttribute("taxType", new TaxType());
        model.addAttribute("isNew", true);
        return "products/tax-types/form";
    }

    /**
     * 編輯稅別表單
     */
    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        return taxTypeService.findById(id)
                .map(taxType -> {
                    model.addAttribute("taxType", taxType);
                    model.addAttribute("isNew", false);
                    return "products/tax-types/form";
                })
                .orElseGet(() -> {
                    redirectAttributes.addFlashAttribute("error", "找不到該稅別");
                    return "redirect:/tax-types";
                });
    }

    /**
     * 儲存稅別
     */
    @PostMapping("/save")
    public String save(@Valid @ModelAttribute TaxType taxType,
                       BindingResult result,
                       Model model,
                       RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            model.addAttribute("isNew", taxType.getId() == null);
            return "products/tax-types/form";
        }

        // 檢查代碼是否重複
        if (taxType.getId() == null && taxTypeService.existsByCode(taxType.getCode())) {
            result.rejectValue("code", "duplicate", "稅別代碼已存在");
            model.addAttribute("isNew", true);
            return "products/tax-types/form";
        }

        taxTypeService.save(taxType);
        redirectAttributes.addFlashAttribute("success",
                taxType.getId() == null ? "稅別新增成功" : "稅別更新成功");
        return "redirect:/tax-types";
    }

    /**
     * 刪除稅別
     */
    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            taxTypeService.delete(id);
            redirectAttributes.addFlashAttribute("success", "稅別刪除成功");
        } catch (Exception e) {
            log.error("刪除稅別失敗: {}", e.getMessage());
            redirectAttributes.addFlashAttribute("error", "刪除失敗，該稅別可能有關聯商品");
        }
        return "redirect:/tax-types";
    }
}
