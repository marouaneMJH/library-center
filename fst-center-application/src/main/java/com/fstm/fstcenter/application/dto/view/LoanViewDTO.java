package com.fstm.fstcenter.application.dto.view;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.UUID;

/**
 * View DTO for displaying loan information in the UI.
 */
public class LoanViewDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private final UUID id;
    private final UUID memberId;
    private final String memberName;
    private final String memberLegalNumber;
    private final UUID bookCopyId;
    private final UUID bookId;
    private final String bookTitle;
    private final String bookIsbn;
    private final LocalDate loanDate;
    private final LocalDate dueDate;
    private final LocalDate returnDate;
    private final boolean active;
    private final boolean overdue;
    private final int daysOverdue;

    public LoanViewDTO(UUID id, UUID memberId, String memberName, String memberLegalNumber,
                       UUID bookCopyId, UUID bookId, String bookTitle, String bookIsbn,
                       LocalDate loanDate, LocalDate dueDate, LocalDate returnDate,
                       boolean active, boolean overdue, int daysOverdue) {
        this.id = id;
        this.memberId = memberId;
        this.memberName = memberName;
        this.memberLegalNumber = memberLegalNumber;
        this.bookCopyId = bookCopyId;
        this.bookId = bookId;
        this.bookTitle = bookTitle;
        this.bookIsbn = bookIsbn;
        this.loanDate = loanDate;
        this.dueDate = dueDate;
        this.returnDate = returnDate;
        this.active = active;
        this.overdue = overdue;
        this.daysOverdue = daysOverdue;
    }

    public UUID getId() {
        return id;
    }

    public UUID getMemberId() {
        return memberId;
    }

    public String getMemberName() {
        return memberName;
    }

    public String getMemberLegalNumber() {
        return memberLegalNumber;
    }

    public UUID getBookCopyId() {
        return bookCopyId;
    }

    public UUID getBookId() {
        return bookId;
    }

    public String getBookTitle() {
        return bookTitle;
    }

    public String getBookIsbn() {
        return bookIsbn;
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
        return active;
    }

    public boolean isOverdue() {
        return overdue;
    }

    public int getDaysOverdue() {
        return daysOverdue;
    }

    public String getStatusLabel() {
        if (returnDate != null) {
            return "Returned";
        } else if (overdue) {
            return "Overdue (" + daysOverdue + " days)";
        } else {
            return "Active";
        }
    }

    @Override
    public String toString() {
        return String.format("LoanViewDTO[id=%s, member=%s, book=%s, status=%s]",
                id, memberName, bookTitle, getStatusLabel());
    }
}
