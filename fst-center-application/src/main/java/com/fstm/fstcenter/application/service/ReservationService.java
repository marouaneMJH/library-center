package com.fstm.fstcenter.application.service;

import com.fstm.fstcenter.application.dto.command.ReservationRequestDTO;
import com.fstm.fstcenter.application.dto.filter.ReservationFilterDTO;
import com.fstm.fstcenter.application.dto.view.ReservationViewDTO;
import com.fstm.fstcenter.application.mapper.ReservationMapper;
import com.fstm.fstcenter.application.repository.BookCopyRepository;
import com.fstm.fstcenter.application.repository.BookRepository;
import com.fstm.fstcenter.application.repository.MemberRepository;
import com.fstm.fstcenter.application.repository.ReservationRepository;
import com.fstm.fstcenter.domain.model.Book;
import com.fstm.fstcenter.domain.model.Member;
import com.fstm.fstcenter.domain.model.Reservation;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import com.fstm.fstcenter.application.transaction.Transactional;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Application service for reservation management.
 * Handles book reservations when no copies are available.
 */
@ApplicationScoped
public class ReservationService {

    private final BookRepository bookRepository;
    private final BookCopyRepository bookCopyRepository;
    private final MemberRepository memberRepository;
    private final ReservationRepository reservationRepository;
    private final ReservationMapper reservationMapper;

    protected ReservationService() {
        // CDI proxy constructor
        this.bookRepository = null;
        this.bookCopyRepository = null;
        this.memberRepository = null;
        this.reservationRepository = null;
        this.reservationMapper = null;
    }

    @Inject
    public ReservationService(BookRepository bookRepository,
                              BookCopyRepository bookCopyRepository,
                              MemberRepository memberRepository,
                              ReservationRepository reservationRepository,
                              ReservationMapper reservationMapper) {
        this.bookRepository = bookRepository;
        this.bookCopyRepository = bookCopyRepository;
        this.memberRepository = memberRepository;
        this.reservationRepository = reservationRepository;
        this.reservationMapper = reservationMapper;
    }

    /**
     * Create a reservation for a book.
     * Only allowed when no copies are available.
     * 
     * @param dto The reservation request
     * @return The created reservation view
     * @throws IllegalArgumentException if member or book not found
     * @throws IllegalStateException if copies are available or member already has a reservation
     */
    @Transactional
    public ReservationViewDTO createReservation(@Valid @NotNull ReservationRequestDTO dto) {
        Member member = memberRepository.findById(dto.getMemberId())
                .orElseThrow(() -> new IllegalArgumentException("Member not found: " + dto.getMemberId()));

        Book book = bookRepository.findById(dto.getBookId())
                .orElseThrow(() -> new IllegalArgumentException("Book not found: " + dto.getBookId()));

        // Check if copies are available
        int availableCopies = bookCopyRepository.countAvailableByBook(book.getId());
        if (availableCopies > 0) {
            throw new IllegalStateException("Cannot reserve a book with available copies. Please borrow directly.");
        }

        // Check if member already has a pending reservation for this book
        if (reservationRepository.existsPendingByMemberAndBook(member, book)) {
            throw new IllegalStateException("Member already has a pending reservation for this book");
        }

        Reservation reservation = new Reservation(member, book);
        reservationRepository.save(reservation);

        int position = reservationRepository.getQueuePosition(reservation);
        return reservationMapper.toViewDTO(reservation, position);
    }

    /**
     * Find a reservation by ID.
     * 
     * @param id The reservation ID
     * @return The reservation view
     * @throws IllegalArgumentException if reservation not found
     */
    public ReservationViewDTO findById(@NotNull UUID id) {
        Reservation reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Reservation not found: " + id));
        int position = reservationRepository.getQueuePosition(reservation);
        return reservationMapper.toViewDTO(reservation, position);
    }

    /**
     * Find reservations for a member.
     * 
     * @param memberId The member ID
     * @return List of reservation views
     */
    public List<ReservationViewDTO> findByMember(@NotNull UUID memberId) {
        Member member = memberRepository.findById(memberId)
                .orElseThrow(() -> new IllegalArgumentException("Member not found: " + memberId));

        return reservationRepository.findByMember(member).stream()
                .map(r -> reservationMapper.toViewDTO(r, reservationRepository.getQueuePosition(r)))
                .collect(Collectors.toList());
    }

    /**
     * Find active reservations for a member.
     * 
     * @param memberId The member ID
     * @return List of active reservation views
     */
    public List<ReservationViewDTO> findActiveByMember(@NotNull UUID memberId) {
        Member member = memberRepository.findById(memberId)
                .orElseThrow(() -> new IllegalArgumentException("Member not found: " + memberId));

        return reservationRepository.findActiveByMember(member).stream()
                .map(r -> reservationMapper.toViewDTO(r, reservationRepository.getQueuePosition(r)))
                .collect(Collectors.toList());
    }

    /**
     * Find pending reservations for a book.
     * 
     * @param bookId The book ID
     * @return List of pending reservation views
     */
    public List<ReservationViewDTO> findPendingByBook(@NotNull UUID bookId) {
        Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> new IllegalArgumentException("Book not found: " + bookId));

        return reservationRepository.findPendingByBook(book).stream()
                .map(r -> reservationMapper.toViewDTO(r, reservationRepository.getQueuePosition(r)))
                .collect(Collectors.toList());
    }

    /**
     * Search reservations using filter criteria.
     * 
     * @param filter The filter criteria
     * @return List of matching reservation views
     */
    public List<ReservationViewDTO> search(@NotNull ReservationFilterDTO filter) {
        return reservationRepository.search(filter).stream()
                .map(r -> reservationMapper.toViewDTO(r, reservationRepository.getQueuePosition(r)))
                .collect(Collectors.toList());
    }

    /**
     * Cancel a reservation.
     * 
     * @param reservationId The reservation ID
     * @throws IllegalArgumentException if reservation not found
     * @throws IllegalStateException if reservation cannot be cancelled
     */
    @Transactional
    public void cancelReservation(@NotNull UUID reservationId) {
        Reservation reservation = reservationRepository.findById(reservationId)
                .orElseThrow(() -> new IllegalArgumentException("Reservation not found: " + reservationId));

        reservation.cancel();
        reservationRepository.save(reservation);
    }

    /**
     * Activate next reservation when a book is returned.
     * Called by LoanService when a book is returned.
     * 
     * @param book The returned book
     * @return The activated reservation if any
     */
    @Transactional
    public Optional<ReservationViewDTO> activateNextReservation(@NotNull Book book) {
        Optional<Reservation> nextReservation = reservationRepository.findNextPendingByBook(book);

        if (nextReservation.isPresent()) {
            Reservation reservation = nextReservation.get();
            reservation.markAsReady();
            reservationRepository.save(reservation);
            return Optional.of(reservationMapper.toViewDTO(reservation, 1));
        }

        return Optional.empty();
    }

    /**
     * Fulfill a ready reservation.
     * 
     * @param reservationId The reservation ID
     * @throws IllegalArgumentException if reservation not found
     * @throws IllegalStateException if reservation is not ready
     */
    @Transactional
    public void fulfillReservation(@NotNull UUID reservationId) {
        Reservation reservation = reservationRepository.findById(reservationId)
                .orElseThrow(() -> new IllegalArgumentException("Reservation not found: " + reservationId));

        reservation.markAsFulfilled();
        reservationRepository.save(reservation);
    }

    /**
     * Expire old ready reservations.
     * Called periodically to clean up expired reservations.
     */
    @Transactional
    public void expireOldReservations() {
        ReservationFilterDTO filter = ReservationFilterDTO.readyOnly();
        List<Reservation> readyReservations = reservationRepository.search(filter);

        for (Reservation reservation : readyReservations) {
            if (reservation.isExpired()) {
                reservation.expire();
                reservationRepository.save(reservation);
            }
        }
    }

    /**
     * Count pending reservations.
     */
    public long countPending() {
        return reservationRepository.countPending();
    }
}
