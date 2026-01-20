package com.kamesan.erpdemo;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

/**
 * 應用程式基礎測試
 *
 * @author Kamesan
 * @version 1.0.0
 */
@SpringBootTest
@ActiveProfiles("test")
class ErpDemoApplicationTests {

    /**
     * 測試應用程式上下文是否能正常載入
     */
    @Test
    void contextLoads() {
        // 驗證 Spring 應用程式上下文能夠正常啟動
    }
}
