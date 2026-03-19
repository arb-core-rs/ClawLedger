package com.clawledger.repository;

import com.clawledger.domain.Reminder;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ReminderRepository extends JpaRepository<Reminder, UUID> {
    List<Reminder> findByLedgerId(UUID ledgerId);
    Optional<Reminder> findByIdAndLedgerId(UUID id, UUID ledgerId);
    List<Reminder> findTop50ByStatusAndNextRunAtLessThanEqualOrderByNextRunAtAsc(String status, LocalDateTime nextRunAt);
}
