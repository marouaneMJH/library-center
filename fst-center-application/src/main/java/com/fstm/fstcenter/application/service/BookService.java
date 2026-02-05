package com.fstm.fstcenter.application.service;

import com.fstm.fstcenter.application.repository.BookRepository;
import com.fstm.fstcenter.domain.model.Book;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

import java.util.List;
import java.util.UUID;

@ApplicationScoped
public class BookService {

    private BookRepository bookRepository;

    // No-args constructor required by CDI
    protected BookService() {
    }

    @Inject
    public BookService(BookRepository bookRepository) {
        this.bookRepository = bookRepository;
    }

    @Transactional
    public Book createBook(String isbn, String title, String author) {

        // Basic business rule: ISBN must be unique
        bookRepository.findByIsbn(isbn).ifPresent(b -> {
            throw new IllegalStateException("Book with this ISBN already exists");
        });

        Book book = new Book(isbn, title, author);
        bookRepository.save(book);
        return book;
    }

    public Book findById(UUID id) {
        return bookRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Book not found"));
    }


    public List<Book> findAll() {
        return bookRepository.findAllBooks();
    }

    @Transactional
    public void deleteBook(UUID bookId) {
        Book book = findById(bookId);
        bookRepository.delete(book);
    }
}
