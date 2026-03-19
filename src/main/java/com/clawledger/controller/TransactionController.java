package com.clawledger.controller;

import com.clawledger.common.ApiResponse;
import com.clawledger.common.web.RequestIdHolder;
import com.clawledger.security.CurrentActorService;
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
@RequestMapping("/api/v1/ledgers/{ledgerId}/transactions")
@Validated
public class TransactionController {
    private final TransactionService transactionService;
    private final CurrentActorService currentActorService;

    public TransactionController(TransactionService transactionService, CurrentActorService currentActorService) {
        this.transactionService = transactionService;
        this.currentActorService = currentActorService;
    }

    @PostMapping
    public ApiResponse<Map<String, Object>> create(
            @PathVariable UUID ledgerId,
            @RequestHeader(value = "X-Idempotency-Key", required = false) String idempotencyKey,
            @RequestBody CreateTransactionRequest request
    ) {
        var transaction = transactionService.create(
                ledgerId,
                currentActorService.requireUserId(),
                request.accountId(),
                request.categoryId(),
                request.type(),
                request.direction(),
                request.amount(),
                request.currency(),
                request.title(),
                request.description(),
                request.merchantName(),
                request.occurredAt(),
                request.source(),
                request.sourceChannel(),
                idempotencyKey
        );
        return ApiResponse.ok(Map.of(
                "transaction_id", transaction.getId(),
                "status", transaction.getStatus(),
                "amount", transaction.getAmount()
        ), RequestIdHolder.get());
    }

    @GetMapping
    public ApiResponse<List<Map<String, Object>>> list(
            @PathVariable UUID ledgerId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int pageSize
    ) {
        var transactions = transactionService.list(ledgerId, currentActorService.requireUserId(), page, pageSize).stream()
                .map(tx -> Map.<String, Object>of(
                        "id", tx.getId(),
                        "title", tx.getTitle(),
                        "amount", tx.getAmount(),
                        "direction", tx.getDirection(),
                        "occurred_at", tx.getOccurredAt()
                )).toList();
        return ApiResponse.ok(transactions, RequestIdHolder.get());
    }

    @PatchMapping("/{transactionId}")
    public ApiResponse<Map<String, Object>> update(
            @PathVariable UUID ledgerId,
            @PathVariable UUID transactionId,
            @RequestBody UpdateTransactionRequest request
    ) {
        var tx = transactionService.update(ledgerId, currentActorService.requireUserId(), transactionId, request.title(), request.description());
        return ApiResponse.ok(Map.of("id", tx.getId(), "title", tx.getTitle()), RequestIdHolder.get());
    }

    @DeleteMapping("/{transactionId}")
    public ApiResponse<Map<String, Object>> delete(@PathVariable UUID ledgerId, @PathVariable UUID transactionId) {
        transactionService.delete(ledgerId, currentActorService.requireUserId(), transactionId);
        return ApiResponse.ok(Map.of("deleted", true), RequestIdHolder.get());
    }

    public record CreateTransactionRequest(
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
            @NotBlank String source,
            String sourceChannel
    ) {}

    public record UpdateTransactionRequest(String title, String description) {}
}
