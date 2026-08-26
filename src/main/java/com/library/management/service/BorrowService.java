package com.library.management.service;

import com.library.management.model.Book;
import com.library.management.model.BorrowRecord;
import com.library.management.model.BorrowRecord.LoanStatus;
import com.library.management.model.Member;
import com.library.management.repository.BookRepository;
import com.library.management.repository.BorrowRecordRepository;
import com.library.management.repository.MemberRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class BorrowService {

    private final BorrowRecordRepository borrowRecordRepository;
    private final BookRepository bookRepository;
    private final MemberRepository memberRepository;
    private final ReservationService reservationService;
    private final AuditService auditService;

    @Autowired
    public BorrowService(BorrowRecordRepository borrowRecordRepository,
                         BookRepository bookRepository,
                         MemberRepository memberRepository,
                         ReservationService reservationService,
                         AuditService auditService) {
        this.borrowRecordRepository = borrowRecordRepository;
        this.bookRepository = bookRepository;
        this.memberRepository = memberRepository;
        this.reservationService = reservationService;
        this.auditService = auditService;
    }

    public List<BorrowRecord> getAllBorrowRecords() {
        List<BorrowRecord> records = borrowRecordRepository.findAll();
        records.forEach(this::updateOverdueStateIfNeeded);
        return records;
    }

    public Optional<BorrowRecord> getRecordById(Long id) {
        Optional<BorrowRecord> record = borrowRecordRepository.findById(id);
        record.ifPresent(this::updateOverdueStateIfNeeded);
        return record;
    }

    public BorrowRecord issueBook(Long bookId, Long memberId, int daysToBorrow) {
        Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> new IllegalArgumentException("Book not found with ID: " + bookId));

        if (book.getAvailableCopies() <= 0) {
            throw new IllegalStateException("No available copies of book: " + book.getTitle());
        }

        Member member = memberRepository.findById(memberId)
                .orElseThrow(() -> new IllegalArgumentException("Member not found with ID: " + memberId));

        if (member.getStatus() != Member.MemberStatus.ACTIVE) {
            throw new IllegalStateException("Member account is not active: " + member.getFullName());
        }

        // Decrement available copies
        book.setAvailableCopies(book.getAvailableCopies() - 1);
        bookRepository.save(book);

        BorrowRecord record = new BorrowRecord(book, member, LocalDate.now(), daysToBorrow <= 0 ? 14 : daysToBorrow);
        BorrowRecord saved = borrowRecordRepository.save(record);

        auditService.logAction("LOAN_ISSUED",
                "Issued book '" + book.getTitle() + "' to member: " + member.getFullName() + " (Due: " + saved.getDueDate() + ")",
                "Librarian");

        return saved;
    }

    public BorrowRecord returnBook(Long recordId) {
        BorrowRecord record = borrowRecordRepository.findById(recordId)
                .orElseThrow(() -> new IllegalArgumentException("Borrow record not found with ID: " + recordId));

        if (record.getStatus() == LoanStatus.RETURNED) {
            throw new IllegalStateException("This book has already been returned.");
        }

        record.setReturnDate(LocalDate.now());
        record.setStatus(LoanStatus.RETURNED);

        BigDecimal fine = record.calculateFine();
        record.setFineAmount(fine);

        // Increment available copies
        Book book = record.getBook();
        book.setAvailableCopies(book.getAvailableCopies() + 1);
        bookRepository.save(book);

        BorrowRecord saved = borrowRecordRepository.save(record);

        auditService.logAction("LOAN_RETURNED",
                "Book '" + book.getTitle() + "' returned by " + record.getMember().getFullName() + " (Fine: $" + fine + ")",
                "Librarian");

        // Trigger reservation queue check
        reservationService.processReturnForReservations(book);

        return saved;
    }

    private void updateOverdueStateIfNeeded(BorrowRecord record) {
        if (record.getStatus() == LoanStatus.ISSUED && LocalDate.now().isAfter(record.getDueDate())) {
            record.setStatus(LoanStatus.OVERDUE);
            record.setFineAmount(record.calculateFine());
            borrowRecordRepository.save(record);
        }
    }

    public long getActiveLoansCount() {
        return borrowRecordRepository.countByStatus(LoanStatus.ISSUED) + borrowRecordRepository.countByStatus(LoanStatus.OVERDUE);
    }

    public long getOverdueLoansCount() {
        return borrowRecordRepository.countOverdueLoans(LocalDate.now());
    }

    public List<BorrowRecord> getRecentLoans() {
        List<BorrowRecord> records = borrowRecordRepository.findRecentLoans();
        records.forEach(this::updateOverdueStateIfNeeded);
        return records;
    }
}
