package com.fstm.fstcenter.web.bean;

import com.fstm.fstcenter.application.dto.filter.BookFilterDTO;
import com.fstm.fstcenter.application.dto.filter.MemberFilterDTO;
import com.fstm.fstcenter.application.dto.view.BookCopyViewDTO;
import com.fstm.fstcenter.application.dto.view.BookViewDTO;
import com.fstm.fstcenter.application.dto.view.MemberViewDTO;
import com.fstm.fstcenter.application.service.BookCopyService;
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

/**
 * View-scoped backing bean for the borrow workflow.
 * Provides a step-by-step process for borrowing books.
 */
@Named
@ViewScoped
public class BorrowBean implements Serializable {

    private static final long serialVersionUID = 1L;
    
    // Constants
    private static final int LOAN_DURATION_DAYS = 7;
    private static final int MAX_SEARCH_RESULTS = 10;

    @Inject
    private BookService bookService;

    @Inject
    private BookCopyService bookCopyService;

    @Inject
    private MemberService memberService;

    @Inject
    private LoanService loanService;

    // Current step in the borrow flow (1=Select Member, 2=Select Book, 3=Confirm)
    private int currentStep = 1;

    // Member search/selection
    private String memberSearchQuery;
    private List<MemberViewDTO> memberResults = new ArrayList<>();
    private MemberViewDTO selectedMember;

    // Book search/selection
    private String bookSearchQuery;
    private List<BookViewDTO> bookResults = new ArrayList<>();
    private BookViewDTO selectedBook;
    private List<BookCopyViewDTO> availableCopies = new ArrayList<>();
    private BookCopyViewDTO selectedCopy;

    @PostConstruct
    public void init() {
        // Start fresh
    }

    /**
     * Search for members based on the search query.
     */
    public void searchMembers() {
        if (memberSearchQuery == null || memberSearchQuery.trim().isEmpty()) {
            memberResults = new ArrayList<>();
            addMessage(FacesMessage.SEVERITY_WARN, "Search Required", 
                "Please enter a member name to search.");
            return;
        }

        try {
            MemberFilterDTO filter = new MemberFilterDTO();
            filter.setFullName(memberSearchQuery);
            filter.setPageSize(MAX_SEARCH_RESULTS);
            memberResults = memberService.search(filter);
            
            if (memberResults.isEmpty()) {
                addMessage(FacesMessage.SEVERITY_INFO, "No Results", 
                    "No members found matching your search.");
            }
        } catch (Exception e) {
            addMessage(FacesMessage.SEVERITY_ERROR, "Search Error", 
                "An error occurred while searching for members. Please try again.");
            memberResults = new ArrayList<>();
        }
    }

    /**
     * Select a member and proceed to book selection.
     * 
     * @param member the selected member
     */
    public void selectMember(MemberViewDTO member) {
        if (member == null) {
            addMessage(FacesMessage.SEVERITY_ERROR, "Error", 
                "Invalid member selection.");
            return;
        }
        
        selectedMember = member;
        currentStep = 2;
        
        // Clear member search data
        memberResults.clear();
        memberSearchQuery = null;
        
        addMessage(FacesMessage.SEVERITY_INFO, "Member Selected", 
            String.format("Selected member: %s", member.getFullName()));
    }

    /**
     * Go back to member selection and clear book-related data.
     */
    public void backToMemberSelection() {
        currentStep = 1;
        
        // Clear all book-related data
        selectedBook = null;
        selectedCopy = null;
        availableCopies.clear();
        bookResults.clear();
        bookSearchQuery = null;
    }

    /**
     * Search for books based on the search query.
     */
    public void searchBooks() {
        if (bookSearchQuery == null || bookSearchQuery.trim().isEmpty()) {
            bookResults = new ArrayList<>();
            addMessage(FacesMessage.SEVERITY_WARN, "Search Required", 
                "Please enter a book title to search.");
            return;
        }

        try {
            BookFilterDTO filter = new BookFilterDTO();
            filter.setTitle(bookSearchQuery);
            filter.setPageSize(MAX_SEARCH_RESULTS);
            bookResults = bookService.search(filter);
            
            if (bookResults.isEmpty()) {
                addMessage(FacesMessage.SEVERITY_INFO, "No Results", 
                    "No books found matching your search.");
            }
        } catch (Exception e) {
            addMessage(FacesMessage.SEVERITY_ERROR, "Search Error", 
                "An error occurred while searching for books. Please try again.");
            bookResults = new ArrayList<>();
        }
    }

    /**
     * Select a book and load available copies.
     * Stays on step 2 to show copy selection.
     * 
     * @param book the selected book
     */
    public void selectBook(BookViewDTO book) {
        if (book == null) {
            addMessage(FacesMessage.SEVERITY_ERROR, "Error", 
                "Invalid book selection.");
            return;
        }
        
        selectedBook = book;
        selectedCopy = null; // Clear any previously selected copy
        bookResults.clear(); // Clear search results
        bookSearchQuery = null; // Clear search query
        
        loadAvailableCopies();
        
        if (!isHasAvailableCopies()) {
            addMessage(FacesMessage.SEVERITY_WARN, "No Copies Available", 
                String.format("The book '%s' has no available copies at the moment.", book.getTitle()));
        }
    }

    /**
     * Load available copies for the selected book.
     */
    private void loadAvailableCopies() {
        if (selectedBook == null) {
            availableCopies = new ArrayList<>();
            return;
        }

        try {
            availableCopies = bookCopyService.findAvailableByBook(selectedBook.getId());
        } catch (Exception e) {
            addMessage(FacesMessage.SEVERITY_ERROR, "Error", 
                "An error occurred while loading available copies. Please try again.");
            availableCopies = new ArrayList<>();
        }
    }

    /**
     * Select a copy and proceed to confirmation.
     * 
     * @param copy the selected book copy
     */
    public void selectCopy(BookCopyViewDTO copy) {
        if (copy == null) {
            addMessage(FacesMessage.SEVERITY_ERROR, "Error", 
                "Invalid copy selection.");
            return;
        }
        
        // Validate that the copy belongs to the selected book
        if (selectedBook == null) {
            addMessage(FacesMessage.SEVERITY_ERROR, "Error", 
                "Please select a book first.");
            return;
        }
        
        // Security check: ensure copy belongs to selected book
        if (!copy.getBookId().equals(selectedBook.getId())) {
            addMessage(FacesMessage.SEVERITY_ERROR, "Error", 
                "Invalid copy selection. The selected copy does not belong to the current book.");
            return;
        }
        
        selectedCopy = copy;
        addMessage(FacesMessage.SEVERITY_INFO, "Success", 
            "The book copy selected successfully.");
        currentStep = 3;
    }

    /**
     * Go back to book selection.
     */
    public void backToBookSelection() {
        currentStep = 2;
        selectedCopy = null;
    }

    /**
     * Complete the borrow process.
     * 
     * @return navigation outcome
     */
    public String completeBorrow() {
        try {
            // Validate all required data is present
            if (selectedMember == null) {
                addMessage(FacesMessage.SEVERITY_ERROR, "Missing Information", 
                    "Please select a member.");
                return null;
            }
            
            if (selectedCopy == null) {
                addMessage(FacesMessage.SEVERITY_ERROR, "Missing Information", 
                    "Please select a book copy.");
                return null;
            }
            
            if (selectedBook == null) {
                addMessage(FacesMessage.SEVERITY_ERROR, "Missing Information", 
                    "Please select a book.");
                return null;
            }

            // Use borrowSpecificCopy since we have a specific copy selected
            loanService.borrowSpecificCopy(selectedMember.getId(), selectedCopy.getId());

            // Add message to flash scope so it persists through redirect
            FacesContext context = FacesContext.getCurrentInstance();
            context.getExternalContext().getFlash().setKeepMessages(true);
            addMessage(FacesMessage.SEVERITY_INFO, "Loan Created", 
                    String.format("Book '%s' successfully borrowed by %s.", 
                            selectedBook.getTitle(), selectedMember.getFullName()));

            // Reset for next borrow
            resetFlow();
            
            return "/loans.xhtml?faces-redirect=true";
            
        } catch (IllegalArgumentException e) {
            addMessage(FacesMessage.SEVERITY_ERROR, "Validation Error", e.getMessage());
            return null;
        } catch (IllegalStateException e) {
            // This might be a concurrent borrowing issue
            addMessage(FacesMessage.SEVERITY_ERROR, "Borrowing Failed", 
                "This copy may have just been borrowed by another user. Please select another copy.");
            // Reload available copies
            loadAvailableCopies();
            currentStep = 2;
            selectedCopy = null;
            return null;
        } catch (Exception e) {
            addMessage(FacesMessage.SEVERITY_ERROR, "Error", 
                "An unexpected error occurred. Please try again or contact support.");
            return null;
        }
    }

    /**
     * Cancel the borrow flow and reset.
     * 
     * @return navigation outcome
     */
    public String cancel() {
        resetFlow();
        
        // Add message to flash scope so it persists through redirect
        FacesContext context = FacesContext.getCurrentInstance();
        context.getExternalContext().getFlash().setKeepMessages(true);
        addMessage(FacesMessage.SEVERITY_INFO, "Cancelled", 
            "Borrow operation cancelled.");
        return "/index.xhtml?faces-redirect=true";
    }

    /**
     * Reset the entire workflow to initial state.
     */
    private void resetFlow() {
        currentStep = 1;
        memberSearchQuery = null;
        memberResults.clear();
        selectedMember = null;
        bookSearchQuery = null;
        bookResults.clear();
        selectedBook = null;
        availableCopies.clear();
        selectedCopy = null;
    }

    /**
     * Add a FacesMessage to the current context.
     * 
     * @param severity message severity
     * @param summary message summary
     * @param detail message detail
     */
    private void addMessage(FacesMessage.Severity severity, String summary, String detail) {
        FacesContext.getCurrentInstance().addMessage(null, 
                new FacesMessage(severity, summary, detail));
    }

    // Getters and Setters

    public int getCurrentStep() {
        return currentStep;
    }

    public String getMemberSearchQuery() {
        return memberSearchQuery;
    }

    public void setMemberSearchQuery(String memberSearchQuery) {
        this.memberSearchQuery = memberSearchQuery;
    }

    public List<MemberViewDTO> getMemberResults() {
        return memberResults;
    }

    public MemberViewDTO getSelectedMember() {
        return selectedMember;
    }

    public String getBookSearchQuery() {
        return bookSearchQuery;
    }

    public void setBookSearchQuery(String bookSearchQuery) {
        this.bookSearchQuery = bookSearchQuery;
    }

    public List<BookViewDTO> getBookResults() {
        return bookResults;
    }

    public BookViewDTO getSelectedBook() {
        return selectedBook;
    }

    public List<BookCopyViewDTO> getAvailableCopies() {
        return availableCopies;
    }

    public BookCopyViewDTO getSelectedCopy() {
        return selectedCopy;
    }

    /**
     * Check if currently on step 1.
     * 
     * @return true if on step 1
     */
    public boolean isStep1() {
        return currentStep == 1;
    }

    /**
     * Check if currently on step 2.
     * 
     * @return true if on step 2
     */
    public boolean isStep2() {
        return currentStep == 2;
    }

    /**
     * Check if currently on step 3.
     * 
     * @return true if on step 3
     */
    public boolean isStep3() {
        return currentStep == 3;
    }

    /**
     * Check if there are available copies for the selected book.
     * 
     * @return true if available copies exist
     */
    public boolean isHasAvailableCopies() {
        return availableCopies != null && !availableCopies.isEmpty();
    }
    
    /**
     * Get the loan duration in days.
     * 
     * @return loan duration
     */
    public int getLoanDurationDays() {
        return LOAN_DURATION_DAYS;
    }
}