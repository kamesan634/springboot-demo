package com.kamesan.erpdemo;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * ERP Demo 應用程式主入口
 *
 * <p>零售業簡易ERP系統 - Spring Boot 全端專案</p>
 * <p>使用 Thymeleaf 作為模板引擎，提供完整的 CRUD 頁面</p>
 *
 * @author Kamesan
 * @version 1.0.0
 */
@SpringBootApplication
public class ErpDemoApplication {

    /**
     * 應用程式主方法
     *
     * @param args 命令列參數
     */
    public static void main(String[] args) {
        SpringApplication.run(ErpDemoApplication.class, args);
    }
}
