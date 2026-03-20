package com.clawledger.notify;

import com.clawledger.config.NotificationProperties;
import com.clawledger.domain.DeadLetterEvent;
import com.clawledger.domain.NotificationChannel;
import com.clawledger.domain.OutboxEvent;
import com.clawledger.domain.ReminderDelivery;
import com.clawledger.repository.DeadLetterEventRepository;
import com.clawledger.repository.NotificationChannelRepository;
import com.clawledger.repository.ReminderDeliveryRepository;
import com.clawledger.service.OutboxService;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Component
public class NotificationWorker {
    private final OutboxService outboxService;
    private final ReminderDeliveryRepository reminderDeliveryRepository;
    private final NotificationChannelRepository notificationChannelRepository;
    private final DeadLetterEventRepository deadLetterEventRepository;
    private final List<NotificationProvider> providers;
    private final NotificationProperties properties;
    private final ObjectMapper objectMapper;

    public NotificationWorker(
            OutboxService outboxService,
            ReminderDeliveryRepository reminderDeliveryRepository,
            NotificationChannelRepository notificationChannelRepository,
            DeadLetterEventRepository deadLetterEventRepository,
            List<NotificationProvider> providers,
            NotificationProperties properties,
            ObjectMapper objectMapper
    ) {
        this.outboxService = outboxService;
        this.reminderDeliveryRepository = reminderDeliveryRepository;
        this.notificationChannelRepository = notificationChannelRepository;
        this.deadLetterEventRepository = deadLetterEventRepository;
        this.providers = providers;
        this.properties = properties;
        this.objectMapper = objectMapper;
    }

    @Scheduled(fixedDelay = 15000)
    @Transactional
    public void processPending() {
        List<OutboxEvent> events = outboxService.claim().stream().limit(properties.workerBatchSize()).toList();
        for (OutboxEvent event : events) {
            processEvent(event);
        }
    }

    @Transactional
    public void processEvent(OutboxEvent event) {
        try {
            Map<String, Object> payload = objectMapper.readValue(event.getPayloadJson(), new TypeReference<>() {});
            NotificationChannel channel = notificationChannelRepository.findById(java.util.UUID.fromString(String.valueOf(payload.get("channel_id"))))
                    .orElseThrow();
            NotificationProvider provider = providers.stream()
                    .filter(candidate -> candidate.supports(channel.getType()))
                    .findFirst()
                    .orElseThrow(() -> new IllegalStateException("provider not found"));
            NotificationResult result = provider.send(channel, payload);
            ReminderDelivery delivery = reminderDeliveryRepository.findById(java.util.UUID.fromString(String.valueOf(payload.get("delivery_id"))))
                    .orElseThrow();
            if (result.success()) {
                delivery.setStatus("sent");
                delivery.setSentAt(LocalDateTime.now());
                delivery.setProviderMessageId(result.providerMessageId());
                reminderDeliveryRepository.save(delivery);
                outboxService.complete(event.getId(), "sent", null);
            } else {
                delivery.setStatus("failed");
                delivery.setFailureReason(result.error());
                delivery.setRetryCount(delivery.getRetryCount() + 1);
                reminderDeliveryRepository.save(delivery);
                if (delivery.getRetryCount() >= 3) {
                    DeadLetterEvent deadLetter = new DeadLetterEvent();
                    deadLetter.setSourceEventId(event.getId());
                    deadLetter.setEventType(event.getEventType());
                    deadLetter.setPayloadJson(event.getPayloadJson());
                    deadLetter.setFailureReason(result.error());
                    deadLetterEventRepository.save(deadLetter);
                    outboxService.complete(event.getId(), "dead_letter", result.error());
                } else {
                    outboxService.complete(event.getId(), "failed", result.error());
                }
            }
        } catch (Exception ex) {
            outboxService.complete(event.getId(), "failed", ex.getMessage());
        }
    }
}
