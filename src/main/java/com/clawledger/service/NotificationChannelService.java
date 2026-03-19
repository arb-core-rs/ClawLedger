package com.clawledger.service;

import com.clawledger.domain.NotificationChannel;
import com.clawledger.repository.NotificationChannelRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class NotificationChannelService {
    private final NotificationChannelRepository notificationChannelRepository;
    private final AuditService auditService;
    private final ObjectMapper objectMapper;

    public NotificationChannelService(NotificationChannelRepository notificationChannelRepository, AuditService auditService, ObjectMapper objectMapper) {
        this.notificationChannelRepository = notificationChannelRepository;
        this.auditService = auditService;
        this.objectMapper = objectMapper;
    }

    public List<NotificationChannel> list(UUID userId) {
        return notificationChannelRepository.findByUserId(userId);
    }

    @Transactional
    public NotificationChannel create(UUID userId, String type, String name, boolean isDefault, Object config) {
        NotificationChannel channel = new NotificationChannel();
        channel.setUserId(userId);
        channel.setType(type);
        channel.setName(name);
        channel.setStatus("active");
        channel.setDefault(isDefault);
        channel.setConfigJson(writeJson(config));
        channel = notificationChannelRepository.save(channel);
        auditService.log(userId, "user", "notification_channel", channel.getId(), "create", null, channel.getName());
        return channel;
    }

    public Map<String, Object> test(UUID userId, UUID channelId) {
        NotificationChannel channel = notificationChannelRepository.findByIdAndUserId(channelId, userId)
                .orElseThrow(() -> new com.clawledger.common.exception.ApiException(com.clawledger.common.ErrorCode.NOT_FOUND, "channel not found"));
        return Map.of(
                "channel_id", channel.getId(),
                "type", channel.getType(),
                "status", "ok",
                "message", "test request accepted"
        );
    }

    public NotificationChannel require(UUID channelId) {
        return notificationChannelRepository.findById(channelId)
                .orElseThrow(() -> new com.clawledger.common.exception.ApiException(com.clawledger.common.ErrorCode.NOT_FOUND, "channel not found"));
    }

    private String writeJson(Object value) {
        try {
            return objectMapper.writeValueAsString(value);
        } catch (Exception ex) {
            return "{}";
        }
    }
}
