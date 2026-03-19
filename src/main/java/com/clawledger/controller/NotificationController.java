package com.clawledger.controller;

import com.clawledger.common.ApiResponse;
import com.clawledger.common.web.RequestIdHolder;
import com.clawledger.security.CurrentActorService;
import com.clawledger.service.NotificationChannelService;
import jakarta.validation.constraints.NotBlank;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/notification-channels")
@Validated
public class NotificationController {
    private final NotificationChannelService notificationChannelService;
    private final CurrentActorService currentActorService;

    public NotificationController(NotificationChannelService notificationChannelService, CurrentActorService currentActorService) {
        this.notificationChannelService = notificationChannelService;
        this.currentActorService = currentActorService;
    }

    @GetMapping
    public ApiResponse<List<Map<String, Object>>> list() {
        var channels = notificationChannelService.list(currentActorService.requireUserId()).stream()
                .map(channel -> Map.<String, Object>of(
                        "id", channel.getId(),
                        "type", channel.getType(),
                        "name", channel.getName(),
                        "status", channel.getStatus()
                )).toList();
        return ApiResponse.ok(channels, RequestIdHolder.get());
    }

    @PostMapping
    public ApiResponse<Map<String, Object>> create(@RequestBody CreateNotificationChannelRequest request) {
        var channel = notificationChannelService.create(
                currentActorService.requireUserId(),
                request.type(),
                request.name(),
                request.isDefault(),
                request.config()
        );
        return ApiResponse.ok(Map.of("id", channel.getId(), "type", channel.getType()), RequestIdHolder.get());
    }

    @PostMapping("/{channelId}/test")
    public ApiResponse<Map<String, Object>> test(@PathVariable UUID channelId) {
        return ApiResponse.ok(notificationChannelService.test(currentActorService.requireUserId(), channelId), RequestIdHolder.get());
    }

    public record CreateNotificationChannelRequest(@NotBlank String type, @NotBlank String name, boolean isDefault, Map<String, Object> config) {}
}
