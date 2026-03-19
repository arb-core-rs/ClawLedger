package com.clawledger.controller;

import com.clawledger.common.ApiResponse;
import com.clawledger.common.web.RequestIdHolder;
import com.clawledger.service.AiService;
import com.clawledger.service.OutboxService;
import com.clawledger.service.ReminderService;
import com.clawledger.service.ReportService;
import com.clawledger.service.TransactionService;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/internal")
@Validated
public class InternalController {
    private final TransactionService transactionService;
    private final ReminderService reminderService;
    private final ReportService reportService;
    private final AiService aiService;
    private final OutboxService outboxService;

    public InternalController(
            TransactionService transactionService,
            ReminderService reminderService,
            ReportService reportService,
            AiService aiService,
            OutboxService outboxService
    ) {
        this.transactionService = transactionService;
        this.reminderService = reminderService;
        this.reportService = reportService;
        this.aiService = aiService;
        this.outboxService = outboxService;
    }

    @PostMapping("/openclaw/transactions")
    public ApiResponse<Map<String, Object>> createTransaction(
            @RequestHeader(value = "X-Idempotency-Key", required = false) String idempotencyKey,
            @RequestBody InternalTransactionRequest request
    ) {
        var payload = request.payload();
        var tx = transactionService.create(
                request.ledgerId(),
                request.userId(),
                payload.accountId(),
                payload.categoryId(),
                payload.type(),
                payload.direction(),
                payload.amount(),
                payload.currency(),
                payload.title(),
                payload.description(),
                payload.merchantName(),
                payload.occurredAt(),
                "openclaw",
                payload.sourceChannel(),
                idempotencyKey
        );
        return ApiResponse.ok(Map.of("transaction_id", tx.getId(), "status", tx.getStatus()), RequestIdHolder.get());
    }

    @PostMapping("/openclaw/reminders")
    public ApiResponse<Map<String, Object>> createReminder(
            @RequestHeader(value = "X-Idempotency-Key", required = false) String idempotencyKey,
            @RequestBody InternalReminderRequest request
    ) {
        var reminder = reminderService.create(
                request.ledgerId(),
                request.userId(),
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
                request.targets().stream().map(target -> new ReminderService.TargetInput(target.userId(), target.channelId(), target.targetType())).toList(),
                idempotencyKey
        );
        return ApiResponse.ok(Map.of("reminder_id", reminder.getId(), "next_run_at", reminder.getNextRunAt()), RequestIdHolder.get());
    }

    @GetMapping("/openclaw/budgets/status")
    public ApiResponse<ReportService.BudgetStatus> budgetStatus(@RequestParam UUID ledgerId, @RequestParam UUID userId) {
        return ApiResponse.ok(reportService.budgetStatus(ledgerId, userId), RequestIdHolder.get());
    }

    @GetMapping("/openclaw/reports/summary")
    public ApiResponse<ReportService.MonthlyReport> reportSummary(@RequestParam UUID ledgerId, @RequestParam UUID userId, @RequestParam int year, @RequestParam int month) {
        return ApiResponse.ok(reportService.monthly(ledgerId, userId, year, month), RequestIdHolder.get());
    }

    @PostMapping("/outbox/claim")
    public ApiResponse<List<Map<String, Object>>> claimOutbox() {
        var events = outboxService.claim().stream()
                .map(event -> Map.<String, Object>of(
                        "id", event.getId(),
                        "event_type", event.getEventType(),
                        "payload_json", event.getPayloadJson()
                )).toList();
        return ApiResponse.ok(events, RequestIdHolder.get());
    }

    @PostMapping("/outbox/{eventId}/result")
    public ApiResponse<Map<String, Object>> outboxResult(@PathVariable UUID eventId, @RequestBody OutboxResultRequest request) {
        var event = outboxService.complete(eventId, request.status(), request.error());
        return ApiResponse.ok(Map.of("id", event.getId(), "status", event.getStatus()), RequestIdHolder.get());
    }

    public record InternalTransactionRequest(@NotNull UUID userId, @NotNull UUID ledgerId, @NotNull TransactionPayload payload) {}
    public record TransactionPayload(
            @NotNull UUID accountId,
            UUID categoryId,
            @NotBlank String type,
            @NotBlank String direction,
            @NotNull BigDecimal amount,
            @NotBlank String currency,
            @NotBlank String title,
            String description,
            String merchantName,
            @NotNull LocalDateTime occurredAt,
            String sourceChannel
    ) {}
    public record InternalReminderRequest(
            @NotNull UUID userId,
            @NotNull UUID ledgerId,
            @NotBlank String title,
            String content,
            @NotBlank String type,
            @NotBlank String timezone,
            LocalDateTime startsAt,
            @NotNull ReminderController.ScheduleRequest schedule,
            @NotNull List<ReminderController.TargetRequest> targets
    ) {}
    public record OutboxResultRequest(@NotBlank String status, String error) {}
}
