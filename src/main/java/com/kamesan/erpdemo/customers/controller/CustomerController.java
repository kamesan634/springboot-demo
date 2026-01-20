package com.kamesan.erpdemo.customers.controller;

import com.kamesan.erpdemo.customers.dto.CustomerListDTO;
import com.kamesan.erpdemo.customers.entity.Customer;
import com.kamesan.erpdemo.customers.service.CustomerLevelService;
import com.kamesan.erpdemo.customers.service.CustomerService;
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
 * 客戶控制器
 *
 * @author Kamesan
 * @version 1.0.0
 */
@Slf4j
@Controller
@RequestMapping("/customers")
@RequiredArgsConstructor
public class CustomerController {

    private final CustomerService customerService;
    private final CustomerLevelService customerLevelService;

    /**
     * 客戶列表頁面
     *
     * <p>使用 DTO 投影查詢，避免 LazyInitializationException</p>
     */
    @GetMapping
    public String list(@RequestParam(defaultValue = "0") int page,
                       @RequestParam(defaultValue = "20") int size,
                       @RequestParam(required = false) String keyword,
                       Model model) {
        Page<CustomerListDTO> customers;
        if (keyword != null && !keyword.isBlank()) {
            customers = customerService.searchForList(keyword.trim(),
                    PageRequest.of(page, size, Sort.by("createdAt").descending()));
            model.addAttribute("keyword", keyword);
        } else {
            customers = customerService.findAllForList(
                    PageRequest.of(page, size, Sort.by("createdAt").descending()));
        }
        model.addAttribute("customers", customers);
        return "customers/list";
    }

    /**
     * 新增客戶表單
     */
    @GetMapping("/new")
    public String createForm(Model model) {
        model.addAttribute("customer", new Customer());
        model.addAttribute("levels", customerLevelService.findAllOrderByThreshold());
        model.addAttribute("genders", Customer.Gender.values());
        model.addAttribute("isNew", true);
        return "customers/form";
    }

    /**
     * 編輯客戶表單
     */
    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        return customerService.findById(id)
                .map(customer -> {
                    model.addAttribute("customer", customer);
                    model.addAttribute("levels", customerLevelService.findAllOrderByThreshold());
                    model.addAttribute("genders", Customer.Gender.values());
                    model.addAttribute("isNew", false);
                    return "customers/form";
                })
                .orElseGet(() -> {
                    redirectAttributes.addFlashAttribute("error", "找不到該客戶");
                    return "redirect:/customers";
                });
    }

    /**
     * 儲存客戶
     */
    @PostMapping("/save")
    public String save(@Valid @ModelAttribute Customer customer,
                       BindingResult result,
                       @RequestParam(required = false) Long levelId,
                       Model model,
                       RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            model.addAttribute("levels", customerLevelService.findAllOrderByThreshold());
            model.addAttribute("genders", Customer.Gender.values());
            model.addAttribute("isNew", customer.getId() == null);
            return "customers/form";
        }

        // 檢查會員編號是否重複
        if (customer.getId() == null && customerService.existsByMemberNo(customer.getMemberNo())) {
            result.rejectValue("memberNo", "duplicate", "會員編號已存在");
            model.addAttribute("levels", customerLevelService.findAllOrderByThreshold());
            model.addAttribute("genders", Customer.Gender.values());
            model.addAttribute("isNew", true);
            return "customers/form";
        }

        // 設定會員等級
        if (levelId != null) {
            customerLevelService.findById(levelId).ifPresent(customer::setLevel);
        }

        customerService.save(customer);
        redirectAttributes.addFlashAttribute("success",
                customer.getId() == null ? "客戶新增成功" : "客戶更新成功");
        return "redirect:/customers";
    }

    /**
     * 刪除客戶
     */
    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            customerService.delete(id);
            redirectAttributes.addFlashAttribute("success", "客戶刪除成功");
        } catch (Exception e) {
            log.error("刪除客戶失敗: {}", e.getMessage());
            redirectAttributes.addFlashAttribute("error", "刪除失敗，該客戶可能有關聯訂單");
        }
        return "redirect:/customers";
    }
}
