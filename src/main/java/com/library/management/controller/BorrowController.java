package com.library.management.controller;

import com.library.management.service.BookService;
import com.library.management.service.BorrowService;
import com.library.management.service.MemberService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/loans")
public class BorrowController {

    private final BorrowService borrowService;
    private final BookService bookService;
    private final MemberService memberService;

    @Autowired
    public BorrowController(BorrowService borrowService, BookService bookService, MemberService memberService) {
        this.borrowService = borrowService;
        this.bookService = bookService;
        this.memberService = memberService;
    }

    @GetMapping
    public String listLoans(Model model) {
        model.addAttribute("loans", borrowService.getAllBorrowRecords());
        model.addAttribute("availableBooks", bookService.getAllBooks().stream().filter(b -> b.getAvailableCopies() > 0).toList());
        model.addAttribute("activeMembers", memberService.getAllMembers());
        model.addAttribute("activePage", "loans");
        return "loans";
    }

    @PostMapping("/issue")
    public String issueBook(@RequestParam("bookId") Long bookId,
                            @RequestParam("memberId") Long memberId,
                            @RequestParam(value = "days", defaultValue = "14") int days,
                            RedirectAttributes redirectAttributes) {
        try {
            borrowService.issueBook(bookId, memberId, days);
            redirectAttributes.addFlashAttribute("successMessage", "Book issued successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/loans";
    }

    @PostMapping("/return/{id}")
    public String returnBook(@PathVariable("id") Long id, RedirectAttributes redirectAttributes) {
        try {
            borrowService.returnBook(id);
            redirectAttributes.addFlashAttribute("successMessage", "Book returned successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/loans";
    }
}
