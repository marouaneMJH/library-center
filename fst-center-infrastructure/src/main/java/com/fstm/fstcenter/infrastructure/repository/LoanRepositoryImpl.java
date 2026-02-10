package com.fstm.fstcenter.infrastructure.repository;

import com.fstm.fstcenter.application.dto.filter.LoanFilterDTO;
import com.fstm.fstcenter.application.repository.LoanRepository;
import com.fstm.fstcenter.domain.model.Book;
import com.fstm.fstcenter.domain.model.BookCopy;
import com.fstm.fstcenter.domain.model.Loan;
import com.fstm.fstcenter.domain.model.Member;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.criteria.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * JPA implementation of LoanRepository.
 * Uses Criteria API for dynamic filtering.
 */
@ApplicationScoped
public class LoanRepositoryImpl implements LoanRepository {

    @Inject
    private EntityManager em;

    @Override
    public Optional<Loan> findById(UUID id) {
        return Optional.ofNullable(em.find(Loan.class, id));
    }

    @Override
    public List<Loan> findActiveLoans() {
        return em.createQuery(
                "SELECT l FROM Loan l WHERE l.returnDate IS NULL ORDER BY l.dueDate",
                Loan.class
        ).getResultList();
    }

    @Override
    public List<Loan> findOverdueLoans() {
        return em.createQuery(
                "SELECT l FROM Loan l WHERE l.returnDate IS NULL AND l.dueDate < :today ORDER BY l.dueDate",
                Loan.class
        )
        .setParameter("today", LocalDate.now())
        .getResultList();
    }

    @Override
    public List<Loan> findActiveLoansByMember(Member member) {
        return em.createQuery(
                "SELECT l FROM Loan l WHERE l.member = :member AND l.returnDate IS NULL ORDER BY l.dueDate",
                Loan.class
        )
        .setParameter("member", member)
        .getResultList();
    }

    @Override
    public List<Loan> findByMember(Member member) {
        return em.createQuery(
                "SELECT l FROM Loan l WHERE l.member = :member ORDER BY l.loanDate DESC",
                Loan.class
        )
        .setParameter("member", member)
        .getResultList();
    }

    @Override
    public List<Loan> search(LoanFilterDTO filter) {
        CriteriaBuilder cb = em.getCriteriaBuilder();
        CriteriaQuery<Loan> cq = cb.createQuery(Loan.class);
        Root<Loan> loan = cq.from(Loan.class);

        // Join to access member and book details for filtering
        Join<Loan, Member> memberJoin = loan.join("member", JoinType.LEFT);
        Join<Loan, BookCopy> copyJoin = loan.join("bookCopy", JoinType.LEFT);
        Join<BookCopy, Book> bookJoin = copyJoin.join("book", JoinType.LEFT);

        List<Predicate> predicates = buildPredicates(cb, loan, memberJoin, bookJoin, filter);

        if (!predicates.isEmpty()) {
            cq.where(cb.and(predicates.toArray(new Predicate[0])));
        }

        cq.orderBy(cb.desc(loan.get("loanDate")));

        return em.createQuery(cq)
                .setFirstResult(filter.getOffset())
                .setMaxResults(filter.getPageSize())
                .getResultList();
    }

    @Override
    public long count(LoanFilterDTO filter) {
        CriteriaBuilder cb = em.getCriteriaBuilder();
        CriteriaQuery<Long> cq = cb.createQuery(Long.class);
        Root<Loan> loan = cq.from(Loan.class);

        Join<Loan, Member> memberJoin = loan.join("member", JoinType.LEFT);
        Join<Loan, BookCopy> copyJoin = loan.join("bookCopy", JoinType.LEFT);
        Join<BookCopy, Book> bookJoin = copyJoin.join("book", JoinType.LEFT);

        List<Predicate> predicates = buildPredicates(cb, loan, memberJoin, bookJoin, filter);

        cq.select(cb.count(loan));

        if (!predicates.isEmpty()) {
            cq.where(cb.and(predicates.toArray(new Predicate[0])));
        }

        return em.createQuery(cq).getSingleResult();
    }

    @Override
    public int countActiveLoansByMember(UUID memberId) {
        Long count = em.createQuery(
                "SELECT COUNT(l) FROM Loan l WHERE l.member.id = :memberId AND l.returnDate IS NULL",
                Long.class
        )
        .setParameter("memberId", memberId)
        .getSingleResult();
        return count.intValue();
    }

    @Override
    public int countOverdueLoansByMember(UUID memberId) {
        Long count = em.createQuery(
                "SELECT COUNT(l) FROM Loan l WHERE l.member.id = :memberId AND l.returnDate IS NULL AND l.dueDate < :today",
                Long.class
        )
        .setParameter("memberId", memberId)
        .setParameter("today", LocalDate.now())
        .getSingleResult();
        return count.intValue();
    }

    @Override
    public long countActiveLoans() {
        return em.createQuery(
                "SELECT COUNT(l) FROM Loan l WHERE l.returnDate IS NULL",
                Long.class
        ).getSingleResult();
    }

    @Override
    public long countOverdueLoans() {
        return em.createQuery(
                "SELECT COUNT(l) FROM Loan l WHERE l.returnDate IS NULL AND l.dueDate < :today",
                Long.class
        )
        .setParameter("today", LocalDate.now())
        .getSingleResult();
    }

    @Override
    public void save(Loan loan) {
        if (em.contains(loan)) {
            em.merge(loan);
        } else if (findById(loan.getId()).isPresent()) {
            em.merge(loan);
        } else {
            em.persist(loan);
        }
    }

    /**
     * Build Criteria predicates from filter.
     */
    private List<Predicate> buildPredicates(CriteriaBuilder cb,
                                            Root<Loan> loan,
                                            Join<Loan, Member> memberJoin,
                                            Join<BookCopy, Book> bookJoin,
                                            LoanFilterDTO filter) {

        List<Predicate> predicates = new ArrayList<>();

        boolean useKeyword = filter.getKeyword() != null && !filter.getKeyword().isBlank();

        // Global keyword search (member OR book)
        if (useKeyword) {
            String pattern = "%" + filter.getKeyword().toLowerCase() + "%";

            Predicate keywordPredicate = cb.or(
                    cb.like(cb.lower(memberJoin.get("fullName")), pattern),
                    cb.like(cb.lower(bookJoin.get("title")), pattern)
            );

            predicates.add(keywordPredicate);
        }

        // Structured filters (only if keyword not used)
        if (!useKeyword) {

            // Filter by member ID
            if (filter.getMemberId() != null) {
                predicates.add(cb.equal(memberJoin.get("id"), filter.getMemberId()));
            }

            // Filter by member name
            if (filter.getMemberName() != null && !filter.getMemberName().isBlank()) {
                predicates.add(cb.like(
                        cb.lower(memberJoin.get("fullName")),
                        "%" + filter.getMemberName().toLowerCase() + "%"
                ));
            }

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
        }

        // Status filter
        switch (filter.getStatus()) {
            case ACTIVE:
                predicates.add(cb.isNull(loan.get("returnDate")));
                break;
            case OVERDUE:
                predicates.add(cb.isNull(loan.get("returnDate")));
                predicates.add(cb.lessThan(loan.get("dueDate"), LocalDate.now()));
                break;
            case RETURNED:
                predicates.add(cb.isNotNull(loan.get("returnDate")));
                break;
            case ALL:
            default:
                break;
        }

        // Loan date range
        if (filter.getLoanDateFrom() != null) {
            predicates.add(cb.greaterThanOrEqualTo(
                    loan.get("loanDate"),
                    filter.getLoanDateFrom()
            ));
        }

        if (filter.getLoanDateTo() != null) {
            predicates.add(cb.lessThanOrEqualTo(
                    loan.get("loanDate"),
                    filter.getLoanDateTo()
            ));
        }

        // Due date range
        if (filter.getDueDateFrom() != null) {
            predicates.add(cb.greaterThanOrEqualTo(
                    loan.get("dueDate"),
                    filter.getDueDateFrom()
            ));
        }

        if (filter.getDueDateTo() != null) {
            predicates.add(cb.lessThanOrEqualTo(
                    loan.get("dueDate"),
                    filter.getDueDateTo()
            ));
        }

        return predicates;
    }

    @Override
    public int deleteByMemberId(UUID memberId) {
        return em.createQuery(
                "DELETE FROM Loan l WHERE l.member.id = :memberId"
        )
        .setParameter("memberId", memberId)
        .executeUpdate();
    }

    @Override
    public int deleteByBookId(UUID bookId) {
        return em.createQuery(
                "DELETE FROM Loan l WHERE l.bookCopy.book.id = :bookId"
        )
        .setParameter("bookId", bookId)
        .executeUpdate();
    }

    @Override
    public int deleteByBookCopyId(UUID copyId) {
        return em.createQuery(
                "DELETE FROM Loan l WHERE l.bookCopy.id = :copyId"
        )
        .setParameter("copyId", copyId)
        .executeUpdate();
    }
}

