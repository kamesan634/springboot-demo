package com.kamesan.erpdemo.accounts.controller;

import com.kamesan.erpdemo.accounts.entity.Store;
import com.kamesan.erpdemo.accounts.service.StoreService;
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
 * 門市控制器
 *
 * @author Kamesan
 * @version 1.0.0
 */
@Slf4j
@Controller
@RequestMapping("/stores")
@RequiredArgsConstructor
public class StoreController {

    private final StoreService storeService;

    /**
     * 門市列表頁面
     */
    @GetMapping
    public String list(@RequestParam(defaultValue = "0") int page,
                       @RequestParam(defaultValue = "20") int size,
                       Model model) {
        Page<Store> stores = storeService.findAll(
                PageRequest.of(page, size, Sort.by("code").ascending()));
        model.addAttribute("stores", stores);
        model.addAttribute("storeTypes", Store.StoreType.values());
        return "accounts/stores/list";
    }

    /**
     * 新增門市表單
     */
    @GetMapping("/new")
    public String createForm(Model model) {
        model.addAttribute("store", new Store());
        model.addAttribute("storeTypes", Store.StoreType.values());
        model.addAttribute("isNew", true);
        return "accounts/stores/form";
    }

    /**
     * 編輯門市表單
     */
    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        return storeService.findById(id)
                .map(store -> {
                    model.addAttribute("store", store);
                    model.addAttribute("storeTypes", Store.StoreType.values());
                    model.addAttribute("isNew", false);
                    return "accounts/stores/form";
                })
                .orElseGet(() -> {
                    redirectAttributes.addFlashAttribute("error", "找不到該門市");
                    return "redirect:/stores";
                });
    }

    /**
     * 儲存門市
     */
    @PostMapping("/save")
    public String save(@Valid @ModelAttribute Store store,
                       BindingResult result,
                       Model model,
                       RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            model.addAttribute("storeTypes", Store.StoreType.values());
            model.addAttribute("isNew", store.getId() == null);
            return "accounts/stores/form";
        }

        // 檢查代碼是否重複
        if (store.getId() == null && storeService.existsByCode(store.getCode())) {
            result.rejectValue("code", "duplicate", "門市代碼已存在");
            model.addAttribute("storeTypes", Store.StoreType.values());
            model.addAttribute("isNew", true);
            return "accounts/stores/form";
        }

        storeService.save(store);
        redirectAttributes.addFlashAttribute("success",
                store.getId() == null ? "門市新增成功" : "門市更新成功");
        return "redirect:/stores";
    }

    /**
     * 刪除門市
     */
    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            storeService.delete(id);
            redirectAttributes.addFlashAttribute("success", "門市刪除成功");
        } catch (Exception e) {
            log.error("刪除門市失敗: {}", e.getMessage());
            redirectAttributes.addFlashAttribute("error", "刪除失敗，該門市可能有關聯資料");
        }
        return "redirect:/stores";
    }
}
