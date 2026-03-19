package com.clawledger.repository;

import com.clawledger.domain.Budget;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public interface BudgetRepository extends JpaRepository<Budget, UUID> {
    List<Budget> findByLedgerIdAndStatus(UUID ledgerId, String status);
    List<Budget> findByLedgerIdAndStatusAndStartDateLessThanEqualAndEndDateGreaterThanEqual(
            UUID ledgerId, String status, LocalDate endDate, LocalDate startDate);
}
