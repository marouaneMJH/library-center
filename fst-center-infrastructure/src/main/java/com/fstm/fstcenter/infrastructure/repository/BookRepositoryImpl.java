package com.fstm.fstcenter.infrastructure.repository;

import com.fstm.fstcenter.application.repository.BookRepository;
import com.fstm.fstcenter.domain.model.Book;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

import java.util.Optional;
import java.util.UUID;

@ApplicationScoped
public class BookRepositoryImpl implements BookRepository {

    @PersistenceContext
    private EntityManager em;

    @Override
    public Optional<Book> findById(UUID id) {
        return Optional.ofNullable(em.find(Book.class, id));
    }

    @Override
    public Optional<Book> findByIsbn(String isbn) {
        return em.createQuery(
                "select b from Book b where b.isbn = :isbn",
                Book.class
        )
        .setParameter("isbn", isbn)
        .getResultStream()
        .findFirst();
    }

    @Override
    public void save(Book book) {
        em.persist(book);
    }
}
