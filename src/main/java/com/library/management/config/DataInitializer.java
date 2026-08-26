package com.library.management.config;

import com.library.management.model.*;
import com.library.management.repository.BorrowRecordRepository;
import com.library.management.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;

@Component
public class DataInitializer implements CommandLineRunner {

    private final CategoryService categoryService;
    private final BookService bookService;
    private final MemberService memberService;
    private final BorrowService borrowService;
    private final BorrowRecordRepository borrowRecordRepository;
    private final LibraryBranchService branchService;
    private final ReservationService reservationService;
    private final FinePaymentService finePaymentService;
    private final BookReviewService reviewService;
    private final AuditService auditService;

    @Autowired
    public DataInitializer(CategoryService categoryService,
                           BookService bookService,
                           MemberService memberService,
                           BorrowService borrowService,
                           BorrowRecordRepository borrowRecordRepository,
                           LibraryBranchService branchService,
                           ReservationService reservationService,
                           FinePaymentService finePaymentService,
                           BookReviewService reviewService,
                           AuditService auditService) {
        this.categoryService = categoryService;
        this.bookService = bookService;
        this.memberService = memberService;
        this.borrowService = borrowService;
        this.borrowRecordRepository = borrowRecordRepository;
        this.branchService = branchService;
        this.reservationService = reservationService;
        this.finePaymentService = finePaymentService;
        this.reviewService = reviewService;
        this.auditService = auditService;
    }

    @Override
    public void run(String... args) throws Exception {
        if (categoryService.getAllCategories().isEmpty()) {
            // Seed Branches
            LibraryBranch mainBranch = branchService.saveBranch(new LibraryBranch("Central Library", "100 University Plaza", "+1 (555) 010-1000", "Dr. Marcus Vance"));
            LibraryBranch techBranch = branchService.saveBranch(new LibraryBranch("Science & Tech Branch", "405 Innovation Drive", "+1 (555) 010-2000", "Elena Rostova"));

            // Seed Categories
            Category cs = categoryService.saveCategory(new Category("Computer Science", "Programming, Data Structures, AI, and Software Engineering"));
            Category fiction = categoryService.saveCategory(new Category("Fiction & Literature", "Classic novels, science fiction, and contemporary stories"));
            Category science = categoryService.saveCategory(new Category("Science & Tech", "Physics, Astronomy, Biology, and Mathematics"));
            Category history = categoryService.saveCategory(new Category("History & Biography", "World history, memoirs, and historical accounts"));
            Category business = categoryService.saveCategory(new Category("Business & Economics", "Finance, Management, Entrepreneurship, and Strategy"));

            // Seed Books
            Book book1 = bookService.saveBook(new Book(
                    "Clean Code: A Handbook of Agile Software Craftsmanship",
                    "Robert C. Martin",
                    "978-0132350884",
                    "Prentice Hall",
                    2008,
                    5,
                    3,
                    "https://images.unsplash.com/photo-1532012197267-da84d127e765?auto=format&fit=crop&w=400&q=80",
                    cs,
                    techBranch,
                    "Floor 2 - Shelf 4B"
            ));

            Book book2 = bookService.saveBook(new Book(
                    "Designing Data-Intensive Applications",
                    "Martin Kleppmann",
                    "978-1491903070",
                    "O'Reilly Media",
                    2017,
                    4,
                    2,
                    "https://images.unsplash.com/photo-1544716278-ca5e3f4abd8c?auto=format&fit=crop&w=400&q=80",
                    cs,
                    techBranch,
                    "Floor 2 - Shelf 5A"
            ));

            Book book3 = bookService.saveBook(new Book(
                    "Dune",
                    "Frank Herbert",
                    "978-0441172719",
                    "Chilton Books",
                    1965,
                    6,
                    5,
                    "https://images.unsplash.com/photo-1543002588-bfa74002ed7e?auto=format&fit=crop&w=400&q=80",
                    fiction,
                    mainBranch,
                    "Floor 1 - Shelf 12C"
            ));

            Book book4 = bookService.saveBook(new Book(
                    "Sapiens: A Brief History of Humankind",
                    "Yuval Noah Harari",
                    "978-0062316097",
                    "Harper",
                    2014,
                    8,
                    6,
                    "https://images.unsplash.com/photo-1512820790803-83ca734da794?auto=format&fit=crop&w=400&q=80",
                    history,
                    mainBranch,
                    "Floor 3 - Shelf 2A"
            ));

            Book book5 = bookService.saveBook(new Book(
                    "The Pragmatic Programmer",
                    "Andrew Hunt, David Thomas",
                    "978-0135957059",
                    "Addison-Wesley",
                    2019,
                    3,
                    0,
                    "https://images.unsplash.com/photo-1589829085413-56de8ae18c73?auto=format&fit=crop&w=400&q=80",
                    cs,
                    techBranch,
                    "Floor 2 - Shelf 4A"
            ));

            Book book6 = bookService.saveBook(new Book(
                    "Zero to One",
                    "Peter Thiel",
                    "978-0753555194",
                    "Crown Business",
                    2014,
                    5,
                    4,
                    "https://images.unsplash.com/photo-1524995997946-a1c2e315a42f?auto=format&fit=crop&w=400&q=80",
                    business,
                    mainBranch,
                    "Floor 1 - Shelf 8D"
            ));

            // Seed Members
            Member m1 = memberService.saveMember(new Member("Alice Johnson", "alice.johnson@university.edu", "+1 (555) 234-5678", "STUDENT"));
            Member m2 = memberService.saveMember(new Member("Dr. Robert Smith", "r.smith@university.edu", "+1 (555) 876-5432", "FACULTY"));
            Member m3 = memberService.saveMember(new Member("Michael Brown", "m.brown@email.com", "+1 (555) 345-6789", "REGULAR"));
            Member m4 = memberService.saveMember(new Member("Sophia Garcia", "sophia.g@university.edu", "+1 (555) 901-2345", "STUDENT"));

            // Seed Borrow Records
            borrowService.issueBook(book1.getId(), m1.getId(), 14);

            BorrowRecord overdueLoan = new BorrowRecord(book5, m3, LocalDate.now().minusDays(20), 14);
            overdueLoan.setDueDate(LocalDate.now().minusDays(6));
            overdueLoan.setStatus(BorrowRecord.LoanStatus.OVERDUE);
            overdueLoan.setFineAmount(overdueLoan.calculateFine());
            overdueLoan = borrowRecordRepository.save(overdueLoan);

            borrowService.issueBook(book2.getId(), m2.getId(), 14);

            // Seed Reviews
            reviewService.addReview(book1.getId(), m1.getId(), 5, "An absolute masterpiece for softcraftsmanship!");
            reviewService.addReview(book1.getId(), m2.getId(), 5, "Essential reading for all software engineering students.");
            reviewService.addReview(book2.getId(), m2.getId(), 5, "The gold standard for modern distributed system design.");

            // Seed Reservation Holds
            reservationService.reserveBook(book5.getId(), m4.getId());

            // Seed Fine Payment
            finePaymentService.recordPayment(overdueLoan.getId(), new BigDecimal("3.00"), "CASH", "TXN-894721");

            // Log Initial Audit Event
            auditService.logAction("SYSTEM_INIT", "Enterprise Library System initialized with demo catalog, members, and branches.", "System");
        }
    }
}
