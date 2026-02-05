package com.fstm.fstcenter.infrastructure.repository;

import com.fstm.fstcenter.application.dto.filter.MemberFilterDTO;
import com.fstm.fstcenter.application.repository.MemberRepository;
import com.fstm.fstcenter.domain.model.Loan;
import com.fstm.fstcenter.domain.model.Member;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.criteria.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * JPA implementation of MemberRepository.
 * Uses Criteria API for dynamic filtering.
 */
@ApplicationScoped
public class MemberRepositoryImpl implements MemberRepository {

    @PersistenceContext
    private EntityManager em;

    @Override
    public Optional<Member> findById(UUID id) {
        return Optional.ofNullable(em.find(Member.class, id));
    }

    @Override
    public Optional<Member> findByLegalNumber(String legalNumber) {
        return em.createQuery(
                "SELECT m FROM Member m WHERE UPPER(m.legalNumber) = UPPER(:ln)",
                Member.class
        )
        .setParameter("ln", legalNumber)
        .getResultStream()
        .findFirst();
    }

    @Override
    public List<Member> findAll() {
        return em.createQuery("SELECT m FROM Member m ORDER BY m.fullName", Member.class)
                .getResultList();
    }

    @Override
    public List<Member> search(MemberFilterDTO filter) {
        CriteriaBuilder cb = em.getCriteriaBuilder();
        CriteriaQuery<Member> cq = cb.createQuery(Member.class);
        Root<Member> member = cq.from(Member.class);

        List<Predicate> predicates = buildPredicates(cb, cq, member, filter);

        if (!predicates.isEmpty()) {
            cq.where(cb.and(predicates.toArray(new Predicate[0])));
        }

        cq.orderBy(cb.asc(member.get("fullName")));

        return em.createQuery(cq)
                .setFirstResult(filter.getOffset())
                .setMaxResults(filter.getPageSize())
                .getResultList();
    }

    @Override
    public long count(MemberFilterDTO filter) {
        CriteriaBuilder cb = em.getCriteriaBuilder();
        CriteriaQuery<Long> cq = cb.createQuery(Long.class);
        Root<Member> member = cq.from(Member.class);

        List<Predicate> predicates = buildPredicates(cb, cq, member, filter);

        cq.select(cb.count(member));

        if (!predicates.isEmpty()) {
            cq.where(cb.and(predicates.toArray(new Predicate[0])));
        }

        return em.createQuery(cq).getSingleResult();
    }

    @Override
    public long countAll() {
        return em.createQuery("SELECT COUNT(m) FROM Member m", Long.class)
                .getSingleResult();
    }

    @Override
    public void save(Member member) {
        if (em.contains(member)) {
            em.merge(member);
        } else if (findById(member.getId()).isPresent()) {
            em.merge(member);
        } else {
            em.persist(member);
        }
    }

    @Override
    public void delete(Member member) {
        Member managedMember = em.contains(member) ? member : em.merge(member);
        em.remove(managedMember);
    }

    @Override
    public boolean existsByLegalNumber(String legalNumber) {
        Long count = em.createQuery(
                "SELECT COUNT(m) FROM Member m WHERE UPPER(m.legalNumber) = UPPER(:ln)",
                Long.class
        )
        .setParameter("ln", legalNumber)
        .getSingleResult();
        return count > 0;
    }

    /**
     * Build Criteria predicates from filter.
     */
    private <T> List<Predicate> buildPredicates(CriteriaBuilder cb, CriteriaQuery<T> cq,
                                                 Root<Member> member, MemberFilterDTO filter) {
        List<Predicate> predicates = new ArrayList<>();

        if (filter.getFullName() != null && !filter.getFullName().isBlank()) {
            predicates.add(cb.like(
                    cb.lower(member.get("fullName")),
                    "%" + filter.getFullName().toLowerCase() + "%"
            ));
        }

        if (filter.getLegalNumber() != null && !filter.getLegalNumber().isBlank()) {
            predicates.add(cb.like(
                    cb.lower(member.get("legalNumber")),
                    "%" + filter.getLegalNumber().toLowerCase() + "%"
            ));
        }

        // Filter members with active loans
        if (filter.getHasActiveLoans() != null && filter.getHasActiveLoans()) {
            Subquery<Long> loanSubquery = cq.subquery(Long.class);
            Root<Loan> loanRoot = loanSubquery.from(Loan.class);
            loanSubquery.select(cb.count(loanRoot));
            loanSubquery.where(
                    cb.equal(loanRoot.get("member"), member),
                    cb.isNull(loanRoot.get("returnDate"))
            );
            predicates.add(cb.greaterThan(loanSubquery, 0L));
        }

        // Filter members with overdue loans
        if (filter.getHasOverdueLoans() != null && filter.getHasOverdueLoans()) {
            Subquery<Long> overdueSubquery = cq.subquery(Long.class);
            Root<Loan> loanRoot = overdueSubquery.from(Loan.class);
            overdueSubquery.select(cb.count(loanRoot));
            overdueSubquery.where(
                    cb.equal(loanRoot.get("member"), member),
                    cb.isNull(loanRoot.get("returnDate")),
                    cb.lessThan(loanRoot.get("dueDate"), LocalDate.now())
            );
            predicates.add(cb.greaterThan(overdueSubquery, 0L));
        }

        return predicates;
    }
}
