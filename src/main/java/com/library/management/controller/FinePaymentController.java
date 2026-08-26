package com.library.management.controller;

import com.library.management.service.BorrowService;
import com.library.management.service.FinePaymentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.util.UUID;

@Controller
@RequestMapping("/fines")
public class FinePaymentController {

    private final FinePaymentService finePaymentService;
    private final BorrowService borrowService;

    @Autowired
    public FinePaymentController(FinePaymentService finePaymentService, BorrowService borrowService) {
        this.finePaymentService = finePaymentService;
        this.borrowService = borrowService;
    }

    @GetMapping
    public String listFinePayments(Model model) {
        model.addAttribute("payments", finePaymentService.getAllPayments());
        model.addAttribute("totalCollected", finePaymentService.getTotalFinesCollected());
        model.addAttribute("overdueLoans", borrowService.getAllBorrowRecords().stream()
                .filter(r -> r.getFineAmount().compareTo(BigDecimal.ZERO) > 0).toList());
        model.addAttribute("activePage", "fines");
        return "fines";
    }

    @PostMapping("/pay")
    public String processPayment(@RequestParam("borrowRecordId") Long borrowRecordId,
                                 @RequestParam("amountPaid") BigDecimal amountPaid,
                                 @RequestParam("method") String method,
                                 RedirectAttributes redirectAttributes) {
        try {
            String txRef = "TXN-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
            finePaymentService.recordPayment(borrowRecordId, amountPaid, method, txRef);
            redirectAttributes.addFlashAttribute("successMessage", "Fine payment of $" + amountPaid + " recorded! Ref: " + txRef);
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/fines";
    }
}
