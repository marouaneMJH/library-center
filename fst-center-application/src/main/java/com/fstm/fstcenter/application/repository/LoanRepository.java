package com.fstm.fstcenter.application.repository;

import com.fstm.fstcenter.domain.model.Loan;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface LoanRepository {

    Optional<Loan> findById(UUID id);

    List<Loan> findActiveLoans();

    void save(Loan loan);
}
