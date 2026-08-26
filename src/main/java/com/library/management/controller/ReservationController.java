package com.library.management.controller;

import com.library.management.service.BookService;
import com.library.management.service.MemberService;
import com.library.management.service.ReservationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/reservations")
public class ReservationController {

    private final ReservationService reservationService;
    private final BookService bookService;
    private final MemberService memberService;

    @Autowired
    public ReservationController(ReservationService reservationService,
                                 BookService bookService,
                                 MemberService memberService) {
        this.reservationService = reservationService;
        this.bookService = bookService;
        this.memberService = memberService;
    }

    @GetMapping
    public String listReservations(Model model) {
        model.addAttribute("reservations", reservationService.getAllReservations());
        model.addAttribute("books", bookService.getAllBooks());
        model.addAttribute("members", memberService.getAllMembers());
        model.addAttribute("activePage", "reservations");
        return "reservations";
    }

    @PostMapping("/create")
    public String createReservation(@RequestParam("bookId") Long bookId,
                                    @RequestParam("memberId") Long memberId,
                                    RedirectAttributes redirectAttributes) {
        try {
            reservationService.reserveBook(bookId, memberId);
            redirectAttributes.addFlashAttribute("successMessage", "Book reservation hold created!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/reservations";
    }

    @PostMapping("/cancel/{id}")
    public String cancelReservation(@PathVariable("id") Long id, RedirectAttributes redirectAttributes) {
        try {
            reservationService.cancelReservation(id);
            redirectAttributes.addFlashAttribute("successMessage", "Reservation cancelled.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/reservations";
    }
}
