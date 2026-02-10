package com.fstm.fstcenter.application.repository;

import com.fstm.fstcenter.application.dto.filter.ReservationFilterDTO;
import com.fstm.fstcenter.domain.model.Book;
import com.fstm.fstcenter.domain.model.Member;
import com.fstm.fstcenter.domain.model.Reservation;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository interface for Reservation entity.
 * Defines the contract for reservation persistence operations.
 */
public interface ReservationRepository {

    /**
     * Find a reservation by unique identifier.
     */
    Optional<Reservation> findById(UUID id);

    /**
     * Find pending reservations for a specific book, ordered by date.
     */
    List<Reservation> findPendingByBook(Book book);

    /**
     * Find next pending reservation for a specific book.
     */
    Optional<Reservation> findNextPendingByBook(Book book);

    /**
     * Find reservations by member.
     */
    List<Reservation> findByMember(Member member);

    /**
     * Find active reservations by member (pending or ready).
     */
    List<Reservation> findActiveByMember(Member member);

    /**
     * Search reservations using filter criteria.
     */
    List<Reservation> search(ReservationFilterDTO filter);

    /**
     * Count reservations matching filter criteria.
     */
    long count(ReservationFilterDTO filter);

    /**
     * Count pending reservations.
     */
    long countPending();

    /**
     * Check if member already has a pending reservation for the book.
     */
    boolean existsPendingByMemberAndBook(Member member, Book book);

    /**
     * Get queue position for a reservation.
     */
    int getQueuePosition(Reservation reservation);

    /**
     * Persist a new or updated reservation.
     */
    void save(Reservation reservation);

    /**
     * Remove a reservation from persistence.
     */
    void delete(Reservation reservation);

    /**
     * Delete all reservations for a specific member.
     * Used when deleting a member to avoid foreign key constraints.
     * 
     * @param memberId The member ID
     * @return Number of reservations deleted
     */
    int deleteByMemberId(UUID memberId);

    /**
     * Delete all reservations for a specific book.
     * Used when deleting a book to avoid foreign key constraints.
     * 
     * @param bookId The book ID
     * @return Number of reservations deleted
     */
    int deleteByBookId(UUID bookId);
}
