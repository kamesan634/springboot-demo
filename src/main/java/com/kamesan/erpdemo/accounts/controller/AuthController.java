package com.kamesan.erpdemo.accounts.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * 認證控制器
 *
 * <p>處理登入、登出等認證相關頁面</p>
 *
 * @author Kamesan
 * @version 1.0.0
 */
@Controller
public class AuthController {

    /**
     * 顯示登入頁面
     *
     * @return 登入頁面視圖名稱
     */
    @GetMapping("/login")
    public String login() {
        return "auth/login";
    }
}
