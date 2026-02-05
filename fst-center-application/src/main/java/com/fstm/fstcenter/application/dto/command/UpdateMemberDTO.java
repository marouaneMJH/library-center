package com.fstm.fstcenter.application.dto.command;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.io.Serializable;
import java.util.UUID;

/**
 * Command DTO for updating an existing member.
 * Legal number cannot be changed after creation.
 */
public class UpdateMemberDTO implements Serializable { 

    private static final long serialVersionUID = 1L;

    @NotNull(message = "Member ID is required")
    private UUID id;

    @NotBlank(message = "Full name is required")
    @Size(min = 2, max = 255, message = "Full name must be between 2 and 255 characters")
    private String fullName;

    public UpdateMemberDTO() {
    }

    public UpdateMemberDTO(UUID id, String fullName) {
        this.id = id;
        this.fullName = fullName;
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }
}
