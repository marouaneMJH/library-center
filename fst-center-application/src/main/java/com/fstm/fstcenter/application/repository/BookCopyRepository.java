package com.fstm.fstcenter.application.repository;

import com.fstm.fstcenter.domain.model.Book;
import com.fstm.fstcenter.domain.model.BookCopy;

import java.util.Optional;
import java.util.UUID;

public interface BookCopyRepository {

    Optional<BookCopy> findById(UUID id);

    Optional<BookCopy> findFirstAvailableByBook(Book book);

    void save(BookCopy bookCopy);
}
