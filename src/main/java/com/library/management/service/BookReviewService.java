package com.library.management.service;

import com.library.management.model.Book;
import com.library.management.model.BookReview;
import com.library.management.model.Member;
import com.library.management.repository.BookRepository;
import com.library.management.repository.BookReviewRepository;
import com.library.management.repository.MemberRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class BookReviewService {

    private final BookReviewRepository reviewRepository;
    private final BookRepository bookRepository;
    private final MemberRepository memberRepository;

    @Autowired
    public BookReviewService(BookReviewRepository reviewRepository,
                             BookRepository bookRepository,
                             MemberRepository memberRepository) {
        this.reviewRepository = reviewRepository;
        this.bookRepository = bookRepository;
        this.memberRepository = memberRepository;
    }

    public List<BookReview> getReviewsForBook(Long bookId) {
        return reviewRepository.findByBookIdOrderByCreatedAtDesc(bookId);
    }

    public BookReview addReview(Long bookId, Long memberId, Integer rating, String reviewText) {
        Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> new IllegalArgumentException("Book not found: " + bookId));
        Member member = memberRepository.findById(memberId)
                .orElseThrow(() -> new IllegalArgumentException("Member not found: " + memberId));

        BookReview review = new BookReview(book, member, rating, reviewText);
        BookReview saved = reviewRepository.save(review);

        // Recalculate average rating for book
        Double avgRating = reviewRepository.calculateAverageRatingForBook(bookId);
        List<BookReview> allReviews = reviewRepository.findByBookIdOrderByCreatedAtDesc(bookId);
        book.setAverageRating(avgRating != null ? Math.round(avgRating * 10.0) / 10.0 : 0.0);
        book.setReviewCount(allReviews.size());
        bookRepository.save(book);

        return saved;
    }
}
