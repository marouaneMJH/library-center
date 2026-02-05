package com.fstm.fstcenter.application.dto.view;

import java.io.Serializable;
import java.util.UUID;

/**
 * View DTO for displaying book information in the UI.
 * Immutable representation of a book.
 */
public class BookViewDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private final UUID id;
    private final String isbn;
    private final String title;
    private final String author;
    private final int totalCopies;
    private final int availableCopies;

    public BookViewDTO(UUID id, String isbn, String title, String author, int totalCopies, int availableCopies) {
        this.id = id;
        this.isbn = isbn;
        this.title = title;
        this.author = author;
        this.totalCopies = totalCopies;
        this.availableCopies = availableCopies;
    }

    public UUID getId() {
        return id;
    }

    public String getIsbn() {
        return isbn;
    }

    public String getTitle() {
        return title;
    }

    public String getAuthor() {
        return author;
    }

    public int getTotalCopies() {
        return totalCopies;
    }

    public int getAvailableCopies() {
        return availableCopies;
    }

    public boolean isAvailable() {
        return availableCopies > 0;
    }

    @Override
    public String toString() {
        return String.format("BookViewDTO[id=%s, isbn=%s, title=%s, author=%s, copies=%d/%d]",
                id, isbn, title, author, availableCopies, totalCopies);
    }
}
