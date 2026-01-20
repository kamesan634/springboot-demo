package com.kamesan.erpdemo.accounts.service;

import com.kamesan.erpdemo.accounts.entity.User;
import com.kamesan.erpdemo.accounts.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

/**
 * 使用者服務層
 *
 * @author Kamesan
 * @version 1.0.0
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    /**
     * 分頁查詢所有使用者
     */
    @Transactional(readOnly = true)
    public Page<User> findAll(Pageable pageable) {
        return userRepository.findAll(pageable);
    }

    /**
     * 搜尋使用者
     */
    @Transactional(readOnly = true)
    public Page<User> search(String keyword, Pageable pageable) {
        return userRepository.searchByKeyword(keyword, pageable);
    }

    /**
     * 根據 ID 查詢
     */
    @Transactional(readOnly = true)
    public Optional<User> findById(Long id) {
        return userRepository.findById(id);
    }

    /**
     * 根據使用者名稱查詢
     */
    @Transactional(readOnly = true)
    public Optional<User> findByUsername(String username) {
        return userRepository.findByUsername(username);
    }

    /**
     * 儲存使用者
     */
    @Transactional
    public User save(User user) {
        log.info("儲存使用者: {}", user.getUsername());
        return userRepository.save(user);
    }

    /**
     * 建立使用者（含密碼加密）
     */
    @Transactional
    public User create(User user, String rawPassword) {
        user.setPassword(passwordEncoder.encode(rawPassword));
        log.info("建立使用者: {}", user.getUsername());
        return userRepository.save(user);
    }

    /**
     * 更新密碼
     */
    @Transactional
    public void updatePassword(Long id, String newPassword) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("找不到該使用者"));
        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);
        log.info("使用者密碼已更新: {}", user.getUsername());
    }

    /**
     * 刪除使用者
     */
    @Transactional
    public void delete(Long id) {
        log.info("刪除使用者: {}", id);
        userRepository.deleteById(id);
    }

    /**
     * 檢查使用者名稱是否存在
     */
    public boolean existsByUsername(String username) {
        return userRepository.existsByUsername(username);
    }

    /**
     * 統計使用者總數
     */
    @Transactional(readOnly = true)
    public long count() {
        return userRepository.count();
    }
}
