package com.fstm.fstcenter.infrastructure.repository;

import com.fstm.fstcenter.application.dto.filter.ReservationFilterDTO;
import com.fstm.fstcenter.application.repository.ReservationRepository;
import com.fstm.fstcenter.domain.model.Book;
import com.fstm.fstcenter.domain.model.Member;
import com.fstm.fstcenter.domain.model.Reservation;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.criteria.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * JPA implementation of ReservationRepository.
 * Uses Criteria API for dynamic filtering.
 */
@ApplicationScoped
public class ReservationRepositoryImpl implements ReservationRepository {

    @Inject
    private EntityManager em;

    @Override
    public Optional<Reservation> findById(UUID id) {
        return Optional.ofNullable(em.find(Reservation.class, id));
    }

    @Override
    public List<Reservation> findPendingByBook(Book book) {
        return em.createQuery(
                "SELECT r FROM Reservation r WHERE r.book = :book AND r.status = :status ORDER BY r.reservationDate",
                Reservation.class
        )
        .setParameter("book", book)
        .setParameter("status", Reservation.Status.PENDING)
        .getResultList();
    }

    @Override
    public Optional<Reservation> findNextPendingByBook(Book book) {
        return em.createQuery(
                "SELECT r FROM Reservation r WHERE r.book = :book AND r.status = :status ORDER BY r.reservationDate",
                Reservation.class
        )
        .setParameter("book", book)
        .setParameter("status", Reservation.Status.PENDING)
        .setMaxResults(1)
        .getResultStream()
        .findFirst();
    }

    @Override
    public List<Reservation> findByMember(Member member) {
        return em.createQuery(
                "SELECT r FROM Reservation r WHERE r.member = :member ORDER BY r.reservationDate DESC",
                Reservation.class
        )
        .setParameter("member", member)
        .getResultList();
    }

    @Override
    public List<Reservation> findActiveByMember(Member member) {
        return em.createQuery(
                "SELECT r FROM Reservation r WHERE r.member = :member AND r.status IN :statuses ORDER BY r.reservationDate",
                Reservation.class
        )
        .setParameter("member", member)
        .setParameter("statuses", List.of(Reservation.Status.PENDING, Reservation.Status.READY))
        .getResultList();
    }

    @Override
    public List<Reservation> search(ReservationFilterDTO filter) {
        CriteriaBuilder cb = em.getCriteriaBuilder();
        CriteriaQuery<Reservation> cq = cb.createQuery(Reservation.class);
        Root<Reservation> reservation = cq.from(Reservation.class);
        Join<Reservation, Member> memberJoin = reservation.join("member", JoinType.LEFT);
        Join<Reservation, Book> bookJoin = reservation.join("book", JoinType.LEFT);

        List<Predicate> predicates = buildPredicates(cb, reservation, memberJoin, bookJoin, filter);

        if (!predicates.isEmpty()) {
            cq.where(cb.and(predicates.toArray(new Predicate[0])));
        }

        cq.orderBy(cb.desc(reservation.get("reservationDate")));

        return em.createQuery(cq)
                .setFirstResult(filter.getOffset())
                .setMaxResults(filter.getPageSize())
                .getResultList();
    }

    @Override
    public long count(ReservationFilterDTO filter) {
        CriteriaBuilder cb = em.getCriteriaBuilder();
        CriteriaQuery<Long> cq = cb.createQuery(Long.class);
        Root<Reservation> reservation = cq.from(Reservation.class);
        Join<Reservation, Member> memberJoin = reservation.join("member", JoinType.LEFT);
        Join<Reservation, Book> bookJoin = reservation.join("book", JoinType.LEFT);

        List<Predicate> predicates = buildPredicates(cb, reservation, memberJoin, bookJoin, filter);

        cq.select(cb.count(reservation));

        if (!predicates.isEmpty()) {
            cq.where(cb.and(predicates.toArray(new Predicate[0])));
        }

        return em.createQuery(cq).getSingleResult();
    }

    @Override
    public long countPending() {
        return em.createQuery(
                "SELECT COUNT(r) FROM Reservation r WHERE r.status = :status",
                Long.class
        )
        .setParameter("status", Reservation.Status.PENDING)
        .getSingleResult();
    }

    @Override
    public boolean existsPendingByMemberAndBook(Member member, Book book) {
        Long count = em.createQuery(
                "SELECT COUNT(r) FROM Reservation r WHERE r.member = :member AND r.book = :book AND r.status = :status",
                Long.class
        )
        .setParameter("member", member)
        .setParameter("book", book)
        .setParameter("status", Reservation.Status.PENDING)
        .getSingleResult();
        return count > 0;
    }

    @Override
    public int getQueuePosition(Reservation reservation) {
        Long position = em.createQuery(
                "SELECT COUNT(r) FROM Reservation r WHERE r.book = :book AND r.status = :status AND r.reservationDate < :date",
                Long.class
        )
        .setParameter("book", reservation.getBook())
        .setParameter("status", Reservation.Status.PENDING)
        .setParameter("date", reservation.getReservationDate())
        .getSingleResult();
        return position.intValue() + 1;
    }

    @Override
    public void save(Reservation reservation) {
        if (em.contains(reservation)) {
            em.merge(reservation);
        } else if (findById(reservation.getId()).isPresent()) {
            em.merge(reservation);
        } else {
            em.persist(reservation);
        }
    }

    @Override
    public void delete(Reservation reservation) {
        Reservation managed = em.contains(reservation) ? reservation : em.merge(reservation);
        em.remove(managed);
    }

    /**
     * Build Criteria predicates from filter.
     */
    private List<Predicate> buildPredicates(CriteriaBuilder cb, Root<Reservation> reservation,
                                             Join<Reservation, Member> memberJoin,
                                             Join<Reservation, Book> bookJoin,
                                             ReservationFilterDTO filter) {
        List<Predicate> predicates = new ArrayList<>();

        if (filter.getMemberId() != null) {
            predicates.add(cb.equal(memberJoin.get("id"), filter.getMemberId()));
        }

        if (filter.getMemberName() != null && !filter.getMemberName().isBlank()) {
            predicates.add(cb.like(
                    cb.lower(memberJoin.get("fullName")),
                    "%" + filter.getMemberName().toLowerCase() + "%"
            ));
        }

        if (filter.getBookId() != null) {
            predicates.add(cb.equal(bookJoin.get("id"), filter.getBookId()));
        }

        if (filter.getBookTitle() != null && !filter.getBookTitle().isBlank()) {
            predicates.add(cb.like(
                    cb.lower(bookJoin.get("title")),
                    "%" + filter.getBookTitle().toLowerCase() + "%"
            ));
        }

        switch (filter.getStatus()) {
            case PENDING:
                predicates.add(cb.equal(reservation.get("status"), Reservation.Status.PENDING));
                break;
            case READY:
                predicates.add(cb.equal(reservation.get("status"), Reservation.Status.READY));
                break;
            case FULFILLED:
                predicates.add(cb.equal(reservation.get("status"), Reservation.Status.FULFILLED));
                break;
            case CANCELLED:
                predicates.add(cb.equal(reservation.get("status"), Reservation.Status.CANCELLED));
                break;
            case EXPIRED:
                predicates.add(cb.equal(reservation.get("status"), Reservation.Status.EXPIRED));
                break;
            case ALL:
            default:
                break;
        }

        return predicates;
    }

    @Override
    public int deleteByMemberId(UUID memberId) {
        return em.createQuery(
                "DELETE FROM Reservation r WHERE r.member.id = :memberId"
        )
        .setParameter("memberId", memberId)
        .executeUpdate();
    }

    @Override
    public int deleteByBookId(UUID bookId) {
        return em.createQuery(
                "DELETE FROM Reservation r WHERE r.book.id = :bookId"
        )
        .setParameter("bookId", bookId)
        .executeUpdate();
    }
}
