package com.fstm.fstcenter.web.bean;

import com.fstm.fstcenter.application.dto.filter.ReservationFilterDTO;
import com.fstm.fstcenter.application.dto.view.ReservationViewDTO;
import com.fstm.fstcenter.application.service.ReservationService;

import jakarta.annotation.PostConstruct;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
    import jakarta.faces.event.AjaxBehaviorEvent;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * View-scoped backing bean for reservation management.
 */
@Named
@ViewScoped
public class ReservationBean implements Serializable {

    private static final long serialVersionUID = 1L;

    private static final int PAGE_SIZE = 10;

    @Inject
    private ReservationService reservationService;

    // Filter state
    private ReservationFilterDTO.ReservationStatus statusFilter = ReservationFilterDTO.ReservationStatus.ALL;
    private String memberNameFilter;
    private String bookTitleFilter;
    private int currentPage = 0;
    private long totalCount;

    // Reservation list
    private List<ReservationViewDTO> reservations = new ArrayList<>();

    @PostConstruct
    public void init() {
        search();
    }

    /**
     * Search reservations with current filter criteria.
     */
    public void search() {
        ReservationFilterDTO filter = buildFilter();
        reservations = reservationService.search(filter);
        // Count will use the same filter but get total count
        totalCount = reservations.size(); // Simplified for now
    }

    /**
     * Search reservations (Ajax listener version).
     */
    public void search(AjaxBehaviorEvent event) {
        search();
    }

    /**
     * Reset filters and search.
     */
    public void resetFilters() {
        statusFilter = ReservationFilterDTO.ReservationStatus.ALL;
        memberNameFilter = null;
        bookTitleFilter = null;
        currentPage = 0;
        search();
    }

    /**
     * Filter by pending status.
     */
    public void showPending() {
        statusFilter = ReservationFilterDTO.ReservationStatus.PENDING;
        currentPage = 0;
        search();
    }

    /**
     * Filter by ready status.
     */
    public void showReady() {
        statusFilter = ReservationFilterDTO.ReservationStatus.READY;
        currentPage = 0;
        search();
    }

    /**
     * Go to next page.
     */
    public void nextPage() {
        if (hasNextPage()) {
            currentPage++;
            search();
        }
    }

    /**
     * Go to previous page.
     */
    public void previousPage() {
        if (hasPreviousPage()) {
            currentPage--;
            search();
        }
    }

    public boolean hasNextPage() {
        return (currentPage + 1) * PAGE_SIZE < totalCount;
    }

    public boolean hasPreviousPage() {
        return currentPage > 0;
    }

    /**
     * Cancel a reservation.
     */
    public void cancelReservation(UUID reservationId) {
        try {
            reservationService.cancelReservation(reservationId);
            search();
            addMessage(FacesMessage.SEVERITY_INFO, "Success", "Reservation cancelled.");
        } catch (IllegalStateException e) {
            // Cannot cancel - e.g., already fulfilled
            addMessage(FacesMessage.SEVERITY_WARN, "Cannot Cancel", e.getMessage());
        } catch (IllegalArgumentException e) {
            addMessage(FacesMessage.SEVERITY_ERROR, "Error", e.getMessage());
        }
    }

    /**
     * Get CSS class for status badge.
     */
    public String getStatusBadgeClass(ReservationViewDTO reservation) {
        if (reservation.getStatus() == null) {
            return "badge-secondary";
        }
        String status = reservation.getStatus();
        if ("PENDING".equals(status)) {
            return "badge-info";
        } else if ("READY".equals(status)) {
            return "badge-success";
        } else if ("FULFILLED".equals(status)) {
            return "badge-primary";
        } else if ("CANCELLED".equals(status)) {
            return "badge-secondary";
        } else if ("EXPIRED".equals(status)) {
            return "badge-danger";
        }
        return "badge-secondary";
    }

    /**
     * Get formatted page info.
     */
    public String getPageInfo() {
        int start = currentPage * PAGE_SIZE + 1;
        int end = Math.min((currentPage + 1) * PAGE_SIZE, (int) totalCount);
        return String.format("Showing %d-%d of %d", start, end, totalCount);
    }

    private ReservationFilterDTO buildFilter() {
        ReservationFilterDTO filter = new ReservationFilterDTO();
        filter.setStatus(statusFilter);
        filter.setMemberName(memberNameFilter);
        filter.setBookTitle(bookTitleFilter);
        filter.setPage(currentPage);
        filter.setPageSize(PAGE_SIZE);
        return filter;
    }

    private void addMessage(FacesMessage.Severity severity, String summary, String detail) {
        FacesContext.getCurrentInstance().addMessage(null, 
                new FacesMessage(severity, summary, detail));
    }

    // Getters and Setters

    public ReservationFilterDTO.ReservationStatus getStatusFilter() {
        return statusFilter;
    }

    public void setStatusFilter(ReservationFilterDTO.ReservationStatus statusFilter) {
        this.statusFilter = statusFilter;
    }

    public String getMemberNameFilter() {
        return memberNameFilter;
    }

    public void setMemberNameFilter(String memberNameFilter) {
        this.memberNameFilter = memberNameFilter;
    }

    public String getBookTitleFilter() {
        return bookTitleFilter;
    }

    public void setBookTitleFilter(String bookTitleFilter) {
        this.bookTitleFilter = bookTitleFilter;
    }

    public List<ReservationViewDTO> getReservations() {
        return reservations;
    }

    public long getTotalCount() {
        return totalCount;
    }

    public int getCurrentPage() {
        return currentPage;
    }
}
