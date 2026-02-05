package com.fstm.fstcenter.application.dto.view;

import java.io.Serializable;
import java.util.UUID;

/**
 * View DTO for displaying member information in the UI.
 */
public class MemberViewDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private final UUID id;
    private final String fullName;
    private final String legalNumber;
    private final int activeLoansCount;
    private final int overdueLoansCount;

    public MemberViewDTO(UUID id, String fullName, String legalNumber, int activeLoansCount, int overdueLoansCount) {
        this.id = id;
        this.fullName = fullName;
        this.legalNumber = legalNumber;
        this.activeLoansCount = activeLoansCount;
        this.overdueLoansCount = overdueLoansCount;
    }

    public UUID getId() {
        return id;
    }

    public String getFullName() {
        return fullName;
    }

    public String getLegalNumber() {
        return legalNumber;
    }

    public int getActiveLoansCount() {
        return activeLoansCount;
    }

    public int getOverdueLoansCount() {
        return overdueLoansCount;
    }

    public boolean hasOverdueLoans() {
        return overdueLoansCount > 0;
    }

    @Override
    public String toString() {
        return String.format("MemberViewDTO[id=%s, fullName=%s, legalNumber=%s, activeLoans=%d, overdue=%d]",
                id, fullName, legalNumber, activeLoansCount, overdueLoansCount);
    }
}
