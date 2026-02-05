package com.fstm.fstcenter.application.dto.view;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * View DTO for displaying reservation information in the UI.
 */
public class ReservationViewDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private final UUID id;
    private final UUID memberId;
    private final String memberName;
    private final String memberLegalNumber;
    private final UUID bookId;
    private final String bookTitle;
    private final String bookIsbn;
    private final LocalDateTime reservationDate;
    private final String status;
    private final int queuePosition;

    public ReservationViewDTO(UUID id, UUID memberId, String memberName, String memberLegalNumber,
                              UUID bookId, String bookTitle, String bookIsbn,
                              LocalDateTime reservationDate, String status, int queuePosition) {
        this.id = id;
        this.memberId = memberId;
        this.memberName = memberName;
        this.memberLegalNumber = memberLegalNumber;
        this.bookId = bookId;
        this.bookTitle = bookTitle;
        this.bookIsbn = bookIsbn;
        this.reservationDate = reservationDate;
        this.status = status;
        this.queuePosition = queuePosition;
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

    public UUID getBookId() {
        return bookId;
    }

    public String getBookTitle() {
        return bookTitle;
    }

    public String getBookIsbn() {
        return bookIsbn;
    }

    public LocalDateTime getReservationDate() {
        return reservationDate;
    }

    public String getStatus() {
        return status;
    }

    public int getQueuePosition() {
        return queuePosition;
    }

    public boolean isPending() {
        return "PENDING".equals(status);
    }

    public boolean isReady() {
        return "READY".equals(status);
    }

    @Override
    public String toString() {
        return String.format("ReservationViewDTO[id=%s, member=%s, book=%s, status=%s, position=%d]",
                id, memberName, bookTitle, status, queuePosition);
    }
}
