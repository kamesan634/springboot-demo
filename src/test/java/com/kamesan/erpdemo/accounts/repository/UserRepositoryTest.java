package com.kamesan.erpdemo.accounts.repository;

import com.kamesan.erpdemo.accounts.entity.Role;
import com.kamesan.erpdemo.accounts.entity.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.context.ActiveProfiles;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * 使用者資料存取層測試
 *
 * @author Kamesan
 * @version 1.0.0
 */
@DataJpaTest
@ActiveProfiles("test")
@DisplayName("UserRepository 整合測試")
class UserRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private UserRepository userRepository;

    private Role testRole;
    private User testUser;

    @BeforeEach
    void setUp() {
        // 建立測試角色
        testRole = Role.builder()
                .code("ADMIN")
                .name("管理員")
                .description("系統管理員")
                .build();
        entityManager.persist(testRole);

        // 建立測試使用者
        testUser = User.builder()
                .username("testuser")
                .password("encodedPassword")
                .name("測試使用者")
                .email("test@example.com")
                .role(testRole)
                .isActive(true)
                .isLocked(false)
                .failedAttempts(0)
                .build();
        entityManager.persist(testUser);
        entityManager.flush();
    }

    @Test
    @DisplayName("根據帳號查詢 - 存在時返回使用者")
    void findByUsername_whenExists_shouldReturnUser() {
        // When
        Optional<User> result = userRepository.findByUsername("testuser");

        // Then
        assertThat(result).isPresent();
        assertThat(result.get().getName()).isEqualTo("測試使用者");
    }

    @Test
    @DisplayName("根據帳號查詢 - 不存在時返回空")
    void findByUsername_whenNotExists_shouldReturnEmpty() {
        // When
        Optional<User> result = userRepository.findByUsername("nonexistent");

        // Then
        assertThat(result).isEmpty();
    }

    @Test
    @DisplayName("檢查帳號是否存在 - 存在時返回 true")
    void existsByUsername_whenExists_shouldReturnTrue() {
        // When
        boolean result = userRepository.existsByUsername("testuser");

        // Then
        assertThat(result).isTrue();
    }

    @Test
    @DisplayName("關鍵字搜尋 - 返回匹配的使用者")
    void searchByKeyword_shouldReturnMatchingUsers() {
        // When
        Page<User> result = userRepository.searchByKeyword("測試", PageRequest.of(0, 10));

        // Then
        assertThat(result.getContent()).hasSize(1);
    }
}
