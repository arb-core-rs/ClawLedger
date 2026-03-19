package com.clawledger.repository;

import com.clawledger.domain.NotificationChannel;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface NotificationChannelRepository extends JpaRepository<NotificationChannel, UUID> {
    List<NotificationChannel> findByUserId(UUID userId);
    Optional<NotificationChannel> findByIdAndUserId(UUID id, UUID userId);
}
