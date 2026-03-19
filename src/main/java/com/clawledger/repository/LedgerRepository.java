package com.clawledger.repository;

import com.clawledger.domain.Ledger;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface LedgerRepository extends JpaRepository<Ledger, UUID> {
    List<Ledger> findByOrganizationId(UUID organizationId);
}
