package com.clawledger.repository;

import com.clawledger.domain.LedgerMember;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface LedgerMemberRepository extends JpaRepository<LedgerMember, UUID> {
    List<LedgerMember> findByUserId(UUID userId);
    Optional<LedgerMember> findByLedgerIdAndUserId(UUID ledgerId, UUID userId);
}
