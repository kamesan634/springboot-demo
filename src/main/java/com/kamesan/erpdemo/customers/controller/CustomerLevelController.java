package com.kamesan.erpdemo.customers.controller;

import com.kamesan.erpdemo.customers.entity.CustomerLevel;
import com.kamesan.erpdemo.customers.service.CustomerLevelService;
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
 * 會員等級控制器
 *
 * @author Kamesan
 * @version 1.0.0
 */
@Slf4j
@Controller
@RequestMapping("/customer-levels")
@RequiredArgsConstructor
public class CustomerLevelController {

    private final CustomerLevelService customerLevelService;

    /**
     * 會員等級列表頁面
     */
    @GetMapping
    public String list(@RequestParam(defaultValue = "0") int page,
                       @RequestParam(defaultValue = "20") int size,
                       Model model) {
        Page<CustomerLevel> levels = customerLevelService.findAll(
                PageRequest.of(page, size, Sort.by("minPoints").ascending()));
        model.addAttribute("levels", levels);
        return "customers/levels/list";
    }

    /**
     * 新增會員等級表單
     */
    @GetMapping("/new")
    public String createForm(Model model) {
        model.addAttribute("level", new CustomerLevel());
        model.addAttribute("isNew", true);
        return "customers/levels/form";
    }

    /**
     * 編輯會員等級表單
     */
    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        return customerLevelService.findById(id)
                .map(level -> {
                    model.addAttribute("level", level);
                    model.addAttribute("isNew", false);
                    return "customers/levels/form";
                })
                .orElseGet(() -> {
                    redirectAttributes.addFlashAttribute("error", "找不到該會員等級");
                    return "redirect:/customer-levels";
                });
    }

    /**
     * 儲存會員等級
     */
    @PostMapping("/save")
    public String save(@Valid @ModelAttribute("level") CustomerLevel level,
                       BindingResult result,
                       Model model,
                       RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            model.addAttribute("isNew", level.getId() == null);
            return "customers/levels/form";
        }

        // 檢查代碼是否重複
        if (level.getId() == null && customerLevelService.existsByCode(level.getCode())) {
            result.rejectValue("code", "duplicate", "等級代碼已存在");
            model.addAttribute("isNew", true);
            return "customers/levels/form";
        }

        customerLevelService.save(level);
        redirectAttributes.addFlashAttribute("success",
                level.getId() == null ? "會員等級新增成功" : "會員等級更新成功");
        return "redirect:/customer-levels";
    }

    /**
     * 刪除會員等級
     */
    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            customerLevelService.delete(id);
            redirectAttributes.addFlashAttribute("success", "會員等級刪除成功");
        } catch (Exception e) {
            log.error("刪除會員等級失敗: {}", e.getMessage());
            redirectAttributes.addFlashAttribute("error", "刪除失敗，該等級可能有關聯會員");
        }
        return "redirect:/customer-levels";
    }
}
