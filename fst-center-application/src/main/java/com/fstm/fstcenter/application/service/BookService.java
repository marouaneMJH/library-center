package com.fstm.fstcenter.application.service;

import com.fstm.fstcenter.application.dto.command.CreateBookDTO;
import com.fstm.fstcenter.application.dto.command.UpdateBookDTO;
import com.fstm.fstcenter.application.dto.filter.BookFilterDTO;
import com.fstm.fstcenter.application.dto.view.BookViewDTO;
import com.fstm.fstcenter.application.mapper.BookMapper;
import com.fstm.fstcenter.application.repository.BookCopyRepository;
import com.fstm.fstcenter.application.repository.BookRepository;
import com.fstm.fstcenter.application.repository.LoanRepository;
import com.fstm.fstcenter.application.repository.ReservationRepository;
import com.fstm.fstcenter.domain.model.Book;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import com.fstm.fstcenter.application.transaction.Transactional;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Application service for book management.
 * Handles book CRUD operations and search/filter capabilities.
 * Transaction boundaries are defined at this layer.
 */
@ApplicationScoped
public class BookService {

    private final BookRepository bookRepository;
    private final BookCopyRepository bookCopyRepository;
    private final LoanRepository loanRepository;
    private final ReservationRepository reservationRepository;
    private final BookMapper bookMapper;

    protected BookService() {
        // CDI proxy constructor
        this.bookRepository = null;
        this.bookCopyRepository = null;
        this.loanRepository = null;
        this.reservationRepository = null;
        this.bookMapper = null;
    }

    @Inject
    public BookService(BookRepository bookRepository,
                       BookCopyRepository bookCopyRepository,
                       LoanRepository loanRepository,
                       ReservationRepository reservationRepository,
                       BookMapper bookMapper) {
        this.bookRepository = bookRepository;
        this.bookCopyRepository = bookCopyRepository;
        this.loanRepository = loanRepository;
        this.reservationRepository = reservationRepository;
        this.bookMapper = bookMapper;
    }

    /**
     * Create a new book.
     * 
     * @param dto The book creation data
     * @return The created book view
     * @throws IllegalStateException if ISBN already exists
     */
    @Transactional
    public BookViewDTO createBook(@Valid @NotNull CreateBookDTO dto) {
        String normalizedIsbn = normalizeIsbn(dto.getIsbn());
        
        if (bookRepository.existsByIsbn(normalizedIsbn)) {
            throw new IllegalStateException("Book with ISBN '" + normalizedIsbn + "' already exists");
        }

        Book book = bookMapper.toEntity(dto);
        bookRepository.save(book);

        return bookMapper.toViewDTO(book, 0, 0);
    }

    /**
     * Update an existing book.
     * ISBN cannot be changed.
     * 
     * @param dto The book update data
     * @return The updated book view
     * @throws IllegalArgumentException if book not found
     */
    @Transactional
    public BookViewDTO updateBook(@Valid @NotNull UpdateBookDTO dto) {
        Book book = bookRepository.findById(dto.getId())
                .orElseThrow(() -> new IllegalArgumentException("Book not found: " + dto.getId()));

        book.updateDetails(dto.getTitle().trim(), dto.getAuthor().trim());
        
        bookRepository.save(book);

        int totalCopies = bookCopyRepository.countByBook(book.getId());
        int availableCopies = bookCopyRepository.countAvailableByBook(book.getId());

        return bookMapper.toViewDTO(book, totalCopies, availableCopies);
    }

    /**
     * Find a book by ID.
     * 
     * @param id The book ID
     * @return The book view
     * @throws IllegalArgumentException if book not found
     */
    public BookViewDTO findById(@NotNull UUID id) {
        Book book = bookRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Book not found: " + id));

        int totalCopies = bookCopyRepository.countByBook(id);
        int availableCopies = bookCopyRepository.countAvailableByBook(id);

        return bookMapper.toViewDTO(book, totalCopies, availableCopies);
    }

    /**
     * Find a book by ISBN.
     * 
     * @param isbn The book ISBN
     * @return The book view
     * @throws IllegalArgumentException if book not found
     */
    public BookViewDTO findByIsbn(@NotNull String isbn) {
        String normalizedIsbn = normalizeIsbn(isbn);
        Book book = bookRepository.findByIsbn(normalizedIsbn)
                .orElseThrow(() -> new IllegalArgumentException("Book not found with ISBN: " + isbn));

        int totalCopies = bookCopyRepository.countByBook(book.getId());
        int availableCopies = bookCopyRepository.countAvailableByBook(book.getId());

        return bookMapper.toViewDTO(book, totalCopies, availableCopies);
    }

    /**
     * Find all books.
     * 
     * @return List of all book views
     */
    public List<BookViewDTO> findAll() {
        return bookRepository.findAll().stream()
                .map(book -> {
                    int totalCopies = bookCopyRepository.countByBook(book.getId());
                    int availableCopies = bookCopyRepository.countAvailableByBook(book.getId());
                    return bookMapper.toViewDTO(book, totalCopies, availableCopies);
                })
                .collect(Collectors.toList());
    }

    /**
     * Search books using filter criteria.
     * 
     * @param filter The search/filter criteria
     * @return List of matching book views
     */
    public List<BookViewDTO> search(@NotNull BookFilterDTO filter) {
        return bookRepository.search(filter).stream()
                .map(book -> {
                    int totalCopies = bookCopyRepository.countByBook(book.getId());
                    int availableCopies = bookCopyRepository.countAvailableByBook(book.getId());
                    return bookMapper.toViewDTO(book, totalCopies, availableCopies);
                })
                .collect(Collectors.toList());
    }

    /**
     * Count books matching filter criteria.
     * 
     * @param filter The filter criteria
     * @return Number of matching books
     */
    public long count(@NotNull BookFilterDTO filter) {
        return bookRepository.count(filter);
    }

    /**
     * Delete a book.
     * Also deletes all associated loan history, reservations, and book copies.
     * 
     * @param bookId The book ID to delete
     * @throws IllegalArgumentException if book not found
     * @throws IllegalStateException if book has active loans
     */
    @Transactional
    public void deleteBook(@NotNull UUID bookId) {
        Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> new IllegalArgumentException("Book not found: " + bookId));

        // Check for active loans before deletion
        int totalCopies = bookCopyRepository.countByBook(bookId);
        int availableCopies = bookCopyRepository.countAvailableByBook(bookId);
        
        if (totalCopies > availableCopies) {
            throw new IllegalStateException("Cannot delete book with active loans. Please return all copies first.");
        }

        // Delete all historical loans for this book's copies
        loanRepository.deleteByBookId(bookId);
        
        // Delete all reservations for this book
        reservationRepository.deleteByBookId(bookId);

        // Book copies will be deleted via cascade (orphanRemoval) when book is deleted
        bookRepository.delete(book);
    }

    /**
     * Get total number of books.
     */
    public long countAll() {
        return bookRepository.countAll();
    }

    private String normalizeIsbn(String isbn) {
        if (isbn == null) return null;
        return isbn.replaceAll("[\\s-]", "").toUpperCase();
    }
}
