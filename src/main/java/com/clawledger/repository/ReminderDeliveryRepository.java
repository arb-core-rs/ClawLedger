package com.clawledger.repository;

import com.clawledger.domain.ReminderDelivery;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ReminderDeliveryRepository extends JpaRepository<ReminderDelivery, UUID> {
    Optional<ReminderDelivery> findByReminderIdAndScheduledAtAndProvider(UUID reminderId, LocalDateTime scheduledAt, String provider);
    List<ReminderDelivery> findByStatus(String status);
}
