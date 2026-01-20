package com.kamesan.erpdemo.accounts.repository;

import com.kamesan.erpdemo.accounts.entity.Role;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.test.context.ActiveProfiles;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * 角色資料存取層測試
 *
 * @author Kamesan
 * @version 1.0.0
 */
@DataJpaTest
@ActiveProfiles("test")
@DisplayName("RoleRepository 整合測試")
class RoleRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private RoleRepository roleRepository;

    private Role testRole;

    @BeforeEach
    void setUp() {
        testRole = Role.builder()
                .code("ADMIN")
                .name("管理員")
                .description("系統管理員")
                .build();
        entityManager.persist(testRole);
        entityManager.flush();
    }

    @Test
    @DisplayName("根據代碼查詢 - 存在時返回角色")
    void findByCode_whenExists_shouldReturnRole() {
        // When
        Optional<Role> result = roleRepository.findByCode("ADMIN");

        // Then
        assertThat(result).isPresent();
        assertThat(result.get().getName()).isEqualTo("管理員");
    }

    @Test
    @DisplayName("根據代碼查詢 - 不存在時返回空")
    void findByCode_whenNotExists_shouldReturnEmpty() {
        // When
        Optional<Role> result = roleRepository.findByCode("NONEXIST");

        // Then
        assertThat(result).isEmpty();
    }

    @Test
    @DisplayName("檢查代碼是否存在 - 存在時返回 true")
    void existsByCode_whenExists_shouldReturnTrue() {
        // When
        boolean result = roleRepository.existsByCode("ADMIN");

        // Then
        assertThat(result).isTrue();
    }

    @Test
    @DisplayName("檢查代碼是否存在 - 不存在時返回 false")
    void existsByCode_whenNotExists_shouldReturnFalse() {
        // When
        boolean result = roleRepository.existsByCode("NONEXIST");

        // Then
        assertThat(result).isFalse();
    }
}
