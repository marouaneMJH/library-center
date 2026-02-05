package com.fstm.fstcenter.domain.model;

import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;

/**
 * Reservation entity representing a member's request to borrow a book
 * when no copies are available.
 */
@Entity
@Table(name = "reservations",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_reservation_member_book_pending",
                columnNames = {"member_id", "book_id", "status"}
        ))
public class Reservation {

    @Id
    @Column(nullable = false, updatable = false)
    private UUID id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "member_id", nullable = false)
    private Member member;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "book_id", nullable = false)
    private Book book;

    @Column(nullable = false)
    private LocalDateTime reservationDate;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private Status status;

    @Column
    private LocalDateTime readyDate;

    @Column
    private LocalDateTime expirationDate;

    @Column
    private LocalDateTime fulfilledDate;

    protected Reservation() {
        // JPA only
    }

    public Reservation(Member member, Book book) {
        this.id = UUID.randomUUID();
        this.member = member;
        this.book = book;
        this.reservationDate = LocalDateTime.now();
        this.status = Status.PENDING;
    }

    public UUID getId() {
        return id;
    }

    public Member getMember() {
        return member;
    }

    public Book getBook() {
        return book;
    }

    public LocalDateTime getReservationDate() {
        return reservationDate;
    }

    public Status getStatus() {
        return status;
    }

    public LocalDateTime getReadyDate() {
        return readyDate;
    }

    public LocalDateTime getExpirationDate() {
        return expirationDate;
    }

    public LocalDateTime getFulfilledDate() {
        return fulfilledDate;
    }

    public boolean isPending() {
        return status == Status.PENDING;
    }

    public boolean isReady() {
        return status == Status.READY;
    }

    public boolean isActive() {
        return status == Status.PENDING || status == Status.READY;
    }

    public boolean isExpired() {
        return status == Status.READY 
                && expirationDate != null 
                && LocalDateTime.now().isAfter(expirationDate);
    }

    /**
     * Mark reservation as ready for pickup.
     * Sets expiration to 2 days from now.
     */
    public void markAsReady() {
        if (status != Status.PENDING) {
            throw new IllegalStateException("Only pending reservations can be marked as ready");
        }
        this.status = Status.READY;
        this.readyDate = LocalDateTime.now();
        this.expirationDate = this.readyDate.plusDays(2);
    }

    /**
     * Mark reservation as fulfilled (book borrowed).
     */
    public void markAsFulfilled() {
        if (status != Status.READY) {
            throw new IllegalStateException("Only ready reservations can be fulfilled");
        }
        this.status = Status.FULFILLED;
        this.fulfilledDate = LocalDateTime.now();
    }

    /**
     * Cancel the reservation.
     */
    public void cancel() {
        if (!isActive()) {
            throw new IllegalStateException("Only active reservations can be cancelled");
        }
        this.status = Status.CANCELLED;
    }

    /**
     * Mark reservation as expired.
     */
    public void expire() {
        if (status != Status.READY) {
            throw new IllegalStateException("Only ready reservations can expire");
        }
        this.status = Status.EXPIRED;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Reservation)) return false;
        Reservation that = (Reservation) o;
        return id != null && id.equals(that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }

    public enum Status {
        PENDING,
        READY,
        FULFILLED,
        CANCELLED,
        EXPIRED
    }
}
