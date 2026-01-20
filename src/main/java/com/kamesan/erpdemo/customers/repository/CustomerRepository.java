package com.kamesan.erpdemo.customers.repository;

import com.kamesan.erpdemo.customers.dto.CustomerListDTO;
import com.kamesan.erpdemo.customers.entity.Customer;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 客戶資料存取層
 *
 * @author Kamesan
 * @version 1.0.0
 */
@Repository
public interface CustomerRepository extends JpaRepository<Customer, Long> {

    /*
     * ============================================================
     * DTO 投影查詢（Demo 展示用）
     * ============================================================
     * 使用 Interface-based Projection 直接在 SQL 層取得需要的欄位，
     * 避免 LazyInitializationException，同時提升查詢效能。
     *
     * 與 @EntityGraph 的差異：
     * - @EntityGraph：載入完整 Entity，適合需要修改資料的場景
     * - DTO 投影：只載入指定欄位，適合唯讀列表顯示，效能更好
     * ============================================================
     */

    /**
     * 分頁查詢客戶列表（DTO 投影）
     *
     * @param pageable 分頁參數
     * @return 客戶 DTO 分頁結果
     */
    @Query("SELECT c.id as id, c.memberNo as memberNo, c.name as name, " +
           "c.phone as phone, c.email as email, c.level.name as levelName, " +
           "c.points as points, c.isActive as isActive " +
           "FROM Customer c LEFT JOIN c.level")
    Page<CustomerListDTO> findAllAsDTO(Pageable pageable);

    /**
     * 根據關鍵字搜尋客戶（DTO 投影）
     *
     * @param keyword  關鍵字
     * @param pageable 分頁參數
     * @return 客戶 DTO 分頁結果
     */
    @Query("SELECT c.id as id, c.memberNo as memberNo, c.name as name, " +
           "c.phone as phone, c.email as email, c.level.name as levelName, " +
           "c.points as points, c.isActive as isActive " +
           "FROM Customer c LEFT JOIN c.level " +
           "WHERE c.memberNo LIKE %:keyword% OR c.name LIKE %:keyword% OR c.phone LIKE %:keyword%")
    Page<CustomerListDTO> searchByKeywordAsDTO(@Param("keyword") String keyword, Pageable pageable);

    /**
     * 根據會員編號查詢
     *
     * @param memberNo 會員編號
     * @return 客戶（如存在）
     */
    Optional<Customer> findByMemberNo(String memberNo);

    /**
     * 根據電話查詢
     *
     * @param phone 電話
     * @return 客戶（如存在）
     */
    Optional<Customer> findByPhone(String phone);

    /**
     * 檢查會員編號是否存在
     *
     * @param memberNo 會員編號
     * @return 是否存在
     */
    boolean existsByMemberNo(String memberNo);

    /**
     * 根據關鍵字搜尋客戶
     *
     * @param keyword  關鍵字（會員編號、姓名或電話）
     * @param pageable 分頁參數
     * @return 客戶分頁結果
     */
    @Query("SELECT c FROM Customer c WHERE c.memberNo LIKE %:keyword% OR c.name LIKE %:keyword% OR c.phone LIKE %:keyword%")
    Page<Customer> searchByKeyword(@Param("keyword") String keyword, Pageable pageable);

    /**
     * 根據會員等級查詢
     *
     * @param levelId  等級 ID
     * @param pageable 分頁參數
     * @return 客戶分頁結果
     */
    Page<Customer> findByLevelId(Long levelId, Pageable pageable);

    /**
     * 查詢所有啟用的客戶
     *
     * @return 客戶列表
     */
    List<Customer> findByIsActiveTrue();

    /**
     * 檢查手機是否存在
     *
     * @param phone 手機號碼
     * @return 是否存在
     */
    boolean existsByPhone(String phone);

    /**
     * 檢查 Email 是否存在
     *
     * @param email Email
     * @return 是否存在
     */
    boolean existsByEmail(String email);
}
