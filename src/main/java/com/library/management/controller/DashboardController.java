package com.library.management.controller;

import com.library.management.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class DashboardController {

    private final BookService bookService;
    private final MemberService memberService;
    private final BorrowService borrowService;
    private final CategoryService categoryService;
    private final ReservationService reservationService;
    private final FinePaymentService finePaymentService;
    private final AuditService auditService;

    @Autowired
    public DashboardController(BookService bookService,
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

    @GetMapping("/")
    public String index(Model model) {
        model.addAttribute("totalBooks", bookService.getTotalBooksCount());
        model.addAttribute("availableBooks", bookService.getAvailableBooksCount());
        model.addAttribute("totalMembers", memberService.getTotalMembersCount());
        model.addAttribute("activeLoans", borrowService.getActiveLoansCount());
        model.addAttribute("overdueLoans", borrowService.getOverdueLoansCount());
        model.addAttribute("pendingReservations", reservationService.getPendingReservationsCount());
        model.addAttribute("totalFinesCollected", finePaymentService.getTotalFinesCollected());
        model.addAttribute("recentLoans", borrowService.getRecentLoans());
        model.addAttribute("auditLogs", auditService.getRecentLogs().stream().limit(6).toList());
        model.addAttribute("categories", categoryService.getAllCategories());
        model.addAttribute("activePage", "dashboard");
        return "dashboard";
    }
}
