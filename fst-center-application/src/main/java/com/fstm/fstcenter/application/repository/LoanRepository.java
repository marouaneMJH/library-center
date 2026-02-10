package com.fstm.fstcenter.application.repository;

import com.fstm.fstcenter.application.dto.filter.LoanFilterDTO;
import com.fstm.fstcenter.domain.model.Loan;
import com.fstm.fstcenter.domain.model.Member;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository interface for Loan entity.
 * Defines the contract for loan persistence operations.
 */
public interface LoanRepository {

    /**
     * Find a loan by unique identifier.
     */
    Optional<Loan> findById(UUID id);

    /**
     * Find all active loans (not yet returned).
     */
    List<Loan> findActiveLoans();

    /**
     * Find all overdue loans (active and past due date).
     */
    List<Loan> findOverdueLoans();

    /**
     * Find active loans for a specific member.
     */
    List<Loan> findActiveLoansByMember(Member member);

    /**
     * Find all loans for a specific member (active and returned).
     */
    List<Loan> findByMember(Member member);

    /**
     * Search loans using filter criteria.
     * Supports filtering by member, book, status, and dates.
     */
    List<Loan> search(LoanFilterDTO filter);

    /**
     * Count loans matching filter criteria.
     */
    long count(LoanFilterDTO filter);

    /**
     * Count active loans for a member.
     */
    int countActiveLoansByMember(UUID memberId);

    /**
     * Count overdue loans for a member.
     */
    int countOverdueLoansByMember(UUID memberId);

    /**
     * Count all active loans.
     */
    long countActiveLoans();

    /**
     * Count all overdue loans.
     */
    long countOverdueLoans();

    /**
     * Persist a new or updated loan.
     */
    void save(Loan loan);

    /**
     * Delete all loans for a specific member.
     * Used when deleting a member to avoid foreign key constraints.
     * 
     * @param memberId The member ID
     * @return Number of loans deleted
     */
    int deleteByMemberId(UUID memberId);

    /**
     * Delete all loans for book copies of a specific book.
     * Used when deleting a book to avoid foreign key constraints.
     * 
     * @param bookId The book ID
     * @return Number of loans deleted
     */
    int deleteByBookId(UUID bookId);

    /**
     * Delete all loans for a specific book copy.
     * Used when deleting a copy to avoid foreign key constraints.
     * 
     * @param copyId The book copy ID
     * @return Number of loans deleted
     */
    int deleteByBookCopyId(UUID copyId);
}
