package com.fstm.fstcenter.web.bean;

import com.fstm.fstcenter.application.dto.command.CreateBookDTO;
import com.fstm.fstcenter.application.dto.command.UpdateBookDTO;
import com.fstm.fstcenter.application.dto.filter.BookFilterDTO;
import com.fstm.fstcenter.application.dto.view.BookViewDTO;
import com.fstm.fstcenter.application.service.BookService;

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
 * View-scoped backing bean for book management.
 * Supports CRUD operations and AJAX-based filtering.
 */
@Named("bookBean")
@ViewScoped
public class BookBean implements Serializable {

    private static final long serialVersionUID = 1L;

    private static final int PAGE_SIZE = 10;

    @Inject
    private BookService bookService;

    // Filter state
    private String searchTitle;
    private String searchAuthor;
    private String searchIsbn;
    private int currentPage = 0;
    private long totalCount;

    // Book list
    private List<BookViewDTO> books = new ArrayList<>();

    // Form state for create/edit
    private String formIsbn;
    private String formTitle;
    private String formAuthor;
    private UUID editingBookId;
    private boolean editMode;
    private boolean showModal;

    // Selected book for details view
    private BookViewDTO selectedBook;

    @PostConstruct
    public void init() {
        search();
    }

    /**
     * Search books with current filter criteria.
     * Called by AJAX on filter changes.
     */
    public void search() {
        BookFilterDTO filter = buildFilter();
        books = bookService.search(filter);
        totalCount = bookService.count(filter);
    }

    /**
     * Reset filters and search.
     */
    public void resetFilters() {
        searchTitle = null;
        searchAuthor = null;
        searchIsbn = null;
        currentPage = 0;
        search();
        addMessage(FacesMessage.SEVERITY_INFO, "Filters Reset", "Showing all books.");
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

    /**
     * Check if there's a next page.
     */
    public boolean hasNextPage() {
        return (currentPage + 1) * PAGE_SIZE < totalCount;
    }

    /**
     * Check if there's a previous page.
     */
    public boolean hasPreviousPage() {
        return currentPage > 0;
    }

    /**
     * Create a new book.
     */
    public void createBook() {
        try {
            CreateBookDTO dto = new CreateBookDTO(formIsbn, formTitle, formAuthor);
            bookService.createBook(dto);
            
            clearForm();
            search();
            addMessage(FacesMessage.SEVERITY_INFO, "Success", "Book created successfully.");
        } catch (IllegalStateException e) {
            // Conflict - e.g., duplicate ISBN
            addMessage(FacesMessage.SEVERITY_WARN, "Conflict", e.getMessage());
        } catch (IllegalArgumentException e) {
            addMessage(FacesMessage.SEVERITY_ERROR, "Validation Error", e.getMessage());
        }
    }

    /**
     * Open modal to create a new book.
     */
    public void prepareCreate() {
        clearForm();
        showModal = true;
    }

    /**
     * Prepare form for editing a book.
     */
    public void prepareEdit(BookViewDTO book) {
        editingBookId = book.getId();
        formIsbn = book.getIsbn();
        formTitle = book.getTitle();
        formAuthor = book.getAuthor();
        editMode = true;
        showModal = true;
    }

    /**
     * Update the currently editing book.
     */
    public void updateBook() {
        try {
            UpdateBookDTO dto = new UpdateBookDTO(editingBookId, formTitle, formAuthor);
            bookService.updateBook(dto);
            
            clearForm();
            search();
            addMessage(FacesMessage.SEVERITY_INFO, "Success", "Book updated successfully.");
        } catch (IllegalStateException e) {
            addMessage(FacesMessage.SEVERITY_WARN, "Conflict", e.getMessage());
        } catch (IllegalArgumentException e) {
            addMessage(FacesMessage.SEVERITY_ERROR, "Error", e.getMessage());
        }
    }

    /**
     * Delete a book.
     */
    public void deleteBook(UUID bookId) {
        try {
            bookService.deleteBook(bookId);
            search();
            addMessage(FacesMessage.SEVERITY_INFO, "Success", "Book deleted successfully.");
        } catch (IllegalStateException e) {
            // Cannot delete - has active loans
            addMessage(FacesMessage.SEVERITY_WARN, "Cannot Delete", e.getMessage());
        } catch (IllegalArgumentException e) {
            addMessage(FacesMessage.SEVERITY_ERROR, "Error", e.getMessage());
        }
    }

    /**
     * Cancel editing and clear form.
     */
    public void cancelEdit() {
        clearForm();
    }

    /**
     * Load book details for viewing.
     */
    public void loadBookDetails(UUID bookId) {
        selectedBook = bookService.findById(bookId);
    }

    /**
     * Get formatted page info.
     */
    public String getPageInfo() {
        int start = currentPage * PAGE_SIZE + 1;
        int end = Math.min((currentPage + 1) * PAGE_SIZE, (int) totalCount);
        return String.format("Showing %d-%d of %d", start, end, totalCount);
    }

    private BookFilterDTO buildFilter() {
        BookFilterDTO filter = new BookFilterDTO();
        filter.setTitle(searchTitle);
        filter.setAuthor(searchAuthor);
        filter.setIsbn(searchIsbn);
        filter.setPage(currentPage);
        filter.setPageSize(PAGE_SIZE);
        return filter;
    }

    private void clearForm() {
        formIsbn = null;
        formTitle = null;
        formAuthor = null;
        editingBookId = null;
        editMode = false;
        showModal = false;
    }

    private void addMessage(FacesMessage.Severity severity, String summary, String detail) {
        FacesContext.getCurrentInstance().addMessage(null, 
                new FacesMessage(severity, summary, detail));
    }

    // Getters and Setters

    public String getSearchTitle() {
        return searchTitle;
    }

    public void setSearchTitle(String searchTitle) {
        this.searchTitle = searchTitle;
    }

    public String getSearchAuthor() {
        return searchAuthor;
    }

    public void setSearchAuthor(String searchAuthor) {
        this.searchAuthor = searchAuthor;
    }

    public String getSearchIsbn() {
        return searchIsbn;
    }

    public void setSearchIsbn(String searchIsbn) {
        this.searchIsbn = searchIsbn;
    }

    public List<BookViewDTO> getBooks() {
        return books;
    }

    public String getFormIsbn() {
        return formIsbn;
    }

    public void setFormIsbn(String formIsbn) {
        this.formIsbn = formIsbn;
    }

    public String getFormTitle() {
        return formTitle;
    }

    public void setFormTitle(String formTitle) {
        this.formTitle = formTitle;
    }

    public String getFormAuthor() {
        return formAuthor;
    }

    public void setFormAuthor(String formAuthor) {
        this.formAuthor = formAuthor;
    }

    public boolean isEditMode() {
        return editMode;
    }

    public boolean isShowModal() {
        return showModal;
    }

    public void setShowModal(boolean showModal) {
        this.showModal = showModal;
    }

    public BookViewDTO getSelectedBook() {
        return selectedBook;
    }

    public long getTotalCount() {
        return totalCount;
    }

    public int getCurrentPage() {
        return currentPage;
    }
}
