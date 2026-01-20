package com.kamesan.erpdemo.config;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.csrf.CookieCsrfTokenRepository;
import org.springframework.security.web.csrf.CsrfTokenRequestAttributeHandler;
import org.springframework.security.web.util.matcher.AntPathRequestMatcher;

/**
 * Spring Security 安全配置
 *
 * <p>配置 Session 認證、登入登出處理、權限控制等</p>
 *
 * @author Kamesan
 * @version 1.0.0
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity(prePostEnabled = true)
@RequiredArgsConstructor
public class SecurityConfig {

    /**
     * 密碼編碼器
     *
     * @return BCrypt 密碼編碼器
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /**
     * 認證管理器
     *
     * @param authConfig 認證配置
     * @return 認證管理器
     * @throws Exception 配置異常
     */
    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration authConfig) throws Exception {
        return authConfig.getAuthenticationManager();
    }

    /**
     * 安全過濾鏈配置
     *
     * @param http HTTP 安全配置
     * @return 安全過濾鏈
     * @throws Exception 配置異常
     */
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        // 使用非延遲的 CSRF token handler（Spring Security 6.x 相容性修復）
        CsrfTokenRequestAttributeHandler requestHandler = new CsrfTokenRequestAttributeHandler();
        // 設為 null 會使用預設的 attribute name，不進行 XOR 處理
        requestHandler.setCsrfRequestAttributeName(null);

        http
            // CSRF 配置 - 使用 Session 存儲 token
            .csrf(csrf -> csrf
                .csrfTokenRequestHandler(requestHandler)
            )
            // 授權配置
            .authorizeHttpRequests(authorize -> authorize
                // 靜態資源允許匿名訪問
                .requestMatchers(
                    "/css/**",
                    "/js/**",
                    "/images/**",
                    "/webjars/**",
                    "/favicon.ico"
                ).permitAll()
                // 登入頁面允許匿名訪問
                .requestMatchers("/login", "/error").permitAll()
                // Actuator 健康檢查
                .requestMatchers("/actuator/health", "/actuator/info").permitAll()
                // 其他請求需要認證
                .anyRequest().authenticated()
            )
            // 表單登入配置
            .formLogin(form -> form
                .loginPage("/login")
                .loginProcessingUrl("/login")
                .defaultSuccessUrl("/dashboard", true)
                .failureUrl("/login?error=true")
                .usernameParameter("username")
                .passwordParameter("password")
                .permitAll()
            )
            // 登出配置
            .logout(logout -> logout
                .logoutRequestMatcher(new AntPathRequestMatcher("/logout"))
                .logoutSuccessUrl("/login?logout=true")
                .invalidateHttpSession(true)
                .deleteCookies("SESSION")
                .permitAll()
            )
            // Session 管理
            .sessionManagement(session -> session
                .maximumSessions(1)
                .expiredUrl("/login?expired=true")
            )
            // 記住我功能
            .rememberMe(remember -> remember
                .key("erp-demo-remember-me-key")
                .tokenValiditySeconds(86400) // 1 天
                .rememberMeParameter("remember-me")
            );

        return http.build();
    }
}
