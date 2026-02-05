package com.fstm.fstcenter.application.dto.command;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.io.Serializable;
import java.util.UUID;

/**
 * Command DTO for adding copies to a book.
 */
public class AddBookCopyDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    @NotNull(message = "Book ID is required")
    private UUID bookId;

    @NotNull(message = "Number of copies is required")
    @Min(value = 1, message = "At least one copy must be added")
    private Integer numberOfCopies;

    public AddBookCopyDTO() {
        this.numberOfCopies = 1;
    }

    public AddBookCopyDTO(UUID bookId, Integer numberOfCopies) {
        this.bookId = bookId;
        this.numberOfCopies = numberOfCopies;
    }

    public UUID getBookId() {
        return bookId;
    }

    public void setBookId(UUID bookId) {
        this.bookId = bookId;
    }

    public Integer getNumberOfCopies() {
        return numberOfCopies;
    }

    public void setNumberOfCopies(Integer numberOfCopies) {
        this.numberOfCopies = numberOfCopies;
    }
}
