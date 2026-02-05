package com.fstm.fstcenter.application.dto.command;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.io.Serializable;

/**
 * Command DTO for creating a new member (student/professor).
 */
public class CreateMemberDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    @NotBlank(message = "Full name is required")
    @Size(min = 2, max = 255, message = "Full name must be between 2 and 255 characters")
    private String fullName;

    @NotBlank(message = "Legal number is required")
    @Pattern(regexp = "^[A-Za-z0-9-]+$", message = "Legal number must contain only alphanumeric characters and hyphens")
    @Size(min = 3, max = 50, message = "Legal number must be between 3 and 50 characters")
    private String legalNumber;

    public CreateMemberDTO() {
    }

    public CreateMemberDTO(String fullName, String legalNumber) {
        this.fullName = fullName;
        this.legalNumber = legalNumber;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getLegalNumber() {
        return legalNumber;
    }

    public void setLegalNumber(String legalNumber) {
        this.legalNumber = legalNumber;
    }
}
