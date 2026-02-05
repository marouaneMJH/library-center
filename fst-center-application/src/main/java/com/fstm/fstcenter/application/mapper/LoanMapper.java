package com.fstm.fstcenter.application.mapper;

import com.fstm.fstcenter.application.dto.view.LoanViewDTO;
import com.fstm.fstcenter.domain.model.BookCopy;
import com.fstm.fstcenter.domain.model.Loan;
import com.fstm.fstcenter.domain.model.Member;

import jakarta.enterprise.context.ApplicationScoped;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/**
 * Mapper for Loan entity to/from DTOs.
 */
@ApplicationScoped
public class LoanMapper {

    /**
     * Converts a Loan entity to a LoanViewDTO.
     */
    public LoanViewDTO toViewDTO(Loan loan) {
        if (loan == null) {
            return null;
        }

        Member member = loan.getMember();
        BookCopy copy = loan.getBookCopy();

        int daysOverdue = 0;
        boolean overdue = loan.isOverdue();
        if (overdue) {
            daysOverdue = (int) ChronoUnit.DAYS.between(loan.getDueDate(), LocalDate.now());
        }

        return new LoanViewDTO(
                loan.getId(),
                member.getId(),
                member.getFullName(),
                member.legalNumber(),
                copy.getId(),
                copy.getBook().getId(),
                copy.getBook().getTitle(),
                copy.getBook().getIsbn(),
                loan.getLoanDate(),
                loan.getDueDate(),
                loan.getReturnDate(),
                loan.isActive(),
                overdue,
                daysOverdue
        );
    }
}
