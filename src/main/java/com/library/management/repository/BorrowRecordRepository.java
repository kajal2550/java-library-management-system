package com.library.management.repository;

import com.library.management.model.BorrowRecord;
import com.library.management.model.BorrowRecord.LoanStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.time.LocalDate;
import java.util.List;

@Repository
public interface BorrowRecordRepository extends JpaRepository<BorrowRecord, Long> {

    List<BorrowRecord> findByMemberId(Long memberId);

    List<BorrowRecord> findByBookId(Long bookId);

    List<BorrowRecord> findByStatus(LoanStatus status);

    @Query("SELECT r FROM BorrowRecord r WHERE r.status = 'ISSUED' AND r.dueDate < :today")
    List<BorrowRecord> findOverdueLoans(@Param("today") LocalDate today);

    long countByStatus(LoanStatus status);

    @Query("SELECT COUNT(r) FROM BorrowRecord r WHERE r.status = 'ISSUED' AND r.dueDate < :today")
    long countOverdueLoans(@Param("today") LocalDate today);

    @Query("SELECT r FROM BorrowRecord r ORDER BY r.issueDate DESC")
    List<BorrowRecord> findRecentLoans();
}
