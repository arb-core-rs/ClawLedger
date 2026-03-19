package com.clawledger.controller;

import com.clawledger.common.ApiResponse;
import com.clawledger.common.web.RequestIdHolder;
import com.clawledger.security.CurrentActorService;
import com.clawledger.service.ReminderService;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/ledgers/{ledgerId}/reminders")
@Validated
public class ReminderController {
    private final ReminderService reminderService;
    private final CurrentActorService currentActorService;

    public ReminderController(ReminderService reminderService, CurrentActorService currentActorService) {
        this.reminderService = reminderService;
        this.currentActorService = currentActorService;
    }

    @PostMapping
    public ApiResponse<Map<String, Object>> create(
            @PathVariable UUID ledgerId,
            @RequestHeader(value = "X-Idempotency-Key", required = false) String idempotencyKey,
            @RequestBody CreateReminderRequest request
    ) {
        var reminder = reminderService.create(
                ledgerId,
                currentActorService.requireUserId(),
                request.title(),
                request.content(),
                request.type(),
                request.timezone(),
                request.startsAt(),
                new ReminderService.ScheduleInput(
                        request.schedule().scheduleType(),
                        request.schedule().runAt(),
                        request.schedule().intervalValue(),
                        request.schedule().intervalUnit(),
                        request.schedule().cronExpr(),
                        request.schedule().daysOfWeek(),
                        request.schedule().dayOfMonth(),
                        request.schedule().timeOfDay(),
                        request.schedule().repeatUntil()
                ),
                request.targets().stream()
                        .map(target -> new ReminderService.TargetInput(target.userId(), target.channelId(), target.targetType()))
                        .toList(),
                idempotencyKey
        );
        return ApiResponse.ok(Map.of(
                "id", reminder.getId(),
                "status", reminder.getStatus(),
                "next_run_at", reminder.getNextRunAt()
        ), RequestIdHolder.get());
    }

    @GetMapping
    public ApiResponse<List<Map<String, Object>>> list(@PathVariable UUID ledgerId) {
        var reminders = reminderService.list(ledgerId, currentActorService.requireUserId()).stream()
                .map(reminder -> Map.<String, Object>of(
                        "id", reminder.getId(),
                        "title", reminder.getTitle(),
                        "status", reminder.getStatus(),
                        "next_run_at", reminder.getNextRunAt()
                )).toList();
        return ApiResponse.ok(reminders, RequestIdHolder.get());
    }

    @PostMapping("/{reminderId}/pause")
    public ApiResponse<Map<String, Object>> pause(@PathVariable UUID ledgerId, @PathVariable UUID reminderId) {
        var reminder = reminderService.updateStatus(ledgerId, currentActorService.requireUserId(), reminderId, "paused");
        return ApiResponse.ok(Map.of("id", reminder.getId(), "status", reminder.getStatus()), RequestIdHolder.get());
    }

    @PostMapping("/{reminderId}/resume")
    public ApiResponse<Map<String, Object>> resume(@PathVariable UUID ledgerId, @PathVariable UUID reminderId) {
        var reminder = reminderService.updateStatus(ledgerId, currentActorService.requireUserId(), reminderId, "active");
        return ApiResponse.ok(Map.of("id", reminder.getId(), "status", reminder.getStatus()), RequestIdHolder.get());
    }

    @PostMapping("/{reminderId}/complete")
    public ApiResponse<Map<String, Object>> complete(@PathVariable UUID ledgerId, @PathVariable UUID reminderId) {
        var reminder = reminderService.updateStatus(ledgerId, currentActorService.requireUserId(), reminderId, "completed");
        return ApiResponse.ok(Map.of("id", reminder.getId(), "status", reminder.getStatus()), RequestIdHolder.get());
    }

    public record CreateReminderRequest(
            @NotBlank String title,
            String content,
            @NotBlank String type,
            @NotBlank String timezone,
            LocalDateTime startsAt,
            @NotNull ScheduleRequest schedule,
            @NotNull List<TargetRequest> targets
    ) {}

    public record ScheduleRequest(
            @NotBlank String scheduleType,
            LocalDateTime runAt,
            Integer intervalValue,
            String intervalUnit,
            String cronExpr,
            String daysOfWeek,
            Integer dayOfMonth,
            String timeOfDay,
            LocalDateTime repeatUntil
    ) {}

    public record TargetRequest(UUID userId, @NotNull UUID channelId, @NotBlank String targetType) {}
}
