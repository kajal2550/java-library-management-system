package com.library.management.repository;

import com.library.management.model.FinePayment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;

@Repository
public interface FinePaymentRepository extends JpaRepository<FinePayment, Long> {

    List<FinePayment> findByMemberId(Long memberId);

    List<FinePayment> findByBorrowRecordId(Long borrowRecordId);

    @Query("SELECT COALESCE(SUM(f.amountPaid), 0) FROM FinePayment f WHERE f.status = 'COMPLETED'")
    BigDecimal getTotalFinesCollected();
}
