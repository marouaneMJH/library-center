package com.fstm.fstcenter.application.service;

import com.fstm.fstcenter.application.dto.command.CreateMemberDTO;
import com.fstm.fstcenter.application.dto.command.UpdateMemberDTO;
import com.fstm.fstcenter.application.dto.filter.MemberFilterDTO;
import com.fstm.fstcenter.application.dto.view.MemberViewDTO;
import com.fstm.fstcenter.application.mapper.MemberMapper;
import com.fstm.fstcenter.application.repository.LoanRepository;
import com.fstm.fstcenter.application.repository.MemberRepository;
import com.fstm.fstcenter.application.repository.ReservationRepository;
import com.fstm.fstcenter.domain.model.Member;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import com.fstm.fstcenter.application.transaction.Transactional;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Application service for member management.
 * Handles member CRUD operations and search/filter capabilities.
 */
@ApplicationScoped
public class MemberService {

    private final MemberRepository memberRepository;
    private final LoanRepository loanRepository;
    private final ReservationRepository reservationRepository;
    private final MemberMapper memberMapper;

    protected MemberService() {
        // CDI proxy constructor
        this.memberRepository = null;
        this.loanRepository = null;
        this.reservationRepository = null;
        this.memberMapper = null;
    }

    @Inject
    public MemberService(MemberRepository memberRepository,
                         LoanRepository loanRepository,
                         ReservationRepository reservationRepository,
                         MemberMapper memberMapper) {
        this.memberRepository = memberRepository;
        this.loanRepository = loanRepository;
        this.reservationRepository = reservationRepository;
        this.memberMapper = memberMapper;
    }

    /**
     * Create a new member.
     * 
     * @param dto The member creation data
     * @return The created member view
     * @throws IllegalStateException if legal number already exists
     */
    @Transactional
    public MemberViewDTO createMember(@Valid @NotNull CreateMemberDTO dto) {
        String normalizedLegalNumber = normalizeLegalNumber(dto.getLegalNumber());
        
        if (memberRepository.existsByLegalNumber(normalizedLegalNumber)) {
            throw new IllegalStateException("Member with legal number '" + normalizedLegalNumber + "' already exists");
        }

        Member member = memberMapper.toEntity(dto);
        memberRepository.save(member);

        return memberMapper.toViewDTO(member, 0, 0);
    }

    /**
     * Update an existing member.
     * Legal number cannot be changed.
     * 
     * @param dto The member update data
     * @return The updated member view
     * @throws IllegalArgumentException if member not found
     */
    @Transactional
    public MemberViewDTO updateMember(@Valid @NotNull UpdateMemberDTO dto) {
        Member member = memberRepository.findById(dto.getId())
                .orElseThrow(() -> new IllegalArgumentException("Member not found: " + dto.getId()));

        member.updateDetails(dto.getFullName().trim());
        memberRepository.save(member);

        int activeLoans = loanRepository.countActiveLoansByMember(member.getId());
        int overdueLoans = loanRepository.countOverdueLoansByMember(member.getId());

        return memberMapper.toViewDTO(member, activeLoans, overdueLoans);
    }

    /**
     * Find a member by ID.
     * 
     * @param id The member ID
     * @return The member view
     * @throws IllegalArgumentException if member not found
     */
    public MemberViewDTO findById(@NotNull UUID id) {
        Member member = memberRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Member not found: " + id));

        int activeLoans = loanRepository.countActiveLoansByMember(id);
        int overdueLoans = loanRepository.countOverdueLoansByMember(id);

        return memberMapper.toViewDTO(member, activeLoans, overdueLoans);
    }

    /**
     * Find a member by legal number.
     * 
     * @param legalNumber The legal number
     * @return The member view
     * @throws IllegalArgumentException if member not found
     */
    public MemberViewDTO findByLegalNumber(@NotNull String legalNumber) {
        String normalizedLegalNumber = normalizeLegalNumber(legalNumber);
        Member member = memberRepository.findByLegalNumber(normalizedLegalNumber)
                .orElseThrow(() -> new IllegalArgumentException("Member not found with legal number: " + legalNumber));

        int activeLoans = loanRepository.countActiveLoansByMember(member.getId());
        int overdueLoans = loanRepository.countOverdueLoansByMember(member.getId());

        return memberMapper.toViewDTO(member, activeLoans, overdueLoans);
    }

    /**
     * Find all members.
     * 
     * @return List of all member views
     */
    public List<MemberViewDTO> findAll() {
        return memberRepository.findAll().stream()
                .map(member -> {
                    int activeLoans = loanRepository.countActiveLoansByMember(member.getId());
                    int overdueLoans = loanRepository.countOverdueLoansByMember(member.getId());
                    return memberMapper.toViewDTO(member, activeLoans, overdueLoans);
                })
                .collect(Collectors.toList());
    }

    /**
     * Search members using filter criteria.
     * 
     * @param filter The search/filter criteria
     * @return List of matching member views
     */
    public List<MemberViewDTO> search(@NotNull MemberFilterDTO filter) {
        return memberRepository.search(filter).stream()
                .map(member -> {
                    int activeLoans = loanRepository.countActiveLoansByMember(member.getId());
                    int overdueLoans = loanRepository.countOverdueLoansByMember(member.getId());
                    return memberMapper.toViewDTO(member, activeLoans, overdueLoans);
                })
                .collect(Collectors.toList());
    }

    /**
     * Count members matching filter criteria.
     * 
     * @param filter The filter criteria
     * @return Number of matching members
     */
    public long count(@NotNull MemberFilterDTO filter) {
        return memberRepository.count(filter);
    }

    /**
     * Delete a member.
     * Also deletes all associated loan history and reservations.
     * 
     * @param memberId The member ID to delete
     * @throws IllegalArgumentException if member not found
     * @throws IllegalStateException if member has active loans
     */
    @Transactional
    public void deleteMember(@NotNull UUID memberId) {
        Member member = memberRepository.findById(memberId)
                .orElseThrow(() -> new IllegalArgumentException("Member not found: " + memberId));

        int activeLoans = loanRepository.countActiveLoansByMember(memberId);
        if (activeLoans > 0) {
            throw new IllegalStateException("Cannot delete member with active loans. Please return all books first.");
        }

        // Delete all historical loans for this member
        loanRepository.deleteByMemberId(memberId);
        
        // Delete all reservations for this member
        reservationRepository.deleteByMemberId(memberId);

        memberRepository.delete(member);
    }

    /**
     * Get total number of members.
     */
    public long countAll() {
        return memberRepository.countAll();
    }

    private String normalizeLegalNumber(String legalNumber) {
        if (legalNumber == null) return null;
        return legalNumber.trim().toUpperCase();
    }
}
