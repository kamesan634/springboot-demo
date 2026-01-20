package com.kamesan.erpdemo.purchasing.repository;

import com.kamesan.erpdemo.accounts.entity.Store;
import com.kamesan.erpdemo.purchasing.entity.PurchaseOrder;
import com.kamesan.erpdemo.suppliers.entity.Supplier;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * 採購單資料存取層測試
 *
 * @author Kamesan
 * @version 1.0.0
 */
@DataJpaTest
@ActiveProfiles("test")
@DisplayName("PurchaseOrderRepository 整合測試")
class PurchaseOrderRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private PurchaseOrderRepository purchaseOrderRepository;

    private Supplier testSupplier;
    private Store testStore;
    private PurchaseOrder testPurchaseOrder;

    @BeforeEach
    void setUp() {
        // 建立測試供應商
        testSupplier = Supplier.builder()
                .code("SUP001")
                .name("測試供應商")
                .isActive(true)
                .build();
        entityManager.persist(testSupplier);

        // 建立測試門市
        testStore = Store.builder()
                .code("STORE001")
                .name("台北總店")
                .type(Store.StoreType.STORE)
                .isActive(true)
                .build();
        entityManager.persist(testStore);

        // 建立測試採購單
        testPurchaseOrder = PurchaseOrder.builder()
                .poNo("PO20240101001")
                .supplier(testSupplier)
                .store(testStore)
                .status(PurchaseOrder.POStatus.DRAFT)
                .totalAmount(new BigDecimal("5000.00"))
                .orderDate(LocalDate.now())
                .build();
        entityManager.persist(testPurchaseOrder);
        entityManager.flush();
    }

    @Test
    @DisplayName("根據採購單號查詢 - 存在時返回採購單")
    void findByPoNo_whenExists_shouldReturnPurchaseOrder() {
        // When
        Optional<PurchaseOrder> result = purchaseOrderRepository.findByPoNo("PO20240101001");

        // Then
        assertThat(result).isPresent();
        assertThat(result.get().getTotalAmount()).isEqualByComparingTo(new BigDecimal("5000.00"));
    }

    @Test
    @DisplayName("根據採購單號查詢 - 不存在時返回空")
    void findByPoNo_whenNotExists_shouldReturnEmpty() {
        // When
        Optional<PurchaseOrder> result = purchaseOrderRepository.findByPoNo("NONEXIST");

        // Then
        assertThat(result).isEmpty();
    }

    @Test
    @DisplayName("根據供應商查詢 - 返回該供應商的所有採購單")
    void findBySupplierId_shouldReturnSupplierPurchaseOrders() {
        // When
        Page<PurchaseOrder> result = purchaseOrderRepository.findBySupplierId(
                testSupplier.getId(), PageRequest.of(0, 10));

        // Then
        assertThat(result.getContent()).hasSize(1);
    }

    @Test
    @DisplayName("根據狀態查詢 - 返回該狀態的所有採購單")
    void findByStatus_shouldReturnPurchaseOrdersByStatus() {
        // When
        Page<PurchaseOrder> result = purchaseOrderRepository.findByStatus(
                PurchaseOrder.POStatus.DRAFT, PageRequest.of(0, 10));

        // Then
        assertThat(result.getContent()).hasSize(1);
    }

    @Test
    @DisplayName("Fetch Join 查詢所有採購單 - 返回包含關聯資料的結果")
    void findAllWithAssociations_shouldReturnWithAssociations() {
        // When
        Page<PurchaseOrder> result = purchaseOrderRepository.findAllWithAssociations(
                PageRequest.of(0, 10));

        // Then
        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getContent().get(0).getSupplier()).isNotNull();
        assertThat(result.getContent().get(0).getStore()).isNotNull();
    }
}
