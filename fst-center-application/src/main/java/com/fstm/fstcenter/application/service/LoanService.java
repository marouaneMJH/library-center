package com.fstm.fstcenter.application.service;

import com.fstm.fstcenter.application.dto.command.BorrowBookDTO;
import com.fstm.fstcenter.application.dto.command.ReturnBookDTO;
import com.fstm.fstcenter.application.dto.filter.LoanFilterDTO;
import com.fstm.fstcenter.application.dto.view.LoanViewDTO;
import com.fstm.fstcenter.application.mapper.LoanMapper;
import com.fstm.fstcenter.application.repository.BookCopyRepository;
import com.fstm.fstcenter.application.repository.BookRepository;
import com.fstm.fstcenter.application.repository.LoanRepository;
import com.fstm.fstcenter.application.repository.MemberRepository;
import com.fstm.fstcenter.domain.model.Book;
import com.fstm.fstcenter.domain.model.BookCopy;
import com.fstm.fstcenter.domain.model.Loan;
import com.fstm.fstcenter.domain.model.Member;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import com.fstm.fstcenter.application.transaction.Transactional;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Application service for loan management.
 * Handles borrowing, returning books, and loan queries.
 */
@ApplicationScoped
public class LoanService {

    private final BookRepository bookRepository;
    private final BookCopyRepository bookCopyRepository;
    private final MemberRepository memberRepository;
    private final LoanRepository loanRepository;
    private final LoanMapper loanMapper;

    protected LoanService() {
        // CDI proxy constructor
        this.bookRepository = null;
        this.bookCopyRepository = null;
        this.memberRepository = null;
        this.loanRepository = null;
        this.loanMapper = null;
    }

    @Inject
    public LoanService(BookRepository bookRepository,
                       BookCopyRepository bookCopyRepository,
                       MemberRepository memberRepository,
                       LoanRepository loanRepository,
                       LoanMapper loanMapper) {
        this.bookRepository = bookRepository;
        this.bookCopyRepository = bookCopyRepository;
        this.memberRepository = memberRepository;
        this.loanRepository = loanRepository;
        this.loanMapper = loanMapper;
    }

    /**
     * Borrow a book for a member.
     * Finds first available copy automatically.
     * 
     * @param dto The borrow request
     * @return The loan view
     * @throws IllegalArgumentException if member or book not found
     * @throws IllegalStateException if no copies available
     */
    @Transactional
    public LoanViewDTO borrowBook(@Valid @NotNull BorrowBookDTO dto) {
        Member member = memberRepository.findById(dto.getMemberId())
                .orElseThrow(() -> new IllegalArgumentException("Member not found: " + dto.getMemberId()));

        Book book = bookRepository.findById(dto.getBookId())
                .orElseThrow(() -> new IllegalArgumentException("Book not found: " + dto.getBookId()));

        BookCopy availableCopy = bookCopyRepository.findFirstAvailableByBook(book)
                .orElseThrow(() -> new IllegalStateException("No available copy for book: " + book.getTitle()));

        Loan loan = new Loan(member, availableCopy);
        loanRepository.save(loan);

        return loanMapper.toViewDTO(loan);
    }

    /**
     * Borrow a specific book copy for a member.
     * 
     * @param memberId The member ID
     * @param copyId The specific copy ID
     * @return The loan view
     */
    @Transactional
    public LoanViewDTO borrowSpecificCopy(@NotNull UUID memberId, @NotNull UUID copyId) {
        Member member = memberRepository.findById(memberId)
                .orElseThrow(() -> new IllegalArgumentException("Member not found: " + memberId));

        BookCopy copy = bookCopyRepository.findById(copyId)
                .orElseThrow(() -> new IllegalArgumentException("Book copy not found: " + copyId));

        if (!copy.isAvailable()) {
            throw new IllegalStateException("Book copy is not available");
        }

        Loan loan = new Loan(member, copy);
        loanRepository.save(loan);

        return loanMapper.toViewDTO(loan);
    }

    /**
     * Return a borrowed book.
     * 
     * @param dto The return request
     * @throws IllegalArgumentException if loan not found
     * @throws IllegalStateException if loan already returned
     */
    @Transactional
    public LoanViewDTO returnBook(@Valid @NotNull ReturnBookDTO dto) {
        Loan loan = loanRepository.findById(dto.getLoanId())
                .orElseThrow(() -> new IllegalArgumentException("Loan not found: " + dto.getLoanId()));

        loan.returnBook();
        loanRepository.save(loan);

        return loanMapper.toViewDTO(loan);
    }

    /**
     * Return a borrowed book by loan ID.
     * 
     * @param loanId The loan ID
     * @return The updated loan view
     */
    @Transactional
    public LoanViewDTO returnBook(@NotNull UUID loanId) {
        return returnBook(new ReturnBookDTO(loanId));
    }

    /**
     * Find a loan by ID.
     * 
     * @param id The loan ID
     * @return The loan view
     * @throws IllegalArgumentException if loan not found
     */
    public LoanViewDTO findById(@NotNull UUID id) {
        Loan loan = loanRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Loan not found: " + id));
        return loanMapper.toViewDTO(loan);
    }

    /**
     * Find all active loans.
     * 
     * @return List of active loan views
     */
    public List<LoanViewDTO> findActiveLoans() {
        return loanRepository.findActiveLoans().stream()
                .map(loanMapper::toViewDTO)
                .collect(Collectors.toList());
    }

    /**
     * Find all overdue loans.
     * 
     * @return List of overdue loan views
     */
    public List<LoanViewDTO> findOverdueLoans() {
        return loanRepository.findOverdueLoans().stream()
                .map(loanMapper::toViewDTO)
                .collect(Collectors.toList());
    }

    /**
     * Find loans for a specific member.
     * 
     * @param memberId The member ID
     * @return List of loan views for the member
     */
    public List<LoanViewDTO> findByMember(@NotNull UUID memberId) {
        Member member = memberRepository.findById(memberId)
                .orElseThrow(() -> new IllegalArgumentException("Member not found: " + memberId));

        return loanRepository.findByMember(member).stream()
                .map(loanMapper::toViewDTO)
                .collect(Collectors.toList());
    }

    /**
     * Find active loans for a specific member.
     * 
     * @param memberId The member ID
     * @return List of active loan views for the member
     */
    public List<LoanViewDTO> findActiveLoansByMember(@NotNull UUID memberId) {
        Member member = memberRepository.findById(memberId)
                .orElseThrow(() -> new IllegalArgumentException("Member not found: " + memberId));

        return loanRepository.findActiveLoansByMember(member).stream()
                .map(loanMapper::toViewDTO)
                .collect(Collectors.toList());
    }

    /**
     * Search loans using filter criteria.
     * 
     * @param filter The filter criteria
     * @return List of matching loan views
     */
    public List<LoanViewDTO> search(@NotNull LoanFilterDTO filter) {
        return loanRepository.search(filter).stream()
                .map(loanMapper::toViewDTO)
                .collect(Collectors.toList());
    }

    /**
     * Count loans matching filter criteria.
     * 
     * @param filter The filter criteria
     * @return Number of matching loans
     */
    public long count(@NotNull LoanFilterDTO filter) {
        return loanRepository.count(filter);
    }

    /**
     * Count all active loans.
     */
    public long countActiveLoans() {
        return loanRepository.countActiveLoans();
    }

    /**
     * Count all overdue loans.
     */
    public long countOverdueLoans() {
        return loanRepository.countOverdueLoans();
    }
}
