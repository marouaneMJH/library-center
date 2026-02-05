package com.fstm.fstcenter.application.dto.filter;

import java.io.Serializable;

/**
 * Filter DTO for searching and filtering members.
 * All filters are optional and combined with AND logic.
 * Text filters are case-insensitive partial matches.
 */
public class MemberFilterDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private String fullName;
    private String legalNumber;
    private Boolean hasActiveLoans;
    private Boolean hasOverdueLoans;
    private int page = 0;
    private int pageSize = 20;

    public MemberFilterDTO() {
    }

    public static MemberFilterDTO empty() {
        return new MemberFilterDTO();
    }

    public static MemberFilterDTO byName(String fullName) {
        MemberFilterDTO filter = new MemberFilterDTO();
        filter.setFullName(fullName);
        return filter;
    }

    public static MemberFilterDTO byLegalNumber(String legalNumber) {
        MemberFilterDTO filter = new MemberFilterDTO();
        filter.setLegalNumber(legalNumber);
        return filter;
    }

    public static MemberFilterDTO withActiveLoans() {
        MemberFilterDTO filter = new MemberFilterDTO();
        filter.setHasActiveLoans(true);
        return filter;
    }

    public static MemberFilterDTO withOverdueLoans() {
        MemberFilterDTO filter = new MemberFilterDTO();
        filter.setHasOverdueLoans(true);
        return filter;
    }

    public boolean isEmpty() {
        return isBlank(fullName) && isBlank(legalNumber) 
                && hasActiveLoans == null && hasOverdueLoans == null;
    }

    private boolean isBlank(String s) {
        return s == null || s.trim().isEmpty();
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getLegalNumber() {
        return legalNumber;
    }

    public void setLegalNumber(String legalNumber) {
        this.legalNumber = legalNumber;
    }

    public Boolean getHasActiveLoans() {
        return hasActiveLoans;
    }

    public void setHasActiveLoans(Boolean hasActiveLoans) {
        this.hasActiveLoans = hasActiveLoans;
    }

    public Boolean getHasOverdueLoans() {
        return hasOverdueLoans;
    }

    public void setHasOverdueLoans(Boolean hasOverdueLoans) {
        this.hasOverdueLoans = hasOverdueLoans;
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
        this.fullName = null;
        this.legalNumber = null;
        this.hasActiveLoans = null;
        this.hasOverdueLoans = null;
        this.page = 0;
    }

    @Override
    public String toString() {
        return String.format("MemberFilterDTO[fullName=%s, legalNumber=%s, activeLoans=%s, overdue=%s, page=%d]",
                fullName, legalNumber, hasActiveLoans, hasOverdueLoans, page);
    }
}
