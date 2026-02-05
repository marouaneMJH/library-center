package com.fstm.fstcenter.application.dto.filter;

import java.io.Serializable;
import java.util.UUID;

/**
 * Filter DTO for searching and filtering book copies.
 * All filters are optional and combined with AND logic.
 */
public class BookCopyFilterDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * Copy status filter.
     */
    public enum CopyStatus {
        ALL,
        AVAILABLE,
        LOANED
    }

    private UUID bookId;
    private String bookTitle;
    private String bookIsbn;
    private CopyStatus status = CopyStatus.ALL;
    private int page = 0;
    private int pageSize = 20;

    public BookCopyFilterDTO() {
    }

    public static BookCopyFilterDTO empty() {
        return new BookCopyFilterDTO();
    }

    public static BookCopyFilterDTO byBook(UUID bookId) {
        BookCopyFilterDTO filter = new BookCopyFilterDTO();
        filter.setBookId(bookId);
        return filter;
    }

    public static BookCopyFilterDTO availableByBook(UUID bookId) {
        BookCopyFilterDTO filter = new BookCopyFilterDTO();
        filter.setBookId(bookId);
        filter.setStatus(CopyStatus.AVAILABLE);
        return filter;
    }

    public static BookCopyFilterDTO availableOnly() {
        BookCopyFilterDTO filter = new BookCopyFilterDTO();
        filter.setStatus(CopyStatus.AVAILABLE);
        return filter;
    }

    public static BookCopyFilterDTO loanedOnly() {
        BookCopyFilterDTO filter = new BookCopyFilterDTO();
        filter.setStatus(CopyStatus.LOANED);
        return filter;
    }

    public boolean isEmpty() {
        return bookId == null && isBlank(bookTitle) && isBlank(bookIsbn) && status == CopyStatus.ALL;
    }

    private boolean isBlank(String s) {
        return s == null || s.trim().isEmpty();
    }

    public UUID getBookId() {
        return bookId;
    }

    public void setBookId(UUID bookId) {
        this.bookId = bookId;
    }

    public String getBookTitle() {
        return bookTitle;
    }

    public void setBookTitle(String bookTitle) {
        this.bookTitle = bookTitle;
    }

    public String getBookIsbn() {
        return bookIsbn;
    }

    public void setBookIsbn(String bookIsbn) {
        this.bookIsbn = bookIsbn;
    }

    public CopyStatus getStatus() {
        return status;
    }

    public void setStatus(CopyStatus status) {
        this.status = status != null ? status : CopyStatus.ALL;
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
        this.bookId = null;
        this.bookTitle = null;
        this.bookIsbn = null;
        this.status = CopyStatus.ALL;
        this.page = 0;
    }

    @Override
    public String toString() {
        return String.format("BookCopyFilterDTO[bookId=%s, status=%s, page=%d]",
                bookId, status, page);
    }
}
