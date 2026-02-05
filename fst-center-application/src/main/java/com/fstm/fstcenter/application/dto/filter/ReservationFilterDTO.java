package com.fstm.fstcenter.application.dto.filter;

import java.io.Serializable;
import java.util.UUID;

/**
 * Filter DTO for searching and filtering reservations.
 * All filters are optional and combined with AND logic.
 */
public class ReservationFilterDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * Reservation status filter.
     */
    public enum ReservationStatus {
        ALL,
        PENDING,
        READY,
        FULFILLED,
        CANCELLED,
        EXPIRED
    }

    private UUID memberId;
    private String memberName;
    private UUID bookId;
    private String bookTitle;
    private ReservationStatus status = ReservationStatus.ALL;
    private int page = 0;
    private int pageSize = 20;

    public ReservationFilterDTO() {
    }

    public static ReservationFilterDTO empty() {
        return new ReservationFilterDTO();
    }

    public static ReservationFilterDTO pendingOnly() {
        ReservationFilterDTO filter = new ReservationFilterDTO();
        filter.setStatus(ReservationStatus.PENDING);
        return filter;
    }

    public static ReservationFilterDTO readyOnly() {
        ReservationFilterDTO filter = new ReservationFilterDTO();
        filter.setStatus(ReservationStatus.READY);
        return filter;
    }

    public static ReservationFilterDTO byMember(UUID memberId) {
        ReservationFilterDTO filter = new ReservationFilterDTO();
        filter.setMemberId(memberId);
        return filter;
    }

    public static ReservationFilterDTO byBook(UUID bookId) {
        ReservationFilterDTO filter = new ReservationFilterDTO();
        filter.setBookId(bookId);
        return filter;
    }

    public boolean isEmpty() {
        return memberId == null && isBlank(memberName)
                && bookId == null && isBlank(bookTitle)
                && status == ReservationStatus.ALL;
    }

    private boolean isBlank(String s) {
        return s == null || s.trim().isEmpty();
    }

    public UUID getMemberId() {
        return memberId;
    }

    public void setMemberId(UUID memberId) {
        this.memberId = memberId;
    }

    public String getMemberName() {
        return memberName;
    }

    public void setMemberName(String memberName) {
        this.memberName = memberName;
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

    public ReservationStatus getStatus() {
        return status;
    }

    public void setStatus(ReservationStatus status) {
        this.status = status != null ? status : ReservationStatus.ALL;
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
        this.memberId = null;
        this.memberName = null;
        this.bookId = null;
        this.bookTitle = null;
        this.status = ReservationStatus.ALL;
        this.page = 0;
    }

    @Override
    public String toString() {
        return String.format("ReservationFilterDTO[memberId=%s, bookId=%s, status=%s, page=%d]",
                memberId, bookId, status, page);
    }
}
