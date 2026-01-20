package com.kamesan.erpdemo.common.controller;

import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;

/**
 * 全域例外處理器
 *
 * <p>捕捉所有未處理的例外，返回使用正常佈局的錯誤頁面，
 * 讓使用者在發生錯誤時仍可使用側邊欄導航。</p>
 *
 * @author Kamesan
 * @version 1.0.0
 */
@Slf4j
@ControllerAdvice
public class GlobalExceptionHandler {

    /**
     * 處理所有未捕捉的例外
     *
     * @param ex      例外物件
     * @param request HTTP 請求
     * @param model   模型
     * @return 錯誤頁面視圖名稱
     */
    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public String handleException(Exception ex, HttpServletRequest request, Model model) {
        log.error("未處理的例外發生於 {}: {}", request.getRequestURI(), ex.getMessage(), ex);

        model.addAttribute("errorTitle", "系統錯誤");
        model.addAttribute("errorMessage", "很抱歉，系統發生了一些問題。");
        model.addAttribute("errorDetail", ex.getMessage());
        model.addAttribute("requestUri", request.getRequestURI());
        model.addAttribute("activeMenu", "");

        return "error/general";
    }

    /**
     * 處理資源未找到的例外
     *
     * @param ex      例外物件
     * @param request HTTP 請求
     * @param model   模型
     * @return 錯誤頁面視圖名稱
     */
    @ExceptionHandler(org.springframework.web.servlet.resource.NoResourceFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public String handleNotFound(Exception ex, HttpServletRequest request, Model model) {
        log.warn("資源未找到: {}", request.getRequestURI());

        model.addAttribute("errorTitle", "頁面不存在");
        model.addAttribute("errorMessage", "您要找的頁面不存在或已被移除。");
        model.addAttribute("errorDetail", null);
        model.addAttribute("requestUri", request.getRequestURI());
        model.addAttribute("activeMenu", "");

        return "error/general";
    }
}
