package com.library.management.service;

import com.library.management.model.Book;
import com.library.management.model.Member;
import com.library.management.model.Reservation;
import com.library.management.model.Reservation.ReservationStatus;
import com.library.management.repository.BookRepository;
import com.library.management.repository.MemberRepository;
import com.library.management.repository.ReservationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class ReservationService {

    private final ReservationRepository reservationRepository;
    private final BookRepository bookRepository;
    private final MemberRepository memberRepository;
    private final AuditService auditService;

    @Autowired
    public ReservationService(ReservationRepository reservationRepository,
                              BookRepository bookRepository,
                              MemberRepository memberRepository,
                              AuditService auditService) {
        this.reservationRepository = reservationRepository;
        this.bookRepository = bookRepository;
        this.memberRepository = memberRepository;
        this.auditService = auditService;
    }

    public List<Reservation> getAllReservations() {
        return reservationRepository.findAll();
    }

    public Reservation reserveBook(Long bookId, Long memberId) {
        Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> new IllegalArgumentException("Book not found ID: " + bookId));

        Member member = memberRepository.findById(memberId)
                .orElseThrow(() -> new IllegalArgumentException("Member not found ID: " + memberId));

        List<Reservation> pending = reservationRepository.findPendingReservationsForBook(bookId);
        int queuePosition = pending.size() + 1;

        Reservation reservation = new Reservation(book, member, queuePosition);
        Reservation saved = reservationRepository.save(reservation);

        auditService.logAction("RESERVATION_CREATED",
                "Member " + member.getFullName() + " reserved book: " + book.getTitle() + " (Queue #" + queuePosition + ")",
                member.getEmail());

        return saved;
    }

    public void processReturnForReservations(Book book) {
        // Find next pending reservation for this book
        Optional<Reservation> nextHold = reservationRepository.findFirstByBookIdAndStatusOrderByReservationDateAsc(
                book.getId(), ReservationStatus.PENDING);

        if (nextHold.isPresent()) {
            Reservation reservation = nextHold.get();
            reservation.setStatus(ReservationStatus.READY_FOR_PICKUP);
            reservation.setExpirationDate(LocalDateTime.now().plusDays(3)); // 3 days to pick up
            reservationRepository.save(reservation);

            auditService.logAction("RESERVATION_READY",
                    "Book '" + book.getTitle() + "' is now ready for pickup by member: " + reservation.getMember().getFullName(),
                    "System");
        }
    }

    public void cancelReservation(Long reservationId) {
        Reservation reservation = reservationRepository.findById(reservationId)
                .orElseThrow(() -> new IllegalArgumentException("Reservation not found ID: " + reservationId));

        reservation.setStatus(ReservationStatus.CANCELLED);
        reservationRepository.save(reservation);

        auditService.logAction("RESERVATION_CANCELLED",
                "Reservation ID " + reservationId + " cancelled for book: " + reservation.getBook().getTitle(),
                "System Admin");
    }

    public long getPendingReservationsCount() {
        return reservationRepository.countByStatus(ReservationStatus.PENDING) + reservationRepository.countByStatus(ReservationStatus.READY_FOR_PICKUP);
    }
}
