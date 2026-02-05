package com.fstm.fstcenter.application.dto.command;

import jakarta.validation.constraints.NotNull;

import java.io.Serializable;
import java.util.UUID;

/**
 * Command DTO for returning a borrowed book.
 */
public class ReturnBookDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    @NotNull(message = "Loan ID is required")
    private UUID loanId;

    public ReturnBookDTO() {
    }

    public ReturnBookDTO(UUID loanId) {
        this.loanId = loanId;
    }

    public UUID getLoanId() {
        return loanId;
    }

    public void setLoanId(UUID loanId) {
        this.loanId = loanId;
    }
}
