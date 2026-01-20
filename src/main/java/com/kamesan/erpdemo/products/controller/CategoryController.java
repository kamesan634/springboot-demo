package com.kamesan.erpdemo.products.controller;

import com.kamesan.erpdemo.products.entity.Category;
import com.kamesan.erpdemo.products.service.CategoryService;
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
 * 商品分類控制器
 *
 * @author Kamesan
 * @version 1.0.0
 */
@Slf4j
@Controller
@RequestMapping("/categories")
@RequiredArgsConstructor
public class CategoryController {

    private final CategoryService categoryService;

    /**
     * 分類列表頁面
     */
    @GetMapping
    public String list(@RequestParam(defaultValue = "0") int page,
                       @RequestParam(defaultValue = "20") int size,
                       Model model) {
        Page<Category> categories = categoryService.findAll(
                PageRequest.of(page, size, Sort.by("sortOrder").ascending()));
        model.addAttribute("categories", categories);
        model.addAttribute("topLevelCategories", categoryService.findTopLevel());
        return "products/categories/list";
    }

    /**
     * 新增分類表單
     */
    @GetMapping("/new")
    public String createForm(Model model) {
        model.addAttribute("category", new Category());
        model.addAttribute("parentCategories", categoryService.findTopLevel());
        model.addAttribute("isNew", true);
        return "products/categories/form";
    }

    /**
     * 編輯分類表單
     */
    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        return categoryService.findById(id)
                .map(category -> {
                    model.addAttribute("category", category);
                    model.addAttribute("parentCategories", categoryService.findTopLevel());
                    model.addAttribute("isNew", false);
                    return "products/categories/form";
                })
                .orElseGet(() -> {
                    redirectAttributes.addFlashAttribute("error", "找不到該分類");
                    return "redirect:/categories";
                });
    }

    /**
     * 儲存分類
     */
    @PostMapping("/save")
    public String save(@Valid @ModelAttribute Category category,
                       BindingResult result,
                       @RequestParam(required = false) Long parentId,
                       Model model,
                       RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            model.addAttribute("parentCategories", categoryService.findTopLevel());
            model.addAttribute("isNew", category.getId() == null);
            return "products/categories/form";
        }

        // 檢查代碼是否重複
        if (category.getId() == null && categoryService.existsByCode(category.getCode())) {
            result.rejectValue("code", "duplicate", "分類代碼已存在");
            model.addAttribute("parentCategories", categoryService.findTopLevel());
            model.addAttribute("isNew", true);
            return "products/categories/form";
        }

        // 設定父分類
        if (parentId != null) {
            categoryService.findById(parentId).ifPresent(category::setParent);
        } else {
            category.setParent(null);
        }

        categoryService.save(category);
        redirectAttributes.addFlashAttribute("success",
                category.getId() == null ? "分類新增成功" : "分類更新成功");
        return "redirect:/categories";
    }

    /**
     * 刪除分類
     */
    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            categoryService.delete(id);
            redirectAttributes.addFlashAttribute("success", "分類刪除成功");
        } catch (Exception e) {
            log.error("刪除分類失敗: {}", e.getMessage());
            redirectAttributes.addFlashAttribute("error", "刪除失敗，該分類可能有關聯資料");
        }
        return "redirect:/categories";
    }
}
