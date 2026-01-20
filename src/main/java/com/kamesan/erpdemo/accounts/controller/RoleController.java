package com.kamesan.erpdemo.accounts.controller;

import com.kamesan.erpdemo.accounts.entity.Role;
import com.kamesan.erpdemo.accounts.service.RoleService;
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
 * 角色控制器
 *
 * @author Kamesan
 * @version 1.0.0
 */
@Slf4j
@Controller
@RequestMapping("/roles")
@RequiredArgsConstructor
public class RoleController {

    private final RoleService roleService;

    /**
     * 角色列表頁面
     */
    @GetMapping
    public String list(@RequestParam(defaultValue = "0") int page,
                       @RequestParam(defaultValue = "20") int size,
                       Model model) {
        Page<Role> roles = roleService.findAll(
                PageRequest.of(page, size, Sort.by("code").ascending()));
        model.addAttribute("roles", roles);
        return "accounts/roles/list";
    }

    /**
     * 新增角色表單
     */
    @GetMapping("/new")
    public String createForm(Model model) {
        model.addAttribute("role", new Role());
        model.addAttribute("isNew", true);
        return "accounts/roles/form";
    }

    /**
     * 編輯角色表單
     */
    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        return roleService.findById(id)
                .map(role -> {
                    model.addAttribute("role", role);
                    model.addAttribute("isNew", false);
                    return "accounts/roles/form";
                })
                .orElseGet(() -> {
                    redirectAttributes.addFlashAttribute("error", "找不到該角色");
                    return "redirect:/roles";
                });
    }

    /**
     * 儲存角色
     */
    @PostMapping("/save")
    public String save(@Valid @ModelAttribute Role role,
                       BindingResult result,
                       Model model,
                       RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            model.addAttribute("isNew", role.getId() == null);
            return "accounts/roles/form";
        }

        // 檢查代碼是否重複
        if (role.getId() == null && roleService.existsByCode(role.getCode())) {
            result.rejectValue("code", "duplicate", "角色代碼已存在");
            model.addAttribute("isNew", true);
            return "accounts/roles/form";
        }

        roleService.save(role);
        redirectAttributes.addFlashAttribute("success",
                role.getId() == null ? "角色新增成功" : "角色更新成功");
        return "redirect:/roles";
    }

    /**
     * 刪除角色
     */
    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            roleService.delete(id);
            redirectAttributes.addFlashAttribute("success", "角色刪除成功");
        } catch (Exception e) {
            log.error("刪除角色失敗: {}", e.getMessage());
            redirectAttributes.addFlashAttribute("error", "刪除失敗，該角色可能有關聯使用者");
        }
        return "redirect:/roles";
    }
}
