package com.kamesan.erpdemo.accounts.controller;

import com.kamesan.erpdemo.accounts.entity.Store;
import com.kamesan.erpdemo.accounts.service.StoreService;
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
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * 門市控制器測試
 *
 * @author Kamesan
 * @version 1.0.0
 */
@WebMvcTest(StoreController.class)
@DisplayName("StoreController 測試")
class StoreControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private StoreService storeService;

    private Store testStore;

    @BeforeEach
    void setUp() {
        testStore = Store.builder()
                .code("STORE001")
                .name("台北總店")
                .type(Store.StoreType.STORE)
                .address("台北市中正區")
                .phone("02-12345678")
                .isActive(true)
                .build();
        ReflectionTestUtils.setField(testStore, "id", 1L);
    }

    @Test
    @WithMockUser
    @DisplayName("GET /stores - 門市列表頁面")
    void list_shouldReturnListPage() throws Exception {
        when(storeService.findAll(any(Pageable.class)))
                .thenReturn(new PageImpl<>(Arrays.asList(testStore)));

        mockMvc.perform(get("/stores"))
                .andExpect(status().isOk())
                .andExpect(view().name("accounts/stores/list"))
                .andExpect(model().attributeExists("stores"))
                .andExpect(model().attributeExists("storeTypes"));
    }

    @Test
    @WithMockUser
    @DisplayName("GET /stores/new - 新增門市表單")
    void createForm_shouldReturnForm() throws Exception {
        mockMvc.perform(get("/stores/new"))
                .andExpect(status().isOk())
                .andExpect(view().name("accounts/stores/form"))
                .andExpect(model().attributeExists("store"))
                .andExpect(model().attribute("isNew", true));
    }

    @Test
    @WithMockUser
    @DisplayName("GET /stores/{id}/edit - 編輯門市表單")
    void editForm_whenExists_shouldReturnForm() throws Exception {
        when(storeService.findById(1L)).thenReturn(Optional.of(testStore));

        mockMvc.perform(get("/stores/1/edit"))
                .andExpect(status().isOk())
                .andExpect(view().name("accounts/stores/form"))
                .andExpect(model().attributeExists("store"))
                .andExpect(model().attribute("isNew", false));
    }

    @Test
    @WithMockUser
    @DisplayName("GET /stores/{id}/edit - 門市不存在時重導向")
    void editForm_whenNotExists_shouldRedirect() throws Exception {
        when(storeService.findById(99L)).thenReturn(Optional.empty());

        mockMvc.perform(get("/stores/99/edit"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/stores"));
    }

    @Test
    @WithMockUser
    @DisplayName("POST /stores/save - 儲存新門市")
    void save_newStore_shouldRedirect() throws Exception {
        when(storeService.existsByCode(anyString())).thenReturn(false);
        when(storeService.save(any(Store.class))).thenReturn(testStore);

        mockMvc.perform(post("/stores/save")
                        .with(csrf())
                        .param("code", "STORE002")
                        .param("name", "新門市")
                        .param("type", "STORE"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/stores"));

        verify(storeService).save(any(Store.class));
    }

    @Test
    @WithMockUser
    @DisplayName("POST /stores/save - 代碼重複時返回表單")
    void save_duplicateCode_shouldReturnForm() throws Exception {
        when(storeService.existsByCode("STORE001")).thenReturn(true);

        mockMvc.perform(post("/stores/save")
                        .with(csrf())
                        .param("code", "STORE001")
                        .param("name", "新門市")
                        .param("type", "STORE"))
                .andExpect(status().isOk())
                .andExpect(view().name("accounts/stores/form"));

        verify(storeService, never()).save(any(Store.class));
    }

    @Test
    @WithMockUser
    @DisplayName("POST /stores/{id}/delete - 刪除門市")
    void delete_shouldRedirect() throws Exception {
        doNothing().when(storeService).delete(1L);

        mockMvc.perform(post("/stores/1/delete").with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/stores"));

        verify(storeService).delete(1L);
    }

    @Test
    @WithMockUser
    @DisplayName("POST /stores/{id}/delete - 刪除失敗時顯示錯誤")
    void delete_whenError_shouldShowError() throws Exception {
        doThrow(new RuntimeException("關聯資料")).when(storeService).delete(1L);

        mockMvc.perform(post("/stores/1/delete").with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/stores"))
                .andExpect(flash().attributeExists("error"));
    }
}
