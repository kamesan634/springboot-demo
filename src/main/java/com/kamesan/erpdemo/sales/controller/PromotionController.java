package com.kamesan.erpdemo.sales.controller;

import com.kamesan.erpdemo.sales.entity.Promotion;
import com.kamesan.erpdemo.sales.service.PromotionService;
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
 * 促銷活動控制器
 *
 * @author Kamesan
 * @version 1.0.0
 */
@Slf4j
@Controller
@RequestMapping("/promotions")
@RequiredArgsConstructor
public class PromotionController {

    private final PromotionService promotionService;

    /**
     * 促銷活動列表頁面
     */
    @GetMapping
    public String list(@RequestParam(defaultValue = "0") int page,
                       @RequestParam(defaultValue = "20") int size,
                       Model model) {
        Page<Promotion> promotions = promotionService.findAll(
                PageRequest.of(page, size, Sort.by("startDate").descending()));
        model.addAttribute("promotions", promotions);
        return "sales/promotions/list";
    }

    /**
     * 新增促銷活動表單
     */
    @GetMapping("/new")
    public String createForm(Model model) {
        model.addAttribute("promotion", new Promotion());
        model.addAttribute("types", Promotion.PromotionType.values());
        model.addAttribute("discountTypes", Promotion.DiscountType.values());
        model.addAttribute("isNew", true);
        return "sales/promotions/form";
    }

    /**
     * 編輯促銷活動表單
     */
    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        return promotionService.findById(id)
                .map(promotion -> {
                    model.addAttribute("promotion", promotion);
                    model.addAttribute("types", Promotion.PromotionType.values());
                    model.addAttribute("discountTypes", Promotion.DiscountType.values());
                    model.addAttribute("isNew", false);
                    return "sales/promotions/form";
                })
                .orElseGet(() -> {
                    redirectAttributes.addFlashAttribute("error", "找不到該促銷活動");
                    return "redirect:/promotions";
                });
    }

    /**
     * 儲存促銷活動
     */
    @PostMapping("/save")
    public String save(@Valid @ModelAttribute Promotion promotion,
                       BindingResult result,
                       Model model,
                       RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            model.addAttribute("types", Promotion.PromotionType.values());
            model.addAttribute("discountTypes", Promotion.DiscountType.values());
            model.addAttribute("isNew", promotion.getId() == null);
            return "sales/promotions/form";
        }

        // 檢查代碼是否重複
        if (promotion.getId() == null && promotionService.existsByCode(promotion.getCode())) {
            result.rejectValue("code", "duplicate", "促銷代碼已存在");
            model.addAttribute("types", Promotion.PromotionType.values());
            model.addAttribute("discountTypes", Promotion.DiscountType.values());
            model.addAttribute("isNew", true);
            return "sales/promotions/form";
        }

        promotionService.save(promotion);
        redirectAttributes.addFlashAttribute("success",
                promotion.getId() == null ? "促銷活動新增成功" : "促銷活動更新成功");
        return "redirect:/promotions";
    }

    /**
     * 刪除促銷活動
     */
    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            promotionService.delete(id);
            redirectAttributes.addFlashAttribute("success", "促銷活動刪除成功");
        } catch (Exception e) {
            log.error("刪除促銷活動失敗: {}", e.getMessage());
            redirectAttributes.addFlashAttribute("error", "刪除失敗: " + e.getMessage());
        }
        return "redirect:/promotions";
    }
}
