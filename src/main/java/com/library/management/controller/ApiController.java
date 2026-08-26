package com.library.management.controller;

import com.library.management.model.*;
import com.library.management.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1")
public class ApiController {

    private final BookService bookService;
    private final MemberService memberService;
    private final BorrowService borrowService;
    private final CategoryService categoryService;
    private final ReservationService reservationService;
    private final FinePaymentService finePaymentService;
    private final AuditService auditService;

    @Autowired
    public ApiController(BookService bookService,
                         MemberService memberService,
                         BorrowService borrowService,
                         CategoryService categoryService,
                         ReservationService reservationService,
                         FinePaymentService finePaymentService,
                         AuditService auditService) {
        this.bookService = bookService;
        this.memberService = memberService;
        this.borrowService = borrowService;
        this.categoryService = categoryService;
        this.reservationService = reservationService;
        this.finePaymentService = finePaymentService;
        this.auditService = auditService;
    }

    // Books APIs
    @GetMapping("/books")
    public ResponseEntity<List<Book>> getAllBooks() {
        return ResponseEntity.ok(bookService.getAllBooks());
    }

    @GetMapping("/books/{id}")
    public ResponseEntity<Book> getBookById(@PathVariable Long id) {
        return bookService.getBookById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping("/books")
    public ResponseEntity<Book> createBook(@RequestBody Book book) {
        return ResponseEntity.ok(bookService.saveBook(book));
    }

    // Members APIs
    @GetMapping("/members")
    public ResponseEntity<List<Member>> getAllMembers() {
        return ResponseEntity.ok(memberService.getAllMembers());
    }

    // Loans APIs
    @GetMapping("/loans")
    public ResponseEntity<List<BorrowRecord>> getAllLoans() {
        return ResponseEntity.ok(borrowService.getAllBorrowRecords());
    }

    // Reservations APIs
    @GetMapping("/reservations")
    public ResponseEntity<List<Reservation>> getAllReservations() {
        return ResponseEntity.ok(reservationService.getAllReservations());
    }

    // Audit Logs APIs
    @GetMapping("/audit-logs")
    public ResponseEntity<List<AuditLog>> getAuditLogs() {
        return ResponseEntity.ok(auditService.getRecentLogs());
    }

    // Summary Statistics API
    @GetMapping("/stats")
    public ResponseEntity<Map<String, Object>> getStats() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalBooks", bookService.getTotalBooksCount());
        stats.put("availableBooks", bookService.getAvailableBooksCount());
        stats.put("totalMembers", memberService.getTotalMembersCount());
        stats.put("activeLoans", borrowService.getActiveLoansCount());
        stats.put("overdueLoans", borrowService.getOverdueLoansCount());
        stats.put("pendingReservations", reservationService.getPendingReservationsCount());
        stats.put("totalFinesCollected", finePaymentService.getTotalFinesCollected());
        return ResponseEntity.ok(stats);
    }
}
