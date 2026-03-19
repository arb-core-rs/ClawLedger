package com.clawledger.repository;

import com.clawledger.domain.ReminderTarget;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface ReminderTargetRepository extends JpaRepository<ReminderTarget, UUID> {
    List<ReminderTarget> findByReminderId(UUID reminderId);
}
