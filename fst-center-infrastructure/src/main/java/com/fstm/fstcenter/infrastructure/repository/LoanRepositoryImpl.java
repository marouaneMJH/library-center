package com.fstm.fstcenter.infrastructure.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import com.fstm.fstcenter.application.repository.LoanRepository;
import com.fstm.fstcenter.domain.model.Loan;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

@ApplicationScoped
public class LoanRepositoryImpl implements LoanRepository {

    @PersistenceContext
    private EntityManager em;

    @Override
    public Optional<Loan> findById(UUID id) {
        return Optional.ofNullable(em.find(Loan.class, id));
    }

    @Override
    public List<Loan> findActiveLoans() {
        return em.createQuery(
                "select l from Loan l where l.returnDate is null",
                Loan.class
        ).getResultList();
    }

    @Override
    public void save(Loan loan) {
        em.persist(loan);
    }
}

