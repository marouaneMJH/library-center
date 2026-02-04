package com.fstm.fstcenter.domain.model;

import jakarta.persistence.*;

import java.time.LocalDate;
import java.util.Objects;
import java.util.UUID;

@Entity
@Table(name = "loans")
public class Loan {

    @Id
    @Column(nullable = false, updatable = false)
    private UUID id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "member_id", nullable = false)
    private Member member;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "book_copy_id", nullable = false, unique = true)
    private BookCopy bookCopy;

    @Column(nullable = false)
    private LocalDate loanDate;

    @Column(nullable = false)
    private LocalDate dueDate;

    @Column
    private LocalDate returnDate;

    protected Loan() {
        // JPA only
    }

    public Loan(Member member, BookCopy bookCopy) {
        if (!bookCopy.isAvailable()) {
            throw new IllegalStateException("Book copy is not available");
        }

        this.id = UUID.randomUUID();
        this.member = member;
        this.bookCopy = bookCopy;
        this.loanDate = LocalDate.now();
        this.dueDate = loanDate.plusDays(7);
        this.returnDate = null;

        bookCopy.markAsLoaned();
    }

    public UUID getId() {
        return id;
    }

    public Member getMember() {
        return member;
    }

    public BookCopy getBookCopy() {
        return bookCopy;
    }

    public LocalDate getLoanDate() {
        return loanDate;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public LocalDate getReturnDate() {
        return returnDate;
    }

    public boolean isActive() {
        return returnDate == null;
    }

    public boolean isOverdue() {
        return isActive() && LocalDate.now().isAfter(dueDate);
    }

    public void returnBook() {
        if (!isActive()) {
            throw new IllegalStateException("Loan already returned");
        }
        this.returnDate = LocalDate.now();
        this.bookCopy.markAsReturned();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Loan)) return false;
        Loan loan = (Loan) o;
        return id != null && id.equals(loan.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }
}
