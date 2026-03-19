package com.clawledger.repository;

import com.clawledger.domain.ReminderSchedule;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface ReminderScheduleRepository extends JpaRepository<ReminderSchedule, UUID> {
    Optional<ReminderSchedule> findByReminderId(UUID reminderId);
}
