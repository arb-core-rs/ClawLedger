package com.clawledger.repository;

import com.clawledger.domain.Account;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface AccountRepository extends JpaRepository<Account, UUID> {
    List<Account> findByLedgerIdAndArchivedFalse(UUID ledgerId);
    Optional<Account> findByIdAndLedgerId(UUID id, UUID ledgerId);
}
