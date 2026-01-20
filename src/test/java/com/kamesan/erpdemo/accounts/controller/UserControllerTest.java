package com.kamesan.erpdemo.accounts.controller;

import com.kamesan.erpdemo.accounts.entity.Role;
import com.kamesan.erpdemo.accounts.entity.User;
import com.kamesan.erpdemo.accounts.service.RoleService;
import com.kamesan.erpdemo.accounts.service.StoreService;
import com.kamesan.erpdemo.accounts.service.UserService;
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
import java.util.Collections;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * 使用者控制器測試
 *
 * @author Kamesan
 * @version 1.0.0
 */
@WebMvcTest(UserController.class)
@DisplayName("UserController 測試")
class UserControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private UserService userService;

    @MockBean
    private RoleService roleService;

    @MockBean
    private StoreService storeService;

    private User testUser;
    private Role testRole;

    @BeforeEach
    void setUp() {
        testRole = Role.builder()
                .code("ADMIN")
                .name("系統管理員")
                .build();
        ReflectionTestUtils.setField(testRole, "id", 1L);

        testUser = User.builder()
                .username("testuser")
                .password("encoded")
                .name("測試使用者")
                .email("test@example.com")
                .role(testRole)
                .isActive(true)
                .build();
        ReflectionTestUtils.setField(testUser, "id", 1L);
    }

    @Test
    @WithMockUser
    @DisplayName("GET /users - 使用者列表頁面")
    void list_shouldReturnListPage() throws Exception {
        when(userService.findAll(any(Pageable.class)))
                .thenReturn(new PageImpl<>(Arrays.asList(testUser)));

        mockMvc.perform(get("/users"))
                .andExpect(status().isOk())
                .andExpect(view().name("accounts/users/list"))
                .andExpect(model().attributeExists("users"));
    }

    @Test
    @WithMockUser
    @DisplayName("GET /users - 搜尋使用者")
    void list_withKeyword_shouldSearch() throws Exception {
        when(userService.search(eq("test"), any(Pageable.class)))
                .thenReturn(new PageImpl<>(Arrays.asList(testUser)));

        mockMvc.perform(get("/users").param("keyword", "test"))
                .andExpect(status().isOk())
                .andExpect(view().name("accounts/users/list"))
                .andExpect(model().attributeExists("users"));

        verify(userService).search(eq("test"), any(Pageable.class));
    }

    @Test
    @WithMockUser
    @DisplayName("GET /users/new - 新增使用者表單")
    void createForm_shouldReturnForm() throws Exception {
        when(roleService.findAll()).thenReturn(Arrays.asList(testRole));
        when(storeService.findAllActive()).thenReturn(Collections.emptyList());

        mockMvc.perform(get("/users/new"))
                .andExpect(status().isOk())
                .andExpect(view().name("accounts/users/form"))
                .andExpect(model().attributeExists("user"))
                .andExpect(model().attributeExists("roles"))
                .andExpect(model().attribute("isNew", true));
    }

    @Test
    @WithMockUser
    @DisplayName("GET /users/{id}/edit - 編輯使用者表單")
    void editForm_whenExists_shouldReturnForm() throws Exception {
        when(userService.findById(1L)).thenReturn(Optional.of(testUser));
        when(roleService.findAll()).thenReturn(Arrays.asList(testRole));
        when(storeService.findAllActive()).thenReturn(Collections.emptyList());

        mockMvc.perform(get("/users/1/edit"))
                .andExpect(status().isOk())
                .andExpect(view().name("accounts/users/form"))
                .andExpect(model().attributeExists("user"))
                .andExpect(model().attribute("isNew", false));
    }

    @Test
    @WithMockUser
    @DisplayName("GET /users/{id}/edit - 使用者不存在時重導向")
    void editForm_whenNotExists_shouldRedirect() throws Exception {
        when(userService.findById(99L)).thenReturn(Optional.empty());

        mockMvc.perform(get("/users/99/edit"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/users"));
    }

    @Test
    @WithMockUser
    @DisplayName("POST /users/save - 儲存使用者")
    void save_shouldRedirect() throws Exception {
        when(userService.existsByUsername(anyString())).thenReturn(false);
        when(userService.create(any(User.class), anyString())).thenReturn(testUser);
        when(roleService.findById(anyLong())).thenReturn(Optional.of(testRole));

        mockMvc.perform(post("/users/save")
                        .with(csrf())
                        .param("username", "newuser")
                        .param("name", "新使用者")
                        .param("newPassword", "password123")
                        .param("roleId", "1"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/users"));
    }

    @Test
    @WithMockUser
    @DisplayName("POST /users/{id}/delete - 刪除使用者")
    void delete_shouldRedirect() throws Exception {
        doNothing().when(userService).delete(1L);

        mockMvc.perform(post("/users/1/delete").with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/users"));

        verify(userService).delete(1L);
    }
}
