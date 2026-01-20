package com.kamesan.erpdemo.products.controller;

import com.kamesan.erpdemo.products.entity.Product;
import com.kamesan.erpdemo.products.repository.CategoryRepository;
import com.kamesan.erpdemo.products.service.ProductService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * 商品控制器
 *
 * <p>處理商品相關的頁面請求</p>
 *
 * @author Kamesan
 * @version 1.0.0
 */
@Slf4j
@Controller
@RequestMapping("/products")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;
    private final CategoryRepository categoryRepository;

    /**
     * 商品列表頁面
     *
     * @param keyword  搜尋關鍵字
     * @param page     頁碼
     * @param size     每頁筆數
     * @param model    模型
     * @return 列表頁面
     */
    @GetMapping
    public String list(
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            Model model) {

        log.debug("查詢商品列表, keyword={}, page={}, size={}", keyword, page, size);

        Pageable pageable = PageRequest.of(page, size, Sort.by("id").descending());
        Page<Product> products;

        if (keyword != null && !keyword.trim().isEmpty()) {
            products = productService.searchByKeyword(keyword.trim(), pageable);
            model.addAttribute("keyword", keyword);
        } else {
            products = productService.findAll(pageable);
        }

        model.addAttribute("products", products);
        model.addAttribute("categories", categoryRepository.findByIsActiveTrueOrderBySortOrder());

        return "products/list";
    }

    /**
     * 新增商品頁面
     *
     * @param model 模型
     * @return 新增頁面
     */
    @GetMapping("/new")
    public String newProduct(Model model) {
        model.addAttribute("product", new Product());
        model.addAttribute("categories", categoryRepository.findByIsActiveTrueOrderBySortOrder());
        return "products/form";
    }

    /**
     * 編輯商品頁面
     *
     * @param id    商品 ID
     * @param model 模型
     * @return 編輯頁面
     */
    @GetMapping("/{id}/edit")
    public String edit(@PathVariable Long id, Model model) {
        return productService.findById(id)
                .map(product -> {
                    model.addAttribute("product", product);
                    model.addAttribute("categories", categoryRepository.findByIsActiveTrueOrderBySortOrder());
                    return "products/form";
                })
                .orElse("redirect:/products");
    }

    /**
     * 儲存商品
     *
     * @param product    商品實體
     * @param result     驗證結果
     * @param redirectAttributes 重導向屬性
     * @return 重導向
     */
    @PostMapping("/save")
    public String save(
            @Valid @ModelAttribute Product product,
            BindingResult result,
            RedirectAttributes redirectAttributes) {

        if (result.hasErrors()) {
            return "products/form";
        }

        // 檢查 SKU 是否重複
        if (product.getId() == null) {
            if (productService.existsBySku(product.getSku())) {
                result.rejectValue("sku", "duplicate", "商品編號已存在");
                return "products/form";
            }
        } else {
            if (productService.existsBySkuAndIdNot(product.getSku(), product.getId())) {
                result.rejectValue("sku", "duplicate", "商品編號已存在");
                return "products/form";
            }
        }

        productService.save(product);
        redirectAttributes.addFlashAttribute("message", "商品儲存成功");
        return "redirect:/products";
    }

    /**
     * 刪除商品
     *
     * @param id 商品 ID
     * @param redirectAttributes 重導向屬性
     * @return 重導向
     */
    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            productService.delete(id);
            redirectAttributes.addFlashAttribute("message", "商品刪除成功");
        } catch (Exception e) {
            log.error("刪除商品失敗: {}", e.getMessage());
            redirectAttributes.addFlashAttribute("error", "刪除失敗，請確認商品無關聯資料");
        }
        return "redirect:/products";
    }
}
