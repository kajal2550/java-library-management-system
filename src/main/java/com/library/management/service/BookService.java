package com.library.management.service;

import com.library.management.model.Book;
import com.library.management.repository.BookRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class BookService {

    private final BookRepository bookRepository;
    private final AuditService auditService;

    @Autowired
    public BookService(BookRepository bookRepository, AuditService auditService) {
        this.bookRepository = bookRepository;
        this.auditService = auditService;
    }

    public List<Book> getAllBooks() {
        return bookRepository.findAll();
    }

    public Optional<Book> getBookById(Long id) {
        return bookRepository.findById(id);
    }

    public Book saveBook(Book book) {
        boolean isNew = (book.getId() == null);
        if (isNew && book.getAvailableCopies() == null) {
            book.setAvailableCopies(book.getTotalCopies());
        }
        Book saved = bookRepository.save(book);

        if (isNew) {
            auditService.logAction("BOOK_ADDED", "Added new book '" + saved.getTitle() + "' (ISBN: " + saved.getIsbn() + ")", "Admin");
        } else {
            auditService.logAction("BOOK_UPDATED", "Updated book details for '" + saved.getTitle() + "'", "Admin");
        }

        return saved;
    }

    public void deleteBook(Long id) {
        Optional<Book> book = bookRepository.findById(id);
        book.ifPresent(b -> auditService.logAction("BOOK_DELETED", "Deleted book '" + b.getTitle() + "'", "Admin"));
        bookRepository.deleteById(id);
    }

    public List<Book> searchBooks(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return getAllBooks();
        }
        return bookRepository.searchBooks(keyword.trim());
    }

    public List<Book> getBooksByCategory(Long categoryId) {
        return bookRepository.findByCategoryId(categoryId);
    }

    public long getTotalBooksCount() {
        return bookRepository.count();
    }

    public long getAvailableBooksCount() {
        return bookRepository.countAvailableBooks();
    }
}
