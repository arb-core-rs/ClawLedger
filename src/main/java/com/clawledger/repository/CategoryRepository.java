package com.clawledger.repository;

import com.clawledger.domain.Category;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface CategoryRepository extends JpaRepository<Category, UUID> {
    List<Category> findByLedgerIdAndActiveTrue(UUID ledgerId);
    List<Category> findByLedgerIdAndTypeAndActiveTrue(UUID ledgerId, String type);
    Optional<Category> findByIdAndLedgerId(UUID id, UUID ledgerId);
}
