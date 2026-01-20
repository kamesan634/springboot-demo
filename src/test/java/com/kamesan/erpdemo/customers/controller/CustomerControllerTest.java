package com.kamesan.erpdemo.customers.controller;

import com.kamesan.erpdemo.customers.dto.CustomerListDTO;
import com.kamesan.erpdemo.customers.entity.Customer;
import com.kamesan.erpdemo.customers.entity.CustomerLevel;
import com.kamesan.erpdemo.customers.service.CustomerLevelService;
import com.kamesan.erpdemo.customers.service.CustomerService;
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
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * 客戶控制器測試
 *
 * @author Kamesan
 * @version 1.0.0
 */
@WebMvcTest(CustomerController.class)
@DisplayName("CustomerController 測試")
class CustomerControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private CustomerService customerService;

    @MockBean
    private CustomerLevelService customerLevelService;

    private Customer testCustomer;
    private CustomerListDTO testCustomerDTO;

    @BeforeEach
    void setUp() {
        testCustomer = Customer.builder()
                .memberNo("M0001")
                .name("測試客戶")
                .phone("0912345678")
                .email("test@example.com")
                .build();
        ReflectionTestUtils.setField(testCustomer, "id", 1L);

        // CustomerListDTO 是介面，使用匿名類別實作
        testCustomerDTO = new CustomerListDTO() {
            @Override public Long getId() { return 1L; }
            @Override public String getMemberNo() { return "M0001"; }
            @Override public String getName() { return "測試客戶"; }
            @Override public String getPhone() { return "0912345678"; }
            @Override public String getEmail() { return "test@example.com"; }
            @Override public String getLevelName() { return "一般會員"; }
            @Override public Integer getPoints() { return 0; }
            @Override public Boolean getIsActive() { return true; }
        };
    }

    @Test
    @WithMockUser
    @DisplayName("GET /customers - 客戶列表頁面")
    void list_shouldReturnListPage() throws Exception {
        when(customerService.findAllForList(any(Pageable.class)))
                .thenReturn(new PageImpl<>(Arrays.asList(testCustomerDTO)));

        mockMvc.perform(get("/customers"))
                .andExpect(status().isOk())
                .andExpect(view().name("customers/list"))
                .andExpect(model().attributeExists("customers"));
    }

    @Test
    @WithMockUser
    @DisplayName("GET /customers - 搜尋客戶")
    void list_withKeyword_shouldSearch() throws Exception {
        when(customerService.searchForList(eq("test"), any(Pageable.class)))
                .thenReturn(new PageImpl<>(Arrays.asList(testCustomerDTO)));

        mockMvc.perform(get("/customers").param("keyword", "test"))
                .andExpect(status().isOk())
                .andExpect(view().name("customers/list"))
                .andExpect(model().attribute("keyword", "test"));

        verify(customerService).searchForList(eq("test"), any(Pageable.class));
    }

    @Test
    @WithMockUser
    @DisplayName("GET /customers/new - 新增客戶表單")
    void createForm_shouldReturnForm() throws Exception {
        when(customerLevelService.findAllOrderByThreshold()).thenReturn(Collections.emptyList());

        mockMvc.perform(get("/customers/new"))
                .andExpect(status().isOk())
                .andExpect(view().name("customers/form"))
                .andExpect(model().attributeExists("customer"))
                .andExpect(model().attributeExists("genders"))
                .andExpect(model().attribute("isNew", true));
    }

    @Test
    @WithMockUser
    @DisplayName("GET /customers/{id}/edit - 編輯客戶表單")
    void editForm_whenExists_shouldReturnForm() throws Exception {
        when(customerService.findById(1L)).thenReturn(Optional.of(testCustomer));
        when(customerLevelService.findAllOrderByThreshold()).thenReturn(Collections.emptyList());

        mockMvc.perform(get("/customers/1/edit"))
                .andExpect(status().isOk())
                .andExpect(view().name("customers/form"))
                .andExpect(model().attributeExists("customer"))
                .andExpect(model().attribute("isNew", false));
    }

    @Test
    @WithMockUser
    @DisplayName("GET /customers/{id}/edit - 客戶不存在時重導向")
    void editForm_whenNotExists_shouldRedirect() throws Exception {
        when(customerService.findById(99L)).thenReturn(Optional.empty());

        mockMvc.perform(get("/customers/99/edit"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/customers"));
    }

    @Test
    @WithMockUser
    @DisplayName("POST /customers/save - 儲存新客戶")
    void save_newCustomer_shouldRedirect() throws Exception {
        when(customerService.existsByMemberNo(anyString())).thenReturn(false);
        when(customerService.save(any(Customer.class))).thenReturn(testCustomer);
        when(customerLevelService.findAllOrderByThreshold()).thenReturn(Collections.emptyList());

        mockMvc.perform(post("/customers/save")
                        .with(csrf())
                        .param("memberNo", "M0002")
                        .param("name", "新客戶")
                        .param("phone", "0987654321"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/customers"));

        verify(customerService).save(any(Customer.class));
    }

    @Test
    @WithMockUser
    @DisplayName("POST /customers/save - 會員編號重複時返回表單")
    void save_duplicateMemberNo_shouldReturnForm() throws Exception {
        when(customerService.existsByMemberNo("M0001")).thenReturn(true);
        when(customerLevelService.findAllOrderByThreshold()).thenReturn(Collections.emptyList());

        mockMvc.perform(post("/customers/save")
                        .with(csrf())
                        .param("memberNo", "M0001")
                        .param("name", "測試客戶")
                        .param("phone", "0912345678"))
                .andExpect(status().isOk())
                .andExpect(view().name("customers/form"));

        verify(customerService, never()).save(any(Customer.class));
    }

    @Test
    @WithMockUser
    @DisplayName("POST /customers/{id}/delete - 刪除客戶")
    void delete_shouldRedirect() throws Exception {
        doNothing().when(customerService).delete(1L);

        mockMvc.perform(post("/customers/1/delete").with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/customers"));

        verify(customerService).delete(1L);
    }

    @Test
    @WithMockUser
    @DisplayName("POST /customers/{id}/delete - 刪除失敗時顯示錯誤")
    void delete_whenError_shouldShowError() throws Exception {
        doThrow(new RuntimeException("關聯訂單")).when(customerService).delete(1L);

        mockMvc.perform(post("/customers/1/delete").with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/customers"))
                .andExpect(flash().attributeExists("error"));
    }
}
