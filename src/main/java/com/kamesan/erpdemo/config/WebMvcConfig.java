package com.kamesan.erpdemo.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.ViewControllerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Web MVC 配置
 *
 * <p>配置靜態資源處理和視圖控制器</p>
 *
 * @author Kamesan
 * @version 1.0.0
 */
@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    /**
     * 配置靜態資源處理
     *
     * @param registry 資源處理器註冊表
     */
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // 靜態資源映射
        registry.addResourceHandler("/static/**")
                .addResourceLocations("classpath:/static/");

        // WebJars 資源映射
        registry.addResourceHandler("/webjars/**")
                .addResourceLocations("classpath:/META-INF/resources/webjars/");
    }

    /**
     * 配置簡單的視圖控制器
     *
     * @param registry 視圖控制器註冊表
     */
    @Override
    public void addViewControllers(ViewControllerRegistry registry) {
        // 根路徑重導向到 Dashboard
        registry.addRedirectViewController("/", "/dashboard");
    }
}
