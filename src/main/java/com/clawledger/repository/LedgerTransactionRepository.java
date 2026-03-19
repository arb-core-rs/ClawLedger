package com.clawledger.repository;

import com.clawledger.domain.LedgerTransaction;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface LedgerTransactionRepository extends JpaRepository<LedgerTransaction, UUID> {
    Page<LedgerTransaction> findByLedgerIdAndDeletedAtIsNull(UUID ledgerId, Pageable pageable);
    Optional<LedgerTransaction> findByIdAndLedgerIdAndDeletedAtIsNull(UUID id, UUID ledgerId);
    List<LedgerTransaction> findByLedgerIdAndOccurredAtBetweenAndDeletedAtIsNull(UUID ledgerId, LocalDateTime start, LocalDateTime end);
}
