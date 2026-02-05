package com.fstm.fstcenter.application.repository;

import com.fstm.fstcenter.application.dto.filter.BookCopyFilterDTO;
import com.fstm.fstcenter.domain.model.Book;
import com.fstm.fstcenter.domain.model.BookCopy;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository interface for BookCopy entity.
 * Defines the contract for book copy persistence operations.
 */
public interface BookCopyRepository {

    /**
     * Find a book copy by unique identifier.
     */
    Optional<BookCopy> findById(UUID id);

    /**
     * Find first available copy for a specific book.
     */
    Optional<BookCopy> findFirstAvailableByBook(Book book);

    /**
     * Find all copies for a specific book.
     */
    List<BookCopy> findByBook(Book book);

    /**
     * Find all available copies for a specific book.
     */
    List<BookCopy> findAvailableByBook(Book book);

    /**
     * Search copies using filter criteria.
     */
    List<BookCopy> search(BookCopyFilterDTO filter);

    /**
     * Count copies matching filter criteria.
     */
    long count(BookCopyFilterDTO filter);

    /**
     * Count total copies for a book.
     */
    int countByBook(UUID bookId);

    /**
     * Count available copies for a book.
     */
    int countAvailableByBook(UUID bookId);

    /**
     * Count all copies in the system.
     */
    long countAll();

    /**
     * Count all available copies in the system.
     */
    long countAllAvailable();

    /**
     * Persist a new or updated book copy.
     */
    void save(BookCopy bookCopy);

    /**
     * Remove a book copy from persistence.
     */
    void delete(BookCopy bookCopy);
}
