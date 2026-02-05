package com.fstm.fstcenter.infrastructure.repository;

import com.fstm.fstcenter.application.dto.filter.BookCopyFilterDTO;
import com.fstm.fstcenter.application.repository.BookCopyRepository;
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
 * JPA implementation of BookCopyRepository.
 * Uses Criteria API for dynamic filtering.
 */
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
                "SELECT bc FROM BookCopy bc WHERE bc.book = :book AND bc.status = :status",
                BookCopy.class
        )
        .setParameter("book", book)
        .setParameter("status", BookCopy.Status.AVAILABLE)
        .setMaxResults(1)
        .getResultStream()
        .findFirst();
    }

    @Override
    public List<BookCopy> findByBook(Book book) {
        return em.createQuery(
                "SELECT bc FROM BookCopy bc WHERE bc.book = :book ORDER BY bc.status",
                BookCopy.class
        )
        .setParameter("book", book)
        .getResultList();
    }

    @Override
    public List<BookCopy> findAvailableByBook(Book book) {
        return em.createQuery(
                "SELECT bc FROM BookCopy bc WHERE bc.book = :book AND bc.status = :status",
                BookCopy.class
        )
        .setParameter("book", book)
        .setParameter("status", BookCopy.Status.AVAILABLE)
        .getResultList();
    }

    @Override
    public List<BookCopy> search(BookCopyFilterDTO filter) {
        CriteriaBuilder cb = em.getCriteriaBuilder();
        CriteriaQuery<BookCopy> cq = cb.createQuery(BookCopy.class);
        Root<BookCopy> copy = cq.from(BookCopy.class);
        Join<BookCopy, Book> bookJoin = copy.join("book", JoinType.LEFT);

        List<Predicate> predicates = buildPredicates(cb, copy, bookJoin, filter);

        if (!predicates.isEmpty()) {
            cq.where(cb.and(predicates.toArray(new Predicate[0])));
        }

        cq.orderBy(cb.asc(bookJoin.get("title")), cb.asc(copy.get("status")));

        return em.createQuery(cq)
                .setFirstResult(filter.getOffset())
                .setMaxResults(filter.getPageSize())
                .getResultList();
    }

    @Override
    public long count(BookCopyFilterDTO filter) {
        CriteriaBuilder cb = em.getCriteriaBuilder();
        CriteriaQuery<Long> cq = cb.createQuery(Long.class);
        Root<BookCopy> copy = cq.from(BookCopy.class);
        Join<BookCopy, Book> bookJoin = copy.join("book", JoinType.LEFT);

        List<Predicate> predicates = buildPredicates(cb, copy, bookJoin, filter);

        cq.select(cb.count(copy));

        if (!predicates.isEmpty()) {
            cq.where(cb.and(predicates.toArray(new Predicate[0])));
        }

        return em.createQuery(cq).getSingleResult();
    }

    @Override
    public int countByBook(UUID bookId) {
        Long count = em.createQuery(
                "SELECT COUNT(bc) FROM BookCopy bc WHERE bc.book.id = :bookId",
                Long.class
        )
        .setParameter("bookId", bookId)
        .getSingleResult();
        return count.intValue();
    }

    @Override
    public int countAvailableByBook(UUID bookId) {
        Long count = em.createQuery(
                "SELECT COUNT(bc) FROM BookCopy bc WHERE bc.book.id = :bookId AND bc.status = :status",
                Long.class
        )
        .setParameter("bookId", bookId)
        .setParameter("status", BookCopy.Status.AVAILABLE)
        .getSingleResult();
        return count.intValue();
    }

    @Override
    public long countAll() {
        return em.createQuery("SELECT COUNT(bc) FROM BookCopy bc", Long.class)
                .getSingleResult();
    }

    @Override
    public long countAllAvailable() {
        return em.createQuery(
                "SELECT COUNT(bc) FROM BookCopy bc WHERE bc.status = :status",
                Long.class
        )
        .setParameter("status", BookCopy.Status.AVAILABLE)
        .getSingleResult();
    }

    @Override
    public void save(BookCopy bookCopy) {
        if (em.contains(bookCopy)) {
            em.merge(bookCopy);
        } else if (findById(bookCopy.getId()).isPresent()) {
            em.merge(bookCopy);
        } else {
            em.persist(bookCopy);
        }
    }

    @Override
    public void delete(BookCopy bookCopy) {
        BookCopy managedCopy = em.contains(bookCopy) ? bookCopy : em.merge(bookCopy);
        em.remove(managedCopy);
    }

    /**
     * Build Criteria predicates from filter.
     */
    private List<Predicate> buildPredicates(CriteriaBuilder cb, Root<BookCopy> copy,
                                             Join<BookCopy, Book> bookJoin,
                                             BookCopyFilterDTO filter) {
        List<Predicate> predicates = new ArrayList<>();

        // Filter by book ID
        if (filter.getBookId() != null) {
            predicates.add(cb.equal(bookJoin.get("id"), filter.getBookId()));
        }

        // Filter by book title
        if (filter.getBookTitle() != null && !filter.getBookTitle().isBlank()) {
            predicates.add(cb.like(
                    cb.lower(bookJoin.get("title")),
                    "%" + filter.getBookTitle().toLowerCase() + "%"
            ));
        }

        // Filter by book ISBN
        if (filter.getBookIsbn() != null && !filter.getBookIsbn().isBlank()) {
            predicates.add(cb.like(
                    cb.lower(bookJoin.get("isbn")),
                    "%" + filter.getBookIsbn().toLowerCase() + "%"
            ));
        }

        // Filter by status
        switch (filter.getStatus()) {
            case AVAILABLE:
                predicates.add(cb.equal(copy.get("status"), BookCopy.Status.AVAILABLE));
                break;
            case LOANED:
                predicates.add(cb.equal(copy.get("status"), BookCopy.Status.LOANED));
                break;
            case ALL:
            default:
                // No status filter
                break;
        }

        return predicates;
    }
}
