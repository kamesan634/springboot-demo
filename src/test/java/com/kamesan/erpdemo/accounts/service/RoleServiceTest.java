package com.kamesan.erpdemo.accounts.service;

import com.kamesan.erpdemo.accounts.entity.Role;
import com.kamesan.erpdemo.accounts.repository.RoleRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * 角色服務層測試
 *
 * @author Kamesan
 * @version 1.0.0
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("RoleService 單元測試")
class RoleServiceTest {

    @Mock
    private RoleRepository roleRepository;

    @InjectMocks
    private RoleService roleService;

    private Role testRole;
    private Pageable pageable;

    @BeforeEach
    void setUp() {
        testRole = Role.builder()
                .code("ADMIN")
                .name("管理員")
                .description("系統管理員")
                .build();
        ReflectionTestUtils.setField(testRole, "id", 1L);
        pageable = PageRequest.of(0, 10);
    }

    @Test
    @DisplayName("查詢所有角色 - 成功返回分頁結果")
    void findAll_shouldReturnPageOfRoles() {
        // Given
        Page<Role> expectedPage = new PageImpl<>(Arrays.asList(testRole), pageable, 1);
        when(roleRepository.findAll(pageable)).thenReturn(expectedPage);

        // When
        Page<Role> result = roleService.findAll(pageable);

        // Then
        assertThat(result.getContent()).hasSize(1);
    }

    @Test
    @DisplayName("查詢所有角色列表 - 返回所有角色")
    void findAll_shouldReturnAllRoles() {
        // Given
        when(roleRepository.findAll()).thenReturn(Arrays.asList(testRole));

        // When
        List<Role> result = roleService.findAll();

        // Then
        assertThat(result).hasSize(1);
    }

    @Test
    @DisplayName("根據 ID 查詢 - 存在時返回角色")
    void findById_whenExists_shouldReturnRole() {
        // Given
        when(roleRepository.findById(1L)).thenReturn(Optional.of(testRole));

        // When
        Optional<Role> result = roleService.findById(1L);

        // Then
        assertThat(result).isPresent();
        assertThat(result.get().getName()).isEqualTo("管理員");
    }

    @Test
    @DisplayName("根據代碼查詢 - 存在時返回角色")
    void findByCode_whenExists_shouldReturnRole() {
        // Given
        when(roleRepository.findByCode("ADMIN")).thenReturn(Optional.of(testRole));

        // When
        Optional<Role> result = roleService.findByCode("ADMIN");

        // Then
        assertThat(result).isPresent();
    }

    @Test
    @DisplayName("儲存角色 - 成功儲存並返回")
    void save_shouldSaveAndReturnRole() {
        // Given
        when(roleRepository.save(any(Role.class))).thenReturn(testRole);

        // When
        Role result = roleService.save(testRole);

        // Then
        assertThat(result.getCode()).isEqualTo("ADMIN");
    }

    @Test
    @DisplayName("刪除角色 - 成功刪除")
    void delete_shouldDeleteRole() {
        // Given
        doNothing().when(roleRepository).deleteById(1L);

        // When
        roleService.delete(1L);

        // Then
        verify(roleRepository, times(1)).deleteById(1L);
    }
}
