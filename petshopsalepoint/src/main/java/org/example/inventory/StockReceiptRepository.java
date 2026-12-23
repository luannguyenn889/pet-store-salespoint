package org.example.inventory;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Kho lưu trữ lịch sử phiếu nhập kho (FR-06, BR-12).
 */
public interface StockReceiptRepository extends JpaRepository<StockReceipt, Long> {

    List<StockReceipt> findAllByOrderByCreatedAtDescIdDesc();

    List<StockReceipt> findByProductIdOrderByCreatedAtDescIdDesc(String productId);
}
