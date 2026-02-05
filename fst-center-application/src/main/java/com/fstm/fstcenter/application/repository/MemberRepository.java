package com.fstm.fstcenter.application.repository;

import com.fstm.fstcenter.application.dto.filter.MemberFilterDTO;
import com.fstm.fstcenter.domain.model.Member;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository interface for Member entity.
 * Defines the contract for member persistence operations.
 */
public interface MemberRepository {

    /**
     * Find a member by unique identifier.
     */
    Optional<Member> findById(UUID id);

    /**
     * Find a member by legal number (student/professor number).
     */
    Optional<Member> findByLegalNumber(String legalNumber);

    /**
     * Find all members without filtering.
     */
    List<Member> findAll();

    /**
     * Search members using filter criteria.
     * Supports partial matching on full name and legal number.
     */
    List<Member> search(MemberFilterDTO filter);

    /**
     * Count members matching filter criteria.
     */
    long count(MemberFilterDTO filter);

    /**
     * Count total number of members.
     */
    long countAll();

    /**
     * Persist a new or updated member.
     */
    void save(Member member);

    /**
     * Remove a member from persistence.
     */
    void delete(Member member);

    /**
     * Check if a member with the given legal number exists.
     */
    boolean existsByLegalNumber(String legalNumber);
}
