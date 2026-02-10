package com.fstm.fstcenter.web.bean;

import com.fstm.fstcenter.application.dto.command.AddBookCopyDTO;
import com.fstm.fstcenter.application.dto.filter.BookCopyFilterDTO;
import com.fstm.fstcenter.application.dto.view.BookCopyViewDTO;
import com.fstm.fstcenter.application.dto.view.BookViewDTO;
import com.fstm.fstcenter.application.service.BookCopyService;
import com.fstm.fstcenter.application.service.BookService;

import jakarta.annotation.PostConstruct;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.ExternalContext;
import jakarta.faces.context.FacesContext;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * View-scoped backing bean for book detail view.
 * Shows book information and manages book copies.
 */
@Named
@ViewScoped
public class BookDetailBean implements Serializable {

    private static final long serialVersionUID = 1L;

    @Inject
    private BookService bookService;

    @Inject
    private BookCopyService bookCopyService;

    // Current book
    private UUID bookId;
    private BookViewDTO book;

    // Book copies
    private List<BookCopyViewDTO> copies = new ArrayList<>();
    private BookCopyFilterDTO.CopyStatus copyStatusFilter;

    // Add copies form
    private int copiesToAdd = 1;

    @PostConstruct
    public void init() {
        // Get book ID from request parameter
        ExternalContext externalContext = FacesContext.getCurrentInstance().getExternalContext();
        Map<String, String> params = externalContext.getRequestParameterMap();
        String idParam = params.get("id");
        
        if (idParam != null && !idParam.isEmpty()) {
            try {
                bookId = UUID.fromString(idParam);
                loadBook();
                loadCopies();
            } catch (IllegalArgumentException e) {
                addMessage(FacesMessage.SEVERITY_ERROR, "Error", "Invalid book ID.");
            }
        }
    }

    /**
     * Load book details.
     */
    public void loadBook() {
        if (bookId != null) {
            book = bookService.findById(bookId);
        }
    }

    /**
     * Load book copies with optional status filter.
     */
    public void loadCopies() {
        if (bookId == null) {
            copies = new ArrayList<>();
            return;
        }

        BookCopyFilterDTO filter = new BookCopyFilterDTO();
        filter.setBookId(bookId);
        filter.setStatus(copyStatusFilter != null ? copyStatusFilter : BookCopyFilterDTO.CopyStatus.ALL);
        copies = bookCopyService.search(filter);
    }

    /**
     * Filter copies by status.
     */
    public void filterByStatus(String status) {
        if (status == null || status.isEmpty()) {
            copyStatusFilter = null;
        } else {
            copyStatusFilter = BookCopyFilterDTO.CopyStatus.valueOf(status);
        }
        loadCopies();
    }

    /**
     * Show all copies.
     */
    public void showAllCopies() {
        copyStatusFilter = null;
        loadCopies();
        addMessage(FacesMessage.SEVERITY_INFO, "Filter Applied", 
                "Showing all " + copies.size() + " cop" + (copies.size() == 1 ? "y" : "ies") + ".");
    }

    /**
     * Show only available copies.
     */
    public void showAvailableCopies() {
        copyStatusFilter = BookCopyFilterDTO.CopyStatus.AVAILABLE;
        loadCopies();
        addMessage(FacesMessage.SEVERITY_INFO, "Filter Applied", 
                "Showing " + copies.size() + " available cop" + (copies.size() == 1 ? "y" : "ies") + ".");
    }

    /**
     * Show only loaned copies.
     */
    public void showLoanedCopies() {
        copyStatusFilter = BookCopyFilterDTO.CopyStatus.LOANED;
        loadCopies();
        addMessage(FacesMessage.SEVERITY_INFO, "Filter Applied", 
                "Showing " + copies.size() + " loaned cop" + (copies.size() == 1 ? "y" : "ies") + ".");
    }

    /**
     * Add copies to this book.
     */
    public void addCopies() {
        try {
            if (copiesToAdd <= 0) {
                addMessage(FacesMessage.SEVERITY_WARN, "Warning", 
                        "Please enter a positive number of copies.");
                return;
            }

            AddBookCopyDTO dto = new AddBookCopyDTO(bookId, copiesToAdd);
            bookCopyService.addCopies(dto);
            
            int addedCount = copiesToAdd;
            copiesToAdd = 1;
            loadCopies();
            loadBook(); // Refresh copy counts
            addMessage(FacesMessage.SEVERITY_INFO, "Success", 
                    addedCount + " cop" + (addedCount == 1 ? "y" : "ies") + " added successfully.");
        } catch (IllegalArgumentException e) {
            addMessage(FacesMessage.SEVERITY_ERROR, "Error", e.getMessage());
        }
    }

    /**
     * Delete a book copy (and its loan history).
     */
    public void deleteCopy(UUID copyId) {
        try {
            bookCopyService.deleteCopy(copyId);
            loadCopies();
            loadBook(); // Refresh copy counts
            addMessage(FacesMessage.SEVERITY_INFO, "Success", "Copy deleted successfully.");
        } catch (IllegalStateException e) {
            addMessage(FacesMessage.SEVERITY_WARN, "Warning", e.getMessage());
        } catch (IllegalArgumentException e) {
            addMessage(FacesMessage.SEVERITY_ERROR, "Error", e.getMessage());
        }
    }

    /**
     * Get count of available copies.
     */
    public long getAvailableCopyCount() {
        return copies.stream()
                .filter(c -> "AVAILABLE".equals(c.getStatus()))
                .count();
    }

    /**
     * Get count of loaned copies.
     */
    public long getLoanedCopyCount() {
        return copies.stream()
                .filter(c -> "LOANED".equals(c.getStatus()))
                .count();
    }

    /**
     * Check if book is found.
     */
    public boolean isBookFound() {
        return book != null;
    }

    /**
     * Get CSS class for copy status badge.
     */
    public String getStatusBadgeClass(BookCopyViewDTO copy) {
        if ("AVAILABLE".equals(copy.getStatus())) {
            return "badge-success";
        } else {
            return "badge-warning";
        }
    }

    private void addMessage(FacesMessage.Severity severity, String summary, String detail) {
        FacesContext.getCurrentInstance().addMessage(null, 
                new FacesMessage(severity, summary, detail));
    }

    // Getters and Setters

    public UUID getBookId() {
        return bookId;
    }

    public void setBookId(UUID bookId) {
        this.bookId = bookId;
    }

    public BookViewDTO getBook() {
        return book;
    }

    public List<BookCopyViewDTO> getCopies() {
        return copies;
    }

    public BookCopyFilterDTO.CopyStatus getCopyStatusFilter() {
        return copyStatusFilter;
    }

    public void setCopyStatusFilter(BookCopyFilterDTO.CopyStatus copyStatusFilter) {
        this.copyStatusFilter = copyStatusFilter;
    }

    public int getCopiesToAdd() {
        return copiesToAdd;
    }

    public void setCopiesToAdd(int copiesToAdd) {
        this.copiesToAdd = copiesToAdd;
    }
}
