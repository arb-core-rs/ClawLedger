package com.clawledger.repository;

import com.clawledger.domain.OutboxEvent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public interface OutboxEventRepository extends JpaRepository<OutboxEvent, UUID> {
    @Query("""
            select e from OutboxEvent e
            where e.status = :status and (e.nextRetryAt is null or e.nextRetryAt <= :nextRetryAt)
            order by e.createdAt asc
            """)
    List<OutboxEvent> findClaimable(String status, LocalDateTime nextRetryAt);
}
