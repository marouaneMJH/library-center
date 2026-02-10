package com.fstm.fstcenter.application.service;

import com.fstm.fstcenter.application.dto.command.AddBookCopyDTO;
import com.fstm.fstcenter.application.dto.filter.BookCopyFilterDTO;
import com.fstm.fstcenter.application.dto.view.BookCopyViewDTO;
import com.fstm.fstcenter.application.mapper.BookCopyMapper;
import com.fstm.fstcenter.application.repository.BookCopyRepository;
import com.fstm.fstcenter.application.repository.BookRepository;
import com.fstm.fstcenter.application.repository.LoanRepository;
import com.fstm.fstcenter.domain.model.Book;
import com.fstm.fstcenter.domain.model.BookCopy;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import com.fstm.fstcenter.application.transaction.Transactional;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Application service for book copy management.
 * Handles copy creation, listing, and availability filtering.
 */
@ApplicationScoped
public class BookCopyService {

    private final BookRepository bookRepository;
    private final BookCopyRepository bookCopyRepository;
    private final LoanRepository loanRepository;
    private final BookCopyMapper bookCopyMapper;

    protected BookCopyService() {
        // CDI proxy constructor
        this.bookRepository = null;
        this.bookCopyRepository = null;
        this.loanRepository = null;
        this.bookCopyMapper = null;
    }

    @Inject
    public BookCopyService(BookRepository bookRepository,
                           BookCopyRepository bookCopyRepository,
                           LoanRepository loanRepository,
                           BookCopyMapper bookCopyMapper) {
        this.bookRepository = bookRepository;
        this.bookCopyRepository = bookCopyRepository;
        this.loanRepository = loanRepository;
        this.bookCopyMapper = bookCopyMapper;
    }

    /**
     * Add copies to a book.
     * 
     * @param dto The copy addition data
     * @return List of created copy views
     * @throws IllegalArgumentException if book not found
     */
    @Transactional
    public List<BookCopyViewDTO> addCopies(@Valid @NotNull AddBookCopyDTO dto) {
        Book book = bookRepository.findById(dto.getBookId())
                .orElseThrow(() -> new IllegalArgumentException("Book not found: " + dto.getBookId()));

        List<BookCopyViewDTO> createdCopies = new ArrayList<>();
        
        for (int i = 0; i < dto.getNumberOfCopies(); i++) {
            BookCopy copy = new BookCopy(book);
            bookCopyRepository.save(copy);
            createdCopies.add(bookCopyMapper.toViewDTO(copy));
        }

        return createdCopies;
    }

    /**
     * Add a single copy to a book.
     * 
     * @param bookId The book ID
     * @return The created copy view
     */
    @Transactional
    public BookCopyViewDTO addCopy(@NotNull UUID bookId) {
        AddBookCopyDTO dto = new AddBookCopyDTO(bookId, 1);
        List<BookCopyViewDTO> copies = addCopies(dto);
        return copies.get(0);
    }

    /**
     * Find a copy by ID.
     * 
     * @param id The copy ID
     * @return The copy view
     * @throws IllegalArgumentException if copy not found
     */
    public BookCopyViewDTO findById(@NotNull UUID id) {
        BookCopy copy = bookCopyRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Book copy not found: " + id));
        return bookCopyMapper.toViewDTO(copy);
    }

    /**
     * Find all copies for a book.
     * 
     * @param bookId The book ID
     * @return List of copy views
     */
    public List<BookCopyViewDTO> findByBook(@NotNull UUID bookId) {
        Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> new IllegalArgumentException("Book not found: " + bookId));

        return bookCopyRepository.findByBook(book).stream()
                .map(bookCopyMapper::toViewDTO)
                .collect(Collectors.toList());
    }

    /**
     * Find available copies for a book.
     * 
     * @param bookId The book ID
     * @return List of available copy views
     */
    public List<BookCopyViewDTO> findAvailableByBook(@NotNull UUID bookId) {
        Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> new IllegalArgumentException("Book not found: " + bookId));

        return bookCopyRepository.findAvailableByBook(book).stream()
                .map(bookCopyMapper::toViewDTO)
                .collect(Collectors.toList());
    }

    /**
     * Search copies using filter criteria.
     * 
     * @param filter The filter criteria
     * @return List of matching copy views
     */
    public List<BookCopyViewDTO> search(@NotNull BookCopyFilterDTO filter) {
        return bookCopyRepository.search(filter).stream()
                .map(bookCopyMapper::toViewDTO)
                .collect(Collectors.toList());
    }

    /**
     * Count copies matching filter criteria.
     * 
     * @param filter The filter criteria
     * @return Number of matching copies
     */
    public long count(@NotNull BookCopyFilterDTO filter) {
        return bookCopyRepository.count(filter);
    }

    /**
     * Count total copies for a book.
     * 
     * @param bookId The book ID
     * @return Total number of copies
     */
    public int countByBook(@NotNull UUID bookId) {
        return bookCopyRepository.countByBook(bookId);
    }

    /**
     * Count available copies for a book.
     * 
     * @param bookId The book ID
     * @return Number of available copies
     */
    public int countAvailableByBook(@NotNull UUID bookId) {
        return bookCopyRepository.countAvailableByBook(bookId);
    }

    /**
     * Delete a book copy.
     * Also deletes all loan history associated with this copy.
     * 
     * @param copyId The copy ID
     * @throws IllegalArgumentException if copy not found
     * @throws IllegalStateException if copy is currently loaned
     */
    @Transactional
    public void deleteCopy(@NotNull UUID copyId) {
        BookCopy copy = bookCopyRepository.findById(copyId)
                .orElseThrow(() -> new IllegalArgumentException("Book copy not found: " + copyId));

        if (!copy.isAvailable()) {
            throw new IllegalStateException("Cannot delete a copy that is currently loaned. Please return it first.");
        }

        // Delete all loan history for this copy
        loanRepository.deleteByBookCopyId(copyId);

        bookCopyRepository.delete(copy);
    }

    /**
     * Get total copies in the system.
     */
    public long countAll() {
        return bookCopyRepository.countAll();
    }

    /**
     * Get total available copies in the system.
     */
    public long countAllAvailable() {
        return bookCopyRepository.countAllAvailable();
    }
}
