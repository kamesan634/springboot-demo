package com.kamesan.erpdemo.accounts.repository;

import com.kamesan.erpdemo.accounts.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * 使用者資料存取層
 *
 * @author Kamesan
 * @version 1.0.0
 */
@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    /**
     * 根據帳號查詢使用者
     *
     * @param username 帳號
     * @return 使用者（如存在）
     */
    Optional<User> findByUsername(String username);

    /**
     * 檢查帳號是否存在
     *
     * @param username 帳號
     * @return 是否存在
     */
    boolean existsByUsername(String username);

    /**
     * 檢查 Email 是否存在
     *
     * @param email Email
     * @return 是否存在
     */
    boolean existsByEmail(String email);

    /**
     * 根據關鍵字搜尋使用者
     *
     * @param keyword  關鍵字（帳號或姓名）
     * @param pageable 分頁參數
     * @return 使用者分頁結果
     */
    @Query("SELECT u FROM User u WHERE u.username LIKE %:keyword% OR u.name LIKE %:keyword%")
    Page<User> searchByKeyword(@Param("keyword") String keyword, Pageable pageable);

    /**
     * 根據角色查詢使用者
     *
     * @param roleId   角色 ID
     * @param pageable 分頁參數
     * @return 使用者分頁結果
     */
    Page<User> findByRoleId(Long roleId, Pageable pageable);

    /**
     * 根據門市查詢使用者
     *
     * @param storeId  門市 ID
     * @param pageable 分頁參數
     * @return 使用者分頁結果
     */
    Page<User> findByStoreId(Long storeId, Pageable pageable);
}
