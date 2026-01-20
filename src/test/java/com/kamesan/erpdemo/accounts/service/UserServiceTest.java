package com.kamesan.erpdemo.accounts.service;

import com.kamesan.erpdemo.accounts.entity.User;
import com.kamesan.erpdemo.accounts.repository.UserRepository;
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
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Arrays;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * 使用者服務層測試
 *
 * @author Kamesan
 * @version 1.0.0
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("UserService 單元測試")
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserService userService;

    private User testUser;
    private Pageable pageable;

    @BeforeEach
    void setUp() {
        testUser = User.builder()
                .username("testuser")
                .password("encoded_password")
                .name("測試使用者")
                .isActive(true)
                .build();
        ReflectionTestUtils.setField(testUser, "id", 1L);
        pageable = PageRequest.of(0, 10);
    }

    @Test
    @DisplayName("查詢所有使用者 - 成功返回分頁結果")
    void findAll_shouldReturnPageOfUsers() {
        // Given
        Page<User> expectedPage = new PageImpl<>(Arrays.asList(testUser), pageable, 1);
        when(userRepository.findAll(pageable)).thenReturn(expectedPage);

        // When
        Page<User> result = userService.findAll(pageable);

        // Then
        assertThat(result.getContent()).hasSize(1);
    }

    @Test
    @DisplayName("搜尋使用者 - 返回匹配結果")
    void search_shouldReturnMatchingUsers() {
        // Given
        Page<User> expectedPage = new PageImpl<>(Arrays.asList(testUser), pageable, 1);
        when(userRepository.searchByKeyword("test", pageable)).thenReturn(expectedPage);

        // When
        Page<User> result = userService.search("test", pageable);

        // Then
        assertThat(result.getContent()).hasSize(1);
    }

    @Test
    @DisplayName("根據 ID 查詢 - 存在時返回使用者")
    void findById_whenExists_shouldReturnUser() {
        // Given
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));

        // When
        Optional<User> result = userService.findById(1L);

        // Then
        assertThat(result).isPresent();
        assertThat(result.get().getUsername()).isEqualTo("testuser");
    }

    @Test
    @DisplayName("根據使用者名稱查詢 - 存在時返回使用者")
    void findByUsername_whenExists_shouldReturnUser() {
        // Given
        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(testUser));

        // When
        Optional<User> result = userService.findByUsername("testuser");

        // Then
        assertThat(result).isPresent();
    }

    @Test
    @DisplayName("儲存使用者 - 成功儲存並返回")
    void save_shouldSaveAndReturnUser() {
        // Given
        when(userRepository.save(any(User.class))).thenReturn(testUser);

        // When
        User result = userService.save(testUser);

        // Then
        assertThat(result.getUsername()).isEqualTo("testuser");
    }

    @Test
    @DisplayName("建立使用者 - 密碼加密並儲存")
    void create_shouldEncodePasswordAndSave() {
        // Given
        when(passwordEncoder.encode("rawPassword")).thenReturn("encoded_password");
        when(userRepository.save(any(User.class))).thenReturn(testUser);

        // When
        User result = userService.create(testUser, "rawPassword");

        // Then
        assertThat(result.getUsername()).isEqualTo("testuser");
        verify(passwordEncoder, times(1)).encode("rawPassword");
    }

    @Test
    @DisplayName("刪除使用者 - 成功刪除")
    void delete_shouldDeleteUser() {
        // Given
        doNothing().when(userRepository).deleteById(1L);

        // When
        userService.delete(1L);

        // Then
        verify(userRepository, times(1)).deleteById(1L);
    }

    @Test
    @DisplayName("檢查使用者名稱是否存在 - 存在時返回 true")
    void existsByUsername_whenExists_shouldReturnTrue() {
        // Given
        when(userRepository.existsByUsername("testuser")).thenReturn(true);

        // When
        boolean result = userService.existsByUsername("testuser");

        // Then
        assertThat(result).isTrue();
    }

    @Test
    @DisplayName("統計使用者總數 - 返回正確數量")
    void count_shouldReturnCount() {
        // Given
        when(userRepository.count()).thenReturn(10L);

        // When
        long result = userService.count();

        // Then
        assertThat(result).isEqualTo(10L);
    }
}
