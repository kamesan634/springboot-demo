package com.kamesan.erpdemo.accounts.service;

import com.kamesan.erpdemo.accounts.entity.User;
import com.kamesan.erpdemo.accounts.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;

/**
 * 使用者詳細資訊服務實作
 *
 * <p>實作 Spring Security 的 UserDetailsService 介面，用於載入使用者認證資訊</p>
 *
 * @author Kamesan
 * @version 1.0.0
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class UserDetailsServiceImpl implements UserDetailsService {

    private final UserRepository userRepository;

    /**
     * 根據帳號載入使用者資訊
     *
     * @param username 帳號
     * @return 使用者詳細資訊
     * @throws UsernameNotFoundException 當找不到使用者時拋出
     */
    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        log.debug("載入使用者資訊: {}", username);

        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> {
                    log.warn("找不到使用者: {}", username);
                    return new UsernameNotFoundException("找不到使用者: " + username);
                });

        // 檢查帳號狀態
        if (!user.getIsActive()) {
            log.warn("使用者已停用: {}", username);
            throw new UsernameNotFoundException("帳號已停用");
        }

        if (user.isAccountLocked()) {
            log.warn("使用者已鎖定: {}", username);
            throw new UsernameNotFoundException("帳號已鎖定，請稍後再試");
        }

        // 建立權限列表
        List<SimpleGrantedAuthority> authorities = Collections.singletonList(
                new SimpleGrantedAuthority("ROLE_" + user.getRole().getCode())
        );

        log.debug("使用者 {} 登入成功，角色: {}", username, user.getRole().getCode());

        return new org.springframework.security.core.userdetails.User(
                user.getUsername(),
                user.getPassword(),
                user.getIsActive(),
                true, // accountNonExpired
                true, // credentialsNonExpired
                !user.isAccountLocked(), // accountNonLocked
                authorities
        );
    }
}
