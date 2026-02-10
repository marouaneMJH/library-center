package com.fstm.fstcenter.web.bean;

import com.fstm.fstcenter.application.dto.command.BorrowBookDTO;
import com.fstm.fstcenter.application.dto.command.ReturnBookDTO;
import com.fstm.fstcenter.application.dto.filter.LoanFilterDTO;
import com.fstm.fstcenter.application.dto.view.BookViewDTO;
import com.fstm.fstcenter.application.dto.view.LoanViewDTO;
import com.fstm.fstcenter.application.dto.view.MemberViewDTO;
import com.fstm.fstcenter.application.service.BookService;
import com.fstm.fstcenter.application.service.LoanService;
import com.fstm.fstcenter.application.service.MemberService;

import jakarta.annotation.PostConstruct;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * View-scoped backing bean for loan management.
 * Handles borrowing, returning, and viewing loans.
 */
@Named
@ViewScoped
public class LoanBean implements Serializable {

    private static final long serialVersionUID = 1L;

    private static final int PAGE_SIZE = 10;

    @Inject
    private LoanService loanService;

    @Inject
    private BookService bookService;

    @Inject
    private MemberService memberService;

    // Filter state
    private LoanFilterDTO.LoanStatus loanStatusFilter = LoanFilterDTO.LoanStatus.ALL;
    private String memberNameFilter;
    private String bookTitleFilter;
    private int currentPage = 0;
    private long totalCount;

    // Loan list
    private List<LoanViewDTO> loans = new ArrayList<>();

    // Borrow form state
    private UUID selectedMemberId;
    private UUID selectedBookCopyId;
    private List<MemberViewDTO> availableMembers = new ArrayList<>();
    private List<BookViewDTO> availableBooks = new ArrayList<>();

    @PostConstruct
    public void init() {
        search();
        loadFormData();
    }

    /**
     * Search loans with current filter criteria.
     */
    public void search() {
        LoanFilterDTO filter = buildFilter();
        loans = loanService.search(filter);
        totalCount = loanService.count(filter);
    }

    /**
     * Load form data (members and books for selection).
     */
    private void loadFormData() {
        availableMembers = memberService.findAll();
        availableBooks = bookService.findAll();
    }

    /**
     * Reset filters and search.
     */
    public void resetFilters() {
        loanStatusFilter = LoanFilterDTO.LoanStatus.ALL;
        memberNameFilter = null;
        bookTitleFilter = null;
        currentPage = 0;
        search();
        addMessage(FacesMessage.SEVERITY_INFO, "Filters Reset", "Showing all loans.");
    }

    /**
     * Filter to show only active loans.
     */
    public void showActiveLoans() {
        loanStatusFilter = LoanFilterDTO.LoanStatus.ACTIVE;
        currentPage = 0;
        search();
        addMessage(FacesMessage.SEVERITY_INFO, "Filter Applied", 
                "Showing " + totalCount + " active loan(s).");
    }

    /**
     * Filter to show only overdue loans.
     */
    public void showOverdueLoans() {
        loanStatusFilter = LoanFilterDTO.LoanStatus.OVERDUE;
        currentPage = 0;
        search();
        if (totalCount > 0) {
            addMessage(FacesMessage.SEVERITY_WARN, "Overdue Loans", 
                    "Found " + totalCount + " overdue loan(s) requiring attention.");
        } else {
            addMessage(FacesMessage.SEVERITY_INFO, "No Overdue Loans", 
                    "Great! No overdue loans found.");
        }
    }

    /**
     * Filter to show only returned loans.
     */
    public void showReturnedLoans() {
        loanStatusFilter = LoanFilterDTO.LoanStatus.RETURNED;
        currentPage = 0;
        search();
        addMessage(FacesMessage.SEVERITY_INFO, "Filter Applied", 
                "Showing " + totalCount + " returned loan(s).");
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
     * Borrow a book.
     */
    public void borrowBook() {
        try {
            if (selectedMemberId == null || selectedBookCopyId == null) {
                addMessage(FacesMessage.SEVERITY_WARN, "Warning", 
                        "Please select both a member and a book copy.");
                return;
            }

            BorrowBookDTO dto = new BorrowBookDTO(selectedMemberId, selectedBookCopyId);
            loanService.borrowBook(dto);
            
            clearBorrowForm();
            search();
            loadFormData();
            addMessage(FacesMessage.SEVERITY_INFO, "Success", "Book borrowed successfully.");
        } catch (IllegalStateException e) {
            // Conflict - e.g., book already borrowed, member at limit
            addMessage(FacesMessage.SEVERITY_WARN, "Cannot Borrow", e.getMessage());
        } catch (IllegalArgumentException e) {
            addMessage(FacesMessage.SEVERITY_ERROR, "Error", e.getMessage());
        }
    }

    /**
     * Return a book.
     */
    public void returnBook(UUID loanId) {
        try {
            ReturnBookDTO dto = new ReturnBookDTO(loanId);
            loanService.returnBook(dto);
            
            search();
            loadFormData();
            addMessage(FacesMessage.SEVERITY_INFO, "Success", "Book returned successfully.");
        } catch (IllegalStateException e) {
            // Conflict - e.g., already returned
            addMessage(FacesMessage.SEVERITY_WARN, "Cannot Return", e.getMessage());
        } catch (IllegalArgumentException e) {
            addMessage(FacesMessage.SEVERITY_ERROR, "Error", e.getMessage());
        }
    }

    /**
     * Get formatted page info.
     */
    public String getPageInfo() {
        int start = currentPage * PAGE_SIZE + 1;
        int end = Math.min((currentPage + 1) * PAGE_SIZE, (int) totalCount);
        return String.format("Showing %d-%d of %d", start, end, totalCount);
    }

    /**
     * Get status badge CSS class for a loan.
     */
    public String getStatusBadgeClass(LoanViewDTO loan) {
        if (loan.isOverdue()) {
            return "badge-danger";
        } else if (loan.isActive()) {
            return "badge-warning";
        } else {
            return "badge-success";
        }
    }

    /**
     * Get human-readable status for a loan.
     */
    public String getStatusLabel(LoanViewDTO loan) {
        if (loan.isOverdue()) {
            return "OVERDUE";
        } else if (loan.isActive()) {
            return "ACTIVE";
        } else {
            return "RETURNED";
        }
    }

    private LoanFilterDTO buildFilter() {
        LoanFilterDTO filter = new LoanFilterDTO();
        filter.setStatus(loanStatusFilter);
        filter.setMemberName(memberNameFilter);
        filter.setBookTitle(bookTitleFilter);
        filter.setPage(currentPage);
        filter.setPageSize(PAGE_SIZE);
        return filter;
    }

    private void clearBorrowForm() {
        selectedMemberId = null;
        selectedBookCopyId = null;
    }

    private void addMessage(FacesMessage.Severity severity, String summary, String detail) {
        FacesContext.getCurrentInstance().addMessage(null, 
                new FacesMessage(severity, summary, detail));
    }

    // Getters and Setters

    public LoanFilterDTO.LoanStatus getLoanStatusFilter() {
        return loanStatusFilter;
    }

    public void setLoanStatusFilter(LoanFilterDTO.LoanStatus loanStatusFilter) {
        this.loanStatusFilter = loanStatusFilter;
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

    public List<LoanViewDTO> getLoans() {
        return loans;
    }

    public UUID getSelectedMemberId() {
        return selectedMemberId;
    }

    public void setSelectedMemberId(UUID selectedMemberId) {
        this.selectedMemberId = selectedMemberId;
    }

    public UUID getSelectedBookCopyId() {
        return selectedBookCopyId;
    }

    public void setSelectedBookCopyId(UUID selectedBookCopyId) {
        this.selectedBookCopyId = selectedBookCopyId;
    }

    public List<MemberViewDTO> getAvailableMembers() {
        return availableMembers;
    }

    public List<BookViewDTO> getAvailableBooks() {
        return availableBooks;
    }

    public long getTotalCount() {
        return totalCount;
    }

    public int getCurrentPage() {
        return currentPage;
    }
}
