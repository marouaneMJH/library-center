package com.fstm.fstcenter.infrastructure.repository;

import com.fstm.fstcenter.application.dto.filter.BookFilterDTO;
import com.fstm.fstcenter.application.repository.BookRepository;
import com.fstm.fstcenter.domain.model.Book;
import com.fstm.fstcenter.domain.model.BookCopy;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.criteria.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * JPA implementation of BookRepository.
 * Uses Criteria API for dynamic filtering.
 */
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
                "SELECT b FROM Book b WHERE UPPER(b.isbn) = UPPER(:isbn)",
                Book.class
        )
        .setParameter("isbn", isbn)
        .getResultStream()
        .findFirst();
    }

    @Override
    public List<Book> findAll() {
        return em.createQuery("SELECT b FROM Book b ORDER BY b.title", Book.class)
                .getResultList();
    }

    @Override
    public List<Book> search(BookFilterDTO filter) {
        CriteriaBuilder cb = em.getCriteriaBuilder();
        CriteriaQuery<Book> cq = cb.createQuery(Book.class);
        Root<Book> book = cq.from(Book.class);

        List<Predicate> predicates = buildPredicates(cb, book, filter);

        if (!predicates.isEmpty()) {
            cq.where(cb.and(predicates.toArray(new Predicate[0])));
        }

        cq.orderBy(cb.asc(book.get("title")));

        return em.createQuery(cq)
                .setFirstResult(filter.getOffset())
                .setMaxResults(filter.getPageSize())
                .getResultList();
    }

    @Override
    public long count(BookFilterDTO filter) {
        CriteriaBuilder cb = em.getCriteriaBuilder();
        CriteriaQuery<Long> cq = cb.createQuery(Long.class);
        Root<Book> book = cq.from(Book.class);

        List<Predicate> predicates = buildPredicates(cb, book, filter);

        cq.select(cb.count(book));

        if (!predicates.isEmpty()) {
            cq.where(cb.and(predicates.toArray(new Predicate[0])));
        }

        return em.createQuery(cq).getSingleResult();
    }

    @Override
    public long countAll() {
        return em.createQuery("SELECT COUNT(b) FROM Book b", Long.class)
                .getSingleResult();
    }

    @Override
    public void save(Book book) {
        if (em.contains(book)) {
            em.merge(book);
        } else if (findById(book.getId()).isPresent()) {
            em.merge(book);
        } else {
            em.persist(book);
        }
    }

    @Override
    public void delete(Book book) {
        Book managedBook = em.contains(book) ? book : em.merge(book);
        em.remove(managedBook);
    }

    @Override
    public boolean existsByIsbn(String isbn) {
        Long count = em.createQuery(
                "SELECT COUNT(b) FROM Book b WHERE UPPER(b.isbn) = UPPER(:isbn)",
                Long.class
        )
        .setParameter("isbn", isbn)
        .getSingleResult();
        return count > 0;
    }

    /**
     * Build Criteria predicates from filter.
     */
    private List<Predicate> buildPredicates(CriteriaBuilder cb, Root<Book> book, BookFilterDTO filter) {
        List<Predicate> predicates = new ArrayList<>();

        if (filter.getTitle() != null && !filter.getTitle().isBlank()) {
            predicates.add(cb.like(
                    cb.lower(book.get("title")),
                    "%" + filter.getTitle().toLowerCase() + "%"
            ));
        }

        if (filter.getAuthor() != null && !filter.getAuthor().isBlank()) {
            predicates.add(cb.like(
                    cb.lower(book.get("author")),
                    "%" + filter.getAuthor().toLowerCase() + "%"
            ));
        }

        if (filter.getIsbn() != null && !filter.getIsbn().isBlank()) {
            predicates.add(cb.like(
                    cb.lower(book.get("isbn")),
                    "%" + filter.getIsbn().toLowerCase() + "%"
            ));
        }

        // Filter by availability requires a subquery
        if (filter.getAvailable() != null && filter.getAvailable()) {
            Subquery<Long> availableSubquery = cb.createQuery().subquery(Long.class);
            Root<BookCopy> copyRoot = availableSubquery.from(BookCopy.class);
            availableSubquery.select(cb.count(copyRoot));
            availableSubquery.where(
                    cb.equal(copyRoot.get("book"), book),
                    cb.equal(copyRoot.get("status"), BookCopy.Status.AVAILABLE)
            );
            predicates.add(cb.greaterThan(availableSubquery, 0L));
        }

        return predicates;
    }
}
