package com.fstm.fstcenter.application.repository;

import com.fstm.fstcenter.domain.model.Book;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface BookRepository {
    Optional<Book> findById(UUID id);

    Optional<Book> findByIsbn(String isbn);

    List<Book> findAllBooks();

    void save(Book book);

    void delete(Book book);

}