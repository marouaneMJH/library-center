package com.fstm.fstcenter.application.repository;

import com.fstm.fstcenter.application.dto.filter.BookFilterDTO;
import com.fstm.fstcenter.domain.model.Book;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository interface for Book entity.
 * Defines the contract for book persistence operations.
 * Implementation is in the infrastructure layer.
 */
public interface BookRepository {

    /**
     * Find a book by its unique identifier.
     */
    Optional<Book> findById(UUID id);

    /**
     * Find a book by its ISBN (unique).
     */
    Optional<Book> findByIsbn(String isbn);

    /**
     * Find all books without filtering.
     */
    List<Book> findAll();

    /**
     * Search books using filter criteria.
     * Supports partial matching on title, author, ISBN.
     * All filters are combined with AND logic.
     */
    List<Book> search(BookFilterDTO filter);

    /**
     * Count books matching filter criteria.
     */
    long count(BookFilterDTO filter);

    /**
     * Count total number of books.
     */
    long countAll();

    /**
     * Persist a new or updated book.
     */
    void save(Book book);

    /**
     * Remove a book from persistence.
     */
    void delete(Book book);

    /**
     * Check if a book with the given ISBN exists.
     */
    boolean existsByIsbn(String isbn);
}