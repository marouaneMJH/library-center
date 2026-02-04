package com.fstm.fstcenter.infrastructure.repository;

import com.fstm.fstcenter.application.repository.BookCopyRepository;
import com.fstm.fstcenter.domain.model.Book;
import com.fstm.fstcenter.domain.model.BookCopy;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

import java.util.Optional;
import java.util.UUID;

@ApplicationScoped
public class BookCopyRepositoryImpl implements BookCopyRepository {

    @PersistenceContext
    private EntityManager em;

    @Override
    public Optional<BookCopy> findById(UUID id) {
        return Optional.ofNullable(em.find(BookCopy.class, id));
    }

    @Override
    public Optional<BookCopy> findFirstAvailableByBook(Book book) {
        return em.createQuery(
                "select bc from BookCopy bc " +
                "where bc.book = :book and bc.status = :status",
                BookCopy.class
        )
        .setParameter("book", book)
        .setParameter("status", BookCopy.Status.AVAILABLE)
        .setMaxResults(1)
        .getResultStream()
        .findFirst();
    }

    @Override
    public void save(BookCopy bookCopy) {
        em.persist(bookCopy);
    }
}
