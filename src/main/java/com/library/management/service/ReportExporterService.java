package com.library.management.service;

import com.library.management.model.Book;
import com.library.management.model.BorrowRecord;
import com.library.management.model.Member;
import org.springframework.stereotype.Service;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintWriter;
import java.util.List;

@Service
public class ReportExporterService {

    public ByteArrayInputStream exportBooksToCsv(List<Book> books) {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        try (PrintWriter writer = new PrintWriter(out)) {
            writer.println("ID,Title,Author,ISBN,Category,Total Copies,Available Copies,Publisher,Year,Shelf Location");
            for (Book b : books) {
                String catName = b.getCategory() != null ? b.getCategory().getName() : "Uncategorized";
                writer.printf("\"%d\",\"%s\",\"%s\",\"%s\",\"%s\",\"%d\",\"%d\",\"%s\",\"%d\",\"%s\"\n",
                        b.getId(),
                        escapeCsv(b.getTitle()),
                        escapeCsv(b.getAuthor()),
                        b.getIsbn(),
                        escapeCsv(catName),
                        b.getTotalCopies(),
                        b.getAvailableCopies(),
                        escapeCsv(b.getPublisher()),
                        b.getPublicationYear() != null ? b.getPublicationYear() : 0,
                        escapeCsv(b.getShelfLocation() != null ? b.getShelfLocation() : "N/A"));
            }
            writer.flush();
            return new ByteArrayInputStream(out.toByteArray());
        }
    }

    public ByteArrayInputStream exportMembersToCsv(List<Member> members) {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        try (PrintWriter writer = new PrintWriter(out)) {
            writer.println("ID,Full Name,Email,Phone,Membership Type,Join Date,Status");
            for (Member m : members) {
                writer.printf("\"%d\",\"%s\",\"%s\",\"%s\",\"%s\",\"%s\",\"%s\"\n",
                        m.getId(),
                        escapeCsv(m.getFullName()),
                        escapeCsv(m.getEmail()),
                        escapeCsv(m.getPhone()),
                        m.getMembershipType(),
                        m.getJoinDate(),
                        m.getStatus());
            }
            writer.flush();
            return new ByteArrayInputStream(out.toByteArray());
        }
    }

    public ByteArrayInputStream exportLoansToCsv(List<BorrowRecord> loans) {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        try (PrintWriter writer = new PrintWriter(out)) {
            writer.println("ID,Book Title,Member Name,Issue Date,Due Date,Return Date,Status,Fine Amount");
            for (BorrowRecord r : loans) {
                writer.printf("\"%d\",\"%s\",\"%s\",\"%s\",\"%s\",\"%s\",\"%s\",\"%.2f\"\n",
                        r.getId(),
                        escapeCsv(r.getBook().getTitle()),
                        escapeCsv(r.getMember().getFullName()),
                        r.getIssueDate(),
                        r.getDueDate(),
                        r.getReturnDate() != null ? r.getReturnDate() : "N/A",
                        r.getStatus(),
                        r.getFineAmount());
            }
            writer.flush();
            return new ByteArrayInputStream(out.toByteArray());
        }
    }

    private String escapeCsv(String data) {
        if (data == null) return "";
        return data.replace("\"", "\"\"");
    }
}
