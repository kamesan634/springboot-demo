package com.kamesan.erpdemo.products.controller;

import com.kamesan.erpdemo.products.entity.Unit;
import com.kamesan.erpdemo.products.service.UnitService;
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
 * 計量單位控制器
 *
 * @author Kamesan
 * @version 1.0.0
 */
@Slf4j
@Controller
@RequestMapping("/units")
@RequiredArgsConstructor
public class UnitController {

    private final UnitService unitService;

    /**
     * 單位列表頁面
     */
    @GetMapping
    public String list(@RequestParam(defaultValue = "0") int page,
                       @RequestParam(defaultValue = "20") int size,
                       Model model) {
        Page<Unit> units = unitService.findAll(
                PageRequest.of(page, size, Sort.by("name").ascending()));
        model.addAttribute("units", units);
        return "products/units/list";
    }

    /**
     * 新增單位表單
     */
    @GetMapping("/new")
    public String createForm(Model model) {
        model.addAttribute("unit", new Unit());
        model.addAttribute("isNew", true);
        return "products/units/form";
    }

    /**
     * 編輯單位表單
     */
    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        return unitService.findById(id)
                .map(unit -> {
                    model.addAttribute("unit", unit);
                    model.addAttribute("isNew", false);
                    return "products/units/form";
                })
                .orElseGet(() -> {
                    redirectAttributes.addFlashAttribute("error", "找不到該單位");
                    return "redirect:/units";
                });
    }

    /**
     * 儲存單位
     */
    @PostMapping("/save")
    public String save(@Valid @ModelAttribute Unit unit,
                       BindingResult result,
                       Model model,
                       RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            model.addAttribute("isNew", unit.getId() == null);
            return "products/units/form";
        }

        // 檢查代碼是否重複
        if (unit.getId() == null && unitService.existsByCode(unit.getCode())) {
            result.rejectValue("code", "duplicate", "單位代碼已存在");
            model.addAttribute("isNew", true);
            return "products/units/form";
        }

        unitService.save(unit);
        redirectAttributes.addFlashAttribute("success",
                unit.getId() == null ? "單位新增成功" : "單位更新成功");
        return "redirect:/units";
    }

    /**
     * 刪除單位
     */
    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            unitService.delete(id);
            redirectAttributes.addFlashAttribute("success", "單位刪除成功");
        } catch (Exception e) {
            log.error("刪除單位失敗: {}", e.getMessage());
            redirectAttributes.addFlashAttribute("error", "刪除失敗，該單位可能有關聯商品");
        }
        return "redirect:/units";
    }
}
