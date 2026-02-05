package com.fstm.fstcenter.application.dto.filter;

import java.io.Serializable;

/**
 * Filter DTO for searching and filtering books.
 * All filters are optional and combined with AND logic.
 * Text filters are case-insensitive partial matches.
 */
public class BookFilterDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private String title;
    private String author;
    private String isbn;
    private Boolean available;
    private int page = 0;
    private int pageSize = 20;

    public BookFilterDTO() {
    }

    public static BookFilterDTO empty() {
        return new BookFilterDTO();
    }

    public static BookFilterDTO byTitle(String title) {
        BookFilterDTO filter = new BookFilterDTO();
        filter.setTitle(title);
        return filter;
    }

    public static BookFilterDTO byAuthor(String author) {
        BookFilterDTO filter = new BookFilterDTO();
        filter.setAuthor(author);
        return filter;
    }

    public static BookFilterDTO byIsbn(String isbn) {
        BookFilterDTO filter = new BookFilterDTO();
        filter.setIsbn(isbn);
        return filter;
    }

    public static BookFilterDTO availableOnly() {
        BookFilterDTO filter = new BookFilterDTO();
        filter.setAvailable(true);
        return filter;
    }

    public boolean isEmpty() {
        return isBlank(title) && isBlank(author) && isBlank(isbn) && available == null;
    }

    private boolean isBlank(String s) {
        return s == null || s.trim().isEmpty();
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getAuthor() {
        return author;
    }

    public void setAuthor(String author) {
        this.author = author;
    }

    public String getIsbn() {
        return isbn;
    }

    public void setIsbn(String isbn) {
        this.isbn = isbn;
    }

    public Boolean getAvailable() {
        return available;
    }

    public void setAvailable(Boolean available) {
        this.available = available;
    }

    public int getPage() {
        return page;
    }

    public void setPage(int page) {
        this.page = Math.max(0, page);
    }

    public int getPageSize() {
        return pageSize;
    }

    public void setPageSize(int pageSize) {
        this.pageSize = Math.min(100, Math.max(1, pageSize));
    }

    public int getOffset() {
        return page * pageSize;
    }

    public void reset() {
        this.title = null;
        this.author = null;
        this.isbn = null;
        this.available = null;
        this.page = 0;
    }

    @Override
    public String toString() {
        return String.format("BookFilterDTO[title=%s, author=%s, isbn=%s, available=%s, page=%d]",
                title, author, isbn, available, page);
    }
}
