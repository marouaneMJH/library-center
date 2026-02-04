package com.fstm.fstcenter.application.repository;

import com.fstm.fstcenter.domain.model.Member;

import java.util.Optional;
import java.util.UUID;

public interface MemberRepository {

    Optional<Member> findById(UUID id);

    Optional<Member> findByLegalNumber(String legalNumber);

    void save(Member member);
}
