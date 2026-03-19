package com.clawledger.controller;

import com.clawledger.common.ApiResponse;
import com.clawledger.common.web.RequestIdHolder;
import com.clawledger.security.CurrentActorService;
import com.clawledger.service.AccountService;
import com.clawledger.service.CategoryService;
import com.clawledger.service.LedgerService;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1")
@Validated
public class LedgerController {
    private final LedgerService ledgerService;
    private final AccountService accountService;
    private final CategoryService categoryService;
    private final CurrentActorService currentActorService;

    public LedgerController(
            LedgerService ledgerService,
            AccountService accountService,
            CategoryService categoryService,
            CurrentActorService currentActorService
    ) {
        this.ledgerService = ledgerService;
        this.accountService = accountService;
        this.categoryService = categoryService;
        this.currentActorService = currentActorService;
    }

    @GetMapping("/ledgers")
    public ApiResponse<List<Map<String, Object>>> listLedgers(@RequestParam(required = false) UUID organizationId) {
        var ledgers = ledgerService.list(currentActorService.requireUserId(), organizationId).stream()
                .map(ledger -> Map.<String, Object>of(
                        "id", ledger.getId(),
                        "organization_id", ledger.getOrganizationId(),
                        "name", ledger.getName(),
                        "type", ledger.getType(),
                        "status", ledger.getStatus()
                )).toList();
        return ApiResponse.ok(ledgers, RequestIdHolder.get());
    }

    @PostMapping("/ledgers")
    public ApiResponse<Map<String, Object>> createLedger(@RequestBody CreateLedgerRequest request) {
        var ledger = ledgerService.create(
                currentActorService.requireUserId(),
                request.organizationId(),
                request.type(),
                request.name(),
                request.baseCurrency(),
                request.visibility()
        );
        return ApiResponse.ok(Map.of(
                "id", ledger.getId(),
                "name", ledger.getName(),
                "type", ledger.getType()
        ), RequestIdHolder.get());
    }

    @GetMapping("/ledgers/{ledgerId}/accounts")
    public ApiResponse<List<Map<String, Object>>> listAccounts(@PathVariable UUID ledgerId) {
        var accounts = accountService.list(ledgerId, currentActorService.requireUserId()).stream()
                .map(account -> Map.<String, Object>of(
                        "id", account.getId(),
                        "name", account.getName(),
                        "type", account.getType(),
                        "currency", account.getCurrency(),
                        "balance", account.getBalance()
                )).toList();
        return ApiResponse.ok(accounts, RequestIdHolder.get());
    }

    @PostMapping("/ledgers/{ledgerId}/accounts")
    public ApiResponse<Map<String, Object>> createAccount(@PathVariable UUID ledgerId, @RequestBody CreateAccountRequest request) {
        var account = accountService.create(
                ledgerId,
                currentActorService.requireUserId(),
                request.name(),
                request.type(),
                request.currency(),
                request.initialBalance()
        );
        return ApiResponse.ok(Map.of("id", account.getId(), "name", account.getName()), RequestIdHolder.get());
    }

    @GetMapping("/ledgers/{ledgerId}/categories")
    public ApiResponse<List<Map<String, Object>>> listCategories(@PathVariable UUID ledgerId, @RequestParam(required = false) String type) {
        var categories = categoryService.list(ledgerId, currentActorService.requireUserId(), type).stream()
                .map(category -> Map.<String, Object>of(
                        "id", category.getId(),
                        "name", category.getName(),
                        "code", category.getCode(),
                        "type", category.getType()
                )).toList();
        return ApiResponse.ok(categories, RequestIdHolder.get());
    }

    @PostMapping("/ledgers/{ledgerId}/categories")
    public ApiResponse<Map<String, Object>> createCategory(@PathVariable UUID ledgerId, @RequestBody CreateCategoryRequest request) {
        var category = categoryService.create(
                ledgerId,
                currentActorService.requireUserId(),
                request.type(),
                request.code(),
                request.name()
        );
        return ApiResponse.ok(Map.of("id", category.getId(), "name", category.getName()), RequestIdHolder.get());
    }

    public record CreateLedgerRequest(
            @NotNull UUID organizationId,
            @NotBlank String type,
            @NotBlank String name,
            @NotBlank String baseCurrency,
            @NotBlank String visibility
    ) {}

    public record CreateAccountRequest(
            @NotBlank String name,
            @NotBlank String type,
            @NotBlank String currency,
            @NotNull BigDecimal initialBalance
    ) {}

    public record CreateCategoryRequest(@NotBlank String type, @NotBlank String code, @NotBlank String name) {}
}
