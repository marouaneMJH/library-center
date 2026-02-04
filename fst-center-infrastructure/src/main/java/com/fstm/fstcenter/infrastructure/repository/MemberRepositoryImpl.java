package com.fstm.fstcenter.infrastructure.repository;

import com.fstm.fstcenter.application.repository.MemberRepository;
import com.fstm.fstcenter.domain.model.Member;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

import java.util.Optional;
import java.util.UUID;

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
                "select m from Member m where m.legalNumber = :sn",
                Member.class
        )
        .setParameter("sn", legalNumber)
        .getResultStream()
        .findFirst();
    }

    @Override
    public void save(Member member) {
        em.persist(member);
    }
}
