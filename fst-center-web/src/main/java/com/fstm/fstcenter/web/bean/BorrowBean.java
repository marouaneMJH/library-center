package com.fstm.fstcenter.web.bean;

import com.fstm.fstcenter.application.dto.command.BorrowBookDTO;
import com.fstm.fstcenter.application.dto.filter.BookCopyFilterDTO;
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
     * Search for members.
     */
    public void searchMembers() {
        if (memberSearchQuery == null || memberSearchQuery.trim().isEmpty()) {
            memberResults = new ArrayList<>();
            return;
        }

        MemberFilterDTO filter = new MemberFilterDTO();
        filter.setFullName(memberSearchQuery);
        filter.setPageSize(10);
        memberResults = memberService.search(filter);
    }

    /**
     * Select a member and proceed to book selection.
     */
    public void selectMember(MemberViewDTO member) {
        selectedMember = member;
        currentStep = 2;
        memberResults.clear();
        memberSearchQuery = null;
    }

    /**
     * Go back to member selection.
     */
    public void backToMemberSelection() {
        currentStep = 1;
        selectedBook = null;
        selectedCopy = null;
        availableCopies.clear();
    }

    /**
     * Search for books.
     */
    public void searchBooks() {
        if (bookSearchQuery == null || bookSearchQuery.trim().isEmpty()) {
            bookResults = new ArrayList<>();
            return;
        }

        BookFilterDTO filter = new BookFilterDTO();
        filter.setTitle(bookSearchQuery);
        filter.setPageSize(10);
        bookResults = bookService.search(filter);
    }

    /**
     * Select a book and load available copies.
     */
    public void selectBook(BookViewDTO book) {
        selectedBook = book;
        loadAvailableCopies();
        currentStep = 3;
    }

    /**
     * Load available copies for the selected book.
     */
    private void loadAvailableCopies() {
        if (selectedBook == null) {
            availableCopies = new ArrayList<>();
            return;
        }

        BookCopyFilterDTO filter = new BookCopyFilterDTO();
        filter.setBookId(selectedBook.getId());
        filter.setStatus(BookCopyFilterDTO.CopyStatus.AVAILABLE);
        availableCopies = bookCopyService.search(filter);
    }

    /**
     * Select a copy and proceed to confirmation.
     */
    public void selectCopy(BookCopyViewDTO copy) {
        selectedCopy = copy;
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
     */
    public String completeBorrow() {
        try {
            if (selectedMember == null || selectedCopy == null) {
                addMessage(FacesMessage.SEVERITY_ERROR, "Error", 
                        "Please complete all steps.");
                return null;
            }

            BorrowBookDTO dto = new BorrowBookDTO(selectedMember.getId(), selectedCopy.getId());
            loanService.borrowBook(dto);

            addMessage(FacesMessage.SEVERITY_INFO, "Success", 
                    String.format("Book '%s' borrowed by %s successfully.", 
                            selectedBook.getTitle(), selectedMember.getFullName()));

            // Reset for next borrow
            resetFlow();
            
            return "/loans.xhtml?faces-redirect=true";
        } catch (IllegalArgumentException | IllegalStateException e) {
            addMessage(FacesMessage.SEVERITY_ERROR, "Error", e.getMessage());
            return null;
        }
    }

    /**
     * Cancel the borrow flow and reset.
     */
    public String cancel() {
        resetFlow();
        return "/index.xhtml?faces-redirect=true";
    }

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

    public boolean isStep1() {
        return currentStep == 1;
    }

    public boolean isStep2() {
        return currentStep == 2;
    }

    public boolean isStep3() {
        return currentStep == 3;
    }

    public boolean hasAvailableCopies() {
        return availableCopies != null && !availableCopies.isEmpty();
    }
}
