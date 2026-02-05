package com.fstm.fstcenter.application.dto.view;

import java.io.Serializable;

/**
 * View DTO for displaying dashboard statistics.
 */
public class DashboardViewDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private final long totalBooks;
    private final long totalCopies;
    private final long availableCopies;
    private final long totalMembers;
    private final long activeLoans;
    private final long overdueLoans;
    private final long pendingReservations;

    public DashboardViewDTO(long totalBooks, long totalCopies, long availableCopies,
                            long totalMembers, long activeLoans, long overdueLoans,
                            long pendingReservations) {
        this.totalBooks = totalBooks;
        this.totalCopies = totalCopies;
        this.availableCopies = availableCopies;
        this.totalMembers = totalMembers;
        this.activeLoans = activeLoans;
        this.overdueLoans = overdueLoans;
        this.pendingReservations = pendingReservations;
    }

    public long getTotalBooks() {
        return totalBooks;
    }

    public long getTotalCopies() {
        return totalCopies;
    }

    public long getAvailableCopies() {
        return availableCopies;
    }

    public long getTotalMembers() {
        return totalMembers;
    }

    public long getActiveLoans() {
        return activeLoans;
    }

    public long getOverdueLoans() {
        return overdueLoans;
    }

    public long getPendingReservations() {
        return pendingReservations;
    }

    public double getAvailabilityRate() {
        if (totalCopies == 0) return 100.0;
        return (availableCopies * 100.0) / totalCopies;
    }

    @Override
    public String toString() {
        return String.format("DashboardViewDTO[books=%d, copies=%d/%d, members=%d, activeLoans=%d, overdue=%d]",
                totalBooks, availableCopies, totalCopies, totalMembers, activeLoans, overdueLoans);
    }
}
