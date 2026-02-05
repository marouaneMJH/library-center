package com.fstm.fstcenter.application.dto.command;

import jakarta.validation.constraints.NotNull;

import java.io.Serializable;
import java.util.UUID;

/**
 * Command DTO for borrowing a book.
 * The system will find an available copy automatically.
 */
public class BorrowBookDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    @NotNull(message = "Member ID is required")
    private UUID memberId;

    @NotNull(message = "Book ID is required")
    private UUID bookId;

    public BorrowBookDTO() {
    }

    public BorrowBookDTO(UUID memberId, UUID bookId) {
        this.memberId = memberId;
        this.bookId = bookId;
    }

    public UUID getMemberId() {
        return memberId;
    }

    public void setMemberId(UUID memberId) {
        this.memberId = memberId;
    }

    public UUID getBookId() {
        return bookId;
    }

    public void setBookId(UUID bookId) {
        this.bookId = bookId;
    }
}
