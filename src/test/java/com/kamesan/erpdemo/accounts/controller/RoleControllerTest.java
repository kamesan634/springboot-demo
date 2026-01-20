package com.kamesan.erpdemo.accounts.controller;

import com.kamesan.erpdemo.accounts.entity.Role;
import com.kamesan.erpdemo.accounts.service.RoleService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Arrays;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * 角色控制器測試
 *
 * @author Kamesan
 * @version 1.0.0
 */
@WebMvcTest(RoleController.class)
@DisplayName("RoleController 測試")
class RoleControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private RoleService roleService;

    private Role testRole;

    @BeforeEach
    void setUp() {
        testRole = Role.builder()
                .code("ADMIN")
                .name("系統管理員")
                .description("最高權限")
                .build();
        ReflectionTestUtils.setField(testRole, "id", 1L);
    }

    @Test
    @WithMockUser
    @DisplayName("GET /roles - 角色列表頁面")
    void list_shouldReturnListPage() throws Exception {
        when(roleService.findAll(any(Pageable.class)))
                .thenReturn(new PageImpl<>(Arrays.asList(testRole)));

        mockMvc.perform(get("/roles"))
                .andExpect(status().isOk())
                .andExpect(view().name("accounts/roles/list"))
                .andExpect(model().attributeExists("roles"));
    }

    @Test
    @WithMockUser
    @DisplayName("GET /roles/new - 新增角色表單")
    void createForm_shouldReturnForm() throws Exception {
        mockMvc.perform(get("/roles/new"))
                .andExpect(status().isOk())
                .andExpect(view().name("accounts/roles/form"))
                .andExpect(model().attributeExists("role"))
                .andExpect(model().attribute("isNew", true));
    }

    @Test
    @WithMockUser
    @DisplayName("GET /roles/{id}/edit - 編輯角色表單")
    void editForm_whenExists_shouldReturnForm() throws Exception {
        when(roleService.findById(1L)).thenReturn(Optional.of(testRole));

        mockMvc.perform(get("/roles/1/edit"))
                .andExpect(status().isOk())
                .andExpect(view().name("accounts/roles/form"))
                .andExpect(model().attributeExists("role"))
                .andExpect(model().attribute("isNew", false));
    }

    @Test
    @WithMockUser
    @DisplayName("GET /roles/{id}/edit - 角色不存在時重導向")
    void editForm_whenNotExists_shouldRedirect() throws Exception {
        when(roleService.findById(99L)).thenReturn(Optional.empty());

        mockMvc.perform(get("/roles/99/edit"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/roles"));
    }

    @Test
    @WithMockUser
    @DisplayName("POST /roles/save - 儲存角色")
    void save_shouldRedirect() throws Exception {
        when(roleService.existsByCode(anyString())).thenReturn(false);
        when(roleService.save(any(Role.class))).thenReturn(testRole);

        mockMvc.perform(post("/roles/save")
                        .with(csrf())
                        .param("code", "MANAGER")
                        .param("name", "管理員"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/roles"));

        verify(roleService).save(any(Role.class));
    }

    @Test
    @WithMockUser
    @DisplayName("POST /roles/{id}/delete - 刪除角色")
    void delete_shouldRedirect() throws Exception {
        doNothing().when(roleService).delete(1L);

        mockMvc.perform(post("/roles/1/delete").with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/roles"));

        verify(roleService).delete(1L);
    }
}
