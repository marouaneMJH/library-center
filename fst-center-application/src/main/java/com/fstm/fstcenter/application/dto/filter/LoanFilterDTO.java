package com.fstm.fstcenter.application.dto.filter;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.UUID;

/**
 * Filter DTO for searching and filtering loans.
 * All filters are optional and combined with AND logic.
 */
public class LoanFilterDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * Loan status filter.
     */
    public enum LoanStatus {
        ALL,
        ACTIVE,
        OVERDUE,
        RETURNED
    }

    private UUID memberId;
    private String memberName;
    private UUID bookId;
    private String bookTitle;
    private LoanStatus status = LoanStatus.ALL;
    private LocalDate loanDateFrom;
    private LocalDate loanDateTo;
    private LocalDate dueDateFrom;
    private LocalDate dueDateTo;
    private int page = 0;
    private int pageSize = 20;

    private String keyword;



    public LoanFilterDTO() {
    }

    public static LoanFilterDTO empty() {
        return new LoanFilterDTO();
    }

    public static LoanFilterDTO activeOnly() {
        LoanFilterDTO filter = new LoanFilterDTO();
        filter.setStatus(LoanStatus.ACTIVE);
        return filter;
    }

    public static LoanFilterDTO overdueOnly() {
        LoanFilterDTO filter = new LoanFilterDTO();
        filter.setStatus(LoanStatus.OVERDUE);
        return filter;
    }

    public static LoanFilterDTO returnedOnly() {
        LoanFilterDTO filter = new LoanFilterDTO();
        filter.setStatus(LoanStatus.RETURNED);
        return filter;
    }

    public static LoanFilterDTO byMember(UUID memberId) {
        LoanFilterDTO filter = new LoanFilterDTO();
        filter.setMemberId(memberId);
        return filter;
    }

    public static LoanFilterDTO byBook(UUID bookId) {
        LoanFilterDTO filter = new LoanFilterDTO();
        filter.setBookId(bookId);
        return filter;
    }

    public static LoanFilterDTO activeLoansByMember(UUID memberId) {
        LoanFilterDTO filter = new LoanFilterDTO();
        filter.setMemberId(memberId);
        filter.setStatus(LoanStatus.ACTIVE);
        return filter;
    }

    public boolean isEmpty() {
        return memberId == null && isBlank(memberName) 
                && bookId == null && isBlank(bookTitle)
                && status == LoanStatus.ALL
                && loanDateFrom == null && loanDateTo == null
                && dueDateFrom == null && dueDateTo == null
                && isBlank(bookTitle);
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

    public LoanStatus getStatus() {
        return status;
    }

    public void setStatus(LoanStatus status) {
        this.status = status != null ? status : LoanStatus.ALL;
    }

    public LocalDate getLoanDateFrom() {
        return loanDateFrom;
    }

    public String getKeyword()
    {
        return keyword;
    }

    public void setLoanDateFrom(LocalDate loanDateFrom) {
        this.loanDateFrom = loanDateFrom;
    }

    public LocalDate getLoanDateTo() {
        return loanDateTo;
    }

    public void setLoanDateTo(LocalDate loanDateTo) {
        this.loanDateTo = loanDateTo;
    }

    public LocalDate getDueDateFrom() {
        return dueDateFrom;
    }

    public void setDueDateFrom(LocalDate dueDateFrom) {
        this.dueDateFrom = dueDateFrom;
    }

    public LocalDate getDueDateTo() {
        return dueDateTo;
    }

    public void setDueDateTo(LocalDate dueDateTo) {
        this.dueDateTo = dueDateTo;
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


    public void setKeyword(String keyword) {
        this.keyword = keyword;
    }
    
    public void reset() {
        this.memberId = null;
        this.memberName = null;
        this.bookId = null;
        this.bookTitle = null;
        this.status = LoanStatus.ALL;
        this.loanDateFrom = null;
        this.loanDateTo = null;
        this.dueDateFrom = null;
        this.dueDateTo = null;
        this.page = 0;
    }

    @Override
    public String toString() {
        return String.format("LoanFilterDTO[memberId=%s, bookId=%s, status=%s, page=%d]",
                memberId, bookId, status, page);
    }
}
