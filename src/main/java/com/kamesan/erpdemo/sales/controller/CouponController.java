package com.kamesan.erpdemo.sales.controller;

import com.kamesan.erpdemo.sales.entity.Coupon;
import com.kamesan.erpdemo.sales.service.CouponService;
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
 * 優惠券控制器
 *
 * @author Kamesan
 * @version 1.0.0
 */
@Slf4j
@Controller
@RequestMapping("/coupons")
@RequiredArgsConstructor
public class CouponController {

    private final CouponService couponService;

    /**
     * 優惠券列表頁面
     */
    @GetMapping
    public String list(@RequestParam(defaultValue = "0") int page,
                       @RequestParam(defaultValue = "20") int size,
                       Model model) {
        Page<Coupon> coupons = couponService.findAll(
                PageRequest.of(page, size, Sort.by("startDate").descending()));
        model.addAttribute("coupons", coupons);
        return "sales/coupons/list";
    }

    /**
     * 新增優惠券表單
     */
    @GetMapping("/new")
    public String createForm(Model model) {
        model.addAttribute("coupon", new Coupon());
        model.addAttribute("discountTypes", Coupon.DiscountType.values());
        model.addAttribute("isNew", true);
        return "sales/coupons/form";
    }

    /**
     * 編輯優惠券表單
     */
    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        return couponService.findById(id)
                .map(coupon -> {
                    model.addAttribute("coupon", coupon);
                    model.addAttribute("discountTypes", Coupon.DiscountType.values());
                    model.addAttribute("isNew", false);
                    return "sales/coupons/form";
                })
                .orElseGet(() -> {
                    redirectAttributes.addFlashAttribute("error", "找不到該優惠券");
                    return "redirect:/coupons";
                });
    }

    /**
     * 儲存優惠券
     */
    @PostMapping("/save")
    public String save(@Valid @ModelAttribute Coupon coupon,
                       BindingResult result,
                       Model model,
                       RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            model.addAttribute("discountTypes", Coupon.DiscountType.values());
            model.addAttribute("isNew", coupon.getId() == null);
            return "sales/coupons/form";
        }

        // 檢查代碼是否重複
        if (coupon.getId() == null && couponService.existsByCode(coupon.getCode())) {
            result.rejectValue("code", "duplicate", "優惠券代碼已存在");
            model.addAttribute("discountTypes", Coupon.DiscountType.values());
            model.addAttribute("isNew", true);
            return "sales/coupons/form";
        }

        couponService.save(coupon);
        redirectAttributes.addFlashAttribute("success",
                coupon.getId() == null ? "優惠券新增成功" : "優惠券更新成功");
        return "redirect:/coupons";
    }

    /**
     * 刪除優惠券
     */
    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            couponService.delete(id);
            redirectAttributes.addFlashAttribute("success", "優惠券刪除成功");
        } catch (Exception e) {
            log.error("刪除優惠券失敗: {}", e.getMessage());
            redirectAttributes.addFlashAttribute("error", "刪除失敗: " + e.getMessage());
        }
        return "redirect:/coupons";
    }
}
