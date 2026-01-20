package com.kamesan.erpdemo.accounts.controller;

import com.kamesan.erpdemo.accounts.entity.User;
import com.kamesan.erpdemo.accounts.service.RoleService;
import com.kamesan.erpdemo.accounts.service.StoreService;
import com.kamesan.erpdemo.accounts.service.UserService;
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
 * 使用者控制器
 *
 * @author Kamesan
 * @version 1.0.0
 */
@Slf4j
@Controller
@RequestMapping("/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;
    private final RoleService roleService;
    private final StoreService storeService;

    /**
     * 使用者列表頁面
     */
    @GetMapping
    public String list(@RequestParam(defaultValue = "0") int page,
                       @RequestParam(defaultValue = "20") int size,
                       @RequestParam(required = false) String keyword,
                       Model model) {
        Page<User> users;
        if (keyword != null && !keyword.isBlank()) {
            users = userService.search(keyword.trim(),
                    PageRequest.of(page, size, Sort.by("createdAt").descending()));
            model.addAttribute("keyword", keyword);
        } else {
            users = userService.findAll(
                    PageRequest.of(page, size, Sort.by("createdAt").descending()));
        }
        model.addAttribute("users", users);
        return "accounts/users/list";
    }

    /**
     * 新增使用者表單
     */
    @GetMapping("/new")
    public String createForm(Model model) {
        model.addAttribute("user", new User());
        model.addAttribute("roles", roleService.findAll());
        model.addAttribute("stores", storeService.findAllActive());
        model.addAttribute("isNew", true);
        return "accounts/users/form";
    }

    /**
     * 編輯使用者表單
     */
    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        return userService.findById(id)
                .map(user -> {
                    model.addAttribute("user", user);
                    model.addAttribute("roles", roleService.findAll());
                    model.addAttribute("stores", storeService.findAllActive());
                    model.addAttribute("isNew", false);
                    return "accounts/users/form";
                })
                .orElseGet(() -> {
                    redirectAttributes.addFlashAttribute("error", "找不到該使用者");
                    return "redirect:/users";
                });
    }

    /**
     * 儲存使用者
     */
    @PostMapping("/save")
    public String save(@Valid @ModelAttribute User user,
                       BindingResult result,
                       @RequestParam(required = false) Long roleId,
                       @RequestParam(required = false) Long storeId,
                       @RequestParam(required = false) String newPassword,
                       Model model,
                       RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            model.addAttribute("roles", roleService.findAll());
            model.addAttribute("stores", storeService.findAllActive());
            model.addAttribute("isNew", user.getId() == null);
            return "accounts/users/form";
        }

        // 檢查使用者名稱是否重複
        if (user.getId() == null && userService.existsByUsername(user.getUsername())) {
            result.rejectValue("username", "duplicate", "使用者名稱已存在");
            model.addAttribute("roles", roleService.findAll());
            model.addAttribute("stores", storeService.findAllActive());
            model.addAttribute("isNew", true);
            return "accounts/users/form";
        }

        // 設定角色
        if (roleId != null) {
            roleService.findById(roleId).ifPresent(user::setRole);
        }

        // 設定門市
        if (storeId != null) {
            storeService.findById(storeId).ifPresent(user::setStore);
        }

        // 新增使用者需要密碼
        if (user.getId() == null) {
            if (newPassword == null || newPassword.isBlank()) {
                result.rejectValue("password", "required", "請輸入密碼");
                model.addAttribute("roles", roleService.findAll());
                model.addAttribute("stores", storeService.findAllActive());
                model.addAttribute("isNew", true);
                return "accounts/users/form";
            }
            userService.create(user, newPassword);
        } else {
            // 更新時如果有填密碼則更新密碼
            if (newPassword != null && !newPassword.isBlank()) {
                userService.updatePassword(user.getId(), newPassword);
            }
            userService.save(user);
        }

        redirectAttributes.addFlashAttribute("success",
                user.getId() == null ? "使用者新增成功" : "使用者更新成功");
        return "redirect:/users";
    }

    /**
     * 刪除使用者
     */
    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            userService.delete(id);
            redirectAttributes.addFlashAttribute("success", "使用者刪除成功");
        } catch (Exception e) {
            log.error("刪除使用者失敗: {}", e.getMessage());
            redirectAttributes.addFlashAttribute("error", "刪除失敗: " + e.getMessage());
        }
        return "redirect:/users";
    }
}
