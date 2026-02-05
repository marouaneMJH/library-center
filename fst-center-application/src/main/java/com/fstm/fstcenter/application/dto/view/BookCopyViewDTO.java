package com.fstm.fstcenter.application.dto.view;

import java.io.Serializable;
import java.util.UUID;

/**
 * View DTO for displaying a single book copy in the UI.
 */
public class BookCopyViewDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private final UUID id;
    private final UUID bookId;
    private final String bookTitle;
    private final String bookIsbn;
    private final String status;
    private final boolean available;

    public BookCopyViewDTO(UUID id, UUID bookId, String bookTitle, String bookIsbn, String status, boolean available) {
        this.id = id;
        this.bookId = bookId;
        this.bookTitle = bookTitle;
        this.bookIsbn = bookIsbn;
        this.status = status;
        this.available = available;
    }

    public UUID getId() {
        return id;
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

    public String getStatus() {
        return status;
    }

    public boolean isAvailable() {
        return available;
    }

    @Override
    public String toString() {
        return String.format("BookCopyViewDTO[id=%s, bookId=%s, status=%s]", id, bookId, status);
    }
}
