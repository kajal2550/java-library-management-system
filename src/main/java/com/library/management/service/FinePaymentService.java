package com.library.management.service;

import com.library.management.model.BorrowRecord;
import com.library.management.model.FinePayment;
import com.library.management.repository.BorrowRecordRepository;
import com.library.management.repository.FinePaymentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@Transactional
public class FinePaymentService {

    private final FinePaymentRepository finePaymentRepository;
    private final BorrowRecordRepository borrowRecordRepository;
    private final AuditService auditService;

    @Autowired
    public FinePaymentService(FinePaymentRepository finePaymentRepository,
                              BorrowRecordRepository borrowRecordRepository,
                              AuditService auditService) {
        this.finePaymentRepository = finePaymentRepository;
        this.borrowRecordRepository = borrowRecordRepository;
        this.auditService = auditService;
    }

    public List<FinePayment> getAllPayments() {
        return finePaymentRepository.findAll();
    }

    public FinePayment recordPayment(Long borrowRecordId, BigDecimal amountPaid, String method, String txRef) {
        BorrowRecord record = borrowRecordRepository.findById(borrowRecordId)
                .orElseThrow(() -> new IllegalArgumentException("Borrow record not found: " + borrowRecordId));

        FinePayment payment = new FinePayment(record, record.getMember(), amountPaid, method, txRef);
        FinePayment saved = finePaymentRepository.save(payment);

        // Update remaining fine amount on record
        BigDecimal remaining = record.getFineAmount().subtract(amountPaid);
        record.setFineAmount(remaining.compareTo(BigDecimal.ZERO) < 0 ? BigDecimal.ZERO : remaining);
        borrowRecordRepository.save(record);

        auditService.logAction("FINE_PAID",
                "Payment of $" + amountPaid + " received for Member " + record.getMember().getFullName() + " (Tx: " + txRef + ")",
                "Finance Admin");

        return saved;
    }

    public BigDecimal getTotalFinesCollected() {
        BigDecimal total = finePaymentRepository.getTotalFinesCollected();
        return total != null ? total : BigDecimal.ZERO;
    }
}
