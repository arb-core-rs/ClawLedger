package com.clawledger.service;

import com.clawledger.common.ErrorCode;
import com.clawledger.common.exception.ApiException;
import com.clawledger.domain.OutboxEvent;
import com.clawledger.repository.OutboxEventRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class OutboxService {
    private final OutboxEventRepository outboxEventRepository;
    private final AuditService auditService;

    public OutboxService(OutboxEventRepository outboxEventRepository, AuditService auditService) {
        this.outboxEventRepository = outboxEventRepository;
        this.auditService = auditService;
    }

    @Transactional
    public List<OutboxEvent> claim() {
        List<OutboxEvent> events = outboxEventRepository.findClaimable("pending", LocalDateTime.now());
        events.forEach(event -> event.setStatus("processing"));
        return outboxEventRepository.saveAll(events);
    }

    @Transactional
    public OutboxEvent complete(UUID eventId, String status, String error) {
        OutboxEvent event = outboxEventRepository.findById(eventId)
                .orElseThrow(() -> new ApiException(ErrorCode.NOT_FOUND, "outbox event not found"));
        event.setStatus(status);
        event.setLastError(error);
        if ("failed".equals(status)) {
            event.setRetryCount(event.getRetryCount() + 1);
            event.setNextRetryAt(LocalDateTime.now().plusMinutes(5));
        }
        if ("dead_letter".equals(status)) {
            event.setNextRetryAt(null);
        }
        event = outboxEventRepository.save(event);
        auditService.log(null, "system", "outbox_event", event.getId(), status, null, error);
        return event;
    }
}
