package com.fstm.fstcenter.application.mapper;

import com.fstm.fstcenter.application.dto.command.CreateMemberDTO;
import com.fstm.fstcenter.application.dto.view.MemberViewDTO;
import com.fstm.fstcenter.domain.model.Member;

import jakarta.enterprise.context.ApplicationScoped;

/**
 * Mapper for Member entity to/from DTOs.
 */
@ApplicationScoped
public class MemberMapper {

    /**
     * Creates a new Member entity from a CreateMemberDTO.
     */
    public Member toEntity(CreateMemberDTO dto) {
        if (dto == null) {
            return null;
        }
        return new Member(
                dto.getFullName().trim(),
                normalizeLegalNumber(dto.getLegalNumber())
        );
    }

    /**
     * Converts a Member entity to a MemberViewDTO.
     * Includes loan statistics.
     */
    public MemberViewDTO toViewDTO(Member member, int activeLoansCount, int overdueLoansCount) {
        if (member == null) {
            return null;
        }
        return new MemberViewDTO(
                member.getId(),
                member.getFullName(),
                member.legalNumber(),
                activeLoansCount,
                overdueLoansCount
        );
    }

    /**
     * Converts a Member entity to a MemberViewDTO without loan statistics.
     */
    public MemberViewDTO toViewDTO(Member member) {
        return toViewDTO(member, 0, 0);
    }

    /**
     * Normalizes legal number by trimming and uppercasing.
     */
    private String normalizeLegalNumber(String legalNumber) {
        if (legalNumber == null) {
            return null;
        }
        return legalNumber.trim().toUpperCase();
    }
}
