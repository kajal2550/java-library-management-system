package com.library.management.controller;

import com.library.management.service.BookService;
import com.library.management.service.BorrowService;
import com.library.management.service.MemberService;
import com.library.management.service.ReportExporterService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.InputStreamResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.io.ByteArrayInputStream;

@Controller
@RequestMapping("/reports")
public class ReportController {

    private final ReportExporterService reportExporterService;
    private final BookService bookService;
    private final MemberService memberService;
    private final BorrowService borrowService;

    @Autowired
    public ReportController(ReportExporterService reportExporterService,
                            BookService bookService,
                            MemberService memberService,
                            BorrowService borrowService) {
        this.reportExporterService = reportExporterService;
        this.bookService = bookService;
        this.memberService = memberService;
        this.borrowService = borrowService;
    }

    @GetMapping("/books/csv")
    public ResponseEntity<InputStreamResource> exportBooksCsv() {
        ByteArrayInputStream in = reportExporterService.exportBooksToCsv(bookService.getAllBooks());
        HttpHeaders headers = new HttpHeaders();
        headers.add("Content-Disposition", "attachment; filename=books_catalog_report.csv");

        return ResponseEntity.ok()
                .headers(headers)
                .contentType(MediaType.parseMediaType("application/csv"))
                .body(new InputStreamResource(in));
    }

    @GetMapping("/members/csv")
    public ResponseEntity<InputStreamResource> exportMembersCsv() {
        ByteArrayInputStream in = reportExporterService.exportMembersToCsv(memberService.getAllMembers());
        HttpHeaders headers = new HttpHeaders();
        headers.add("Content-Disposition", "attachment; filename=members_directory_report.csv");

        return ResponseEntity.ok()
                .headers(headers)
                .contentType(MediaType.parseMediaType("application/csv"))
                .body(new InputStreamResource(in));
    }

    @GetMapping("/loans/csv")
    public ResponseEntity<InputStreamResource> exportLoansCsv() {
        ByteArrayInputStream in = reportExporterService.exportLoansToCsv(borrowService.getAllBorrowRecords());
        HttpHeaders headers = new HttpHeaders();
        headers.add("Content-Disposition", "attachment; filename=loans_borrowing_report.csv");

        return ResponseEntity.ok()
                .headers(headers)
                .contentType(MediaType.parseMediaType("application/csv"))
                .body(new InputStreamResource(in));
    }
}
