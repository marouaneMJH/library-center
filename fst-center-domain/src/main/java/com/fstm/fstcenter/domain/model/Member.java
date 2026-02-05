package com.fstm.fstcenter.domain.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;

import java.util.Objects;
import java.util.UUID;

/**
 * Member entity representing a library member (student or professor).
 */
@Entity
@Table(name = "members")
public class Member {

    @Id
    @Column(nullable = false, updatable = false)
    private UUID id;

    @NotBlank
    @Column(nullable = false)
    private String fullName;

    @NotBlank
    @Column(nullable = false, unique = true)
    private String legalNumber;

    protected Member() {
        // JPA only
    }

    public Member(String fullName, String legalNumber) {
        this.id = UUID.randomUUID();
        this.fullName = fullName;
        this.legalNumber = legalNumber;
    }

    public UUID getId() {
        return id;
    }

    public String getFullName() {
        return fullName;
    }

    public String legalNumber() {
        return legalNumber;
    }

    /**
     * Update member details.
     * Legal number cannot be changed after creation.
     */
    public void updateDetails(String fullName) {
        if (fullName == null || fullName.isBlank()) {
            throw new IllegalArgumentException("Full name cannot be blank");
        }
        this.fullName = fullName;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Member)) return false;
        Member member = (Member) o;
        return id != null && id.equals(member.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }
}
