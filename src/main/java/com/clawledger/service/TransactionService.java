package com.clawledger.service;

import com.clawledger.common.ErrorCode;
import com.clawledger.common.exception.ApiException;
import com.clawledger.domain.Account;
import com.clawledger.domain.Category;
import com.clawledger.domain.LedgerTransaction;
import com.clawledger.repository.LedgerTransactionRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class TransactionService {
    private final LedgerTransactionRepository transactionRepository;
    private final LedgerAccessService ledgerAccessService;
    private final AccountService accountService;
    private final CategoryService categoryService;
    private final IdempotencyService idempotencyService;
    private final AuditService auditService;
    private final ObjectMapper objectMapper;

    public TransactionService(
            LedgerTransactionRepository transactionRepository,
            LedgerAccessService ledgerAccessService,
            AccountService accountService,
            CategoryService categoryService,
            IdempotencyService idempotencyService,
            AuditService auditService,
            ObjectMapper objectMapper
    ) {
        this.transactionRepository = transactionRepository;
        this.ledgerAccessService = ledgerAccessService;
        this.accountService = accountService;
        this.categoryService = categoryService;
        this.idempotencyService = idempotencyService;
        this.auditService = auditService;
        this.objectMapper = objectMapper;
    }

    @Transactional
    public LedgerTransaction create(
            UUID ledgerId,
            UUID userId,
            UUID accountId,
            UUID categoryId,
            String type,
            String direction,
            BigDecimal amount,
            String currency,
            String title,
            String description,
            String merchantName,
            LocalDateTime occurredAt,
            String source,
            String sourceChannel,
            String idempotencyKey
    ) {
        ledgerAccessService.requireTransactionWrite(ledgerId, userId);
        if (amount == null || amount.signum() <= 0) {
            throw new ApiException(ErrorCode.VALIDATION_FAILED, "amount must be positive");
        }

        String scope = "transaction:" + ledgerId + ":" + userId;
        var previousResponse = idempotencyService.findResponse(scope, idempotencyKey);
        if (previousResponse.isPresent()) {
            try {
                UUID transactionId = UUID.fromString(previousResponse.get());
                return transactionRepository.findById(transactionId)
                        .orElseThrow(() -> new ApiException(ErrorCode.NOT_FOUND, "transaction not found"));
            } catch (IllegalArgumentException ex) {
                throw new ApiException(ErrorCode.CONFLICT, "idempotency conflict");
            }
        }

        Account account = accountService.require(ledgerId, accountId);
        Category category = categoryId == null ? null : categoryService.require(ledgerId, categoryId);
        if (category != null && !category.getType().equals(type) && !"transfer".equals(type)) {
            throw new ApiException(ErrorCode.VALIDATION_FAILED, "category type does not match transaction type");
        }

        LedgerTransaction transaction = new LedgerTransaction();
        transaction.setLedgerId(ledgerId);
        transaction.setAccountId(account.getId());
        transaction.setCategoryId(category == null ? null : category.getId());
        transaction.setType(type);
        transaction.setDirection(direction);
        transaction.setAmount(amount);
        transaction.setCurrency(currency);
        transaction.setBaseAmount(amount);
        transaction.setTitle(title);
        transaction.setDescription(description);
        transaction.setMerchantName(merchantName);
        transaction.setOccurredAt(occurredAt);
        transaction.setBookedAt(LocalDateTime.now());
        transaction.setSource(source);
        transaction.setSourceChannel(sourceChannel);
        transaction.setIdempotencyKey(idempotencyKey);
        transaction.setStatus("posted");
        transaction.setCreatedBy(userId);
        transaction = transactionRepository.save(transaction);

        account.setBalance("out".equals(direction)
                ? account.getBalance().subtract(amount)
                : account.getBalance().add(amount));
        auditService.log(userId, "user", "transaction", transaction.getId(), "create", null, title);
        idempotencyService.saveResponse(scope, idempotencyKey, transaction.getId().toString());
        return transaction;
    }

    public List<LedgerTransaction> list(UUID ledgerId, UUID userId, int page, int pageSize) {
        ledgerAccessService.requireMember(ledgerId, userId);
        return transactionRepository.findByLedgerIdAndDeletedAtIsNull(ledgerId, PageRequest.of(page, pageSize)).getContent();
    }

    public LedgerTransaction get(UUID ledgerId, UUID userId, UUID transactionId) {
        ledgerAccessService.requireMember(ledgerId, userId);
        return transactionRepository.findByIdAndLedgerIdAndDeletedAtIsNull(transactionId, ledgerId)
                .orElseThrow(() -> new ApiException(ErrorCode.NOT_FOUND, "transaction not found"));
    }

    @Transactional
    public LedgerTransaction update(UUID ledgerId, UUID userId, UUID transactionId, String title, String description) {
        ledgerAccessService.requireTransactionWrite(ledgerId, userId);
        LedgerTransaction transaction = get(ledgerId, userId, transactionId);
        String before = safeJson(Map.of("title", transaction.getTitle(), "description", transaction.getDescription()));
        transaction.setTitle(title == null ? transaction.getTitle() : title);
        transaction.setDescription(description == null ? transaction.getDescription() : description);
        transaction.setUpdatedBy(userId);
        transaction = transactionRepository.save(transaction);
        auditService.log(userId, "user", "transaction", transaction.getId(), "update", before, safeJson(Map.of("title", transaction.getTitle(), "description", transaction.getDescription())));
        return transaction;
    }

    @Transactional
    public void delete(UUID ledgerId, UUID userId, UUID transactionId) {
        ledgerAccessService.requireTransactionWrite(ledgerId, userId);
        LedgerTransaction transaction = get(ledgerId, userId, transactionId);
        transaction.setDeletedAt(LocalDateTime.now());
        transaction.setUpdatedBy(userId);
        transactionRepository.save(transaction);
        auditService.log(userId, "user", "transaction", transaction.getId(), "delete", null, null);
    }

    public List<LedgerTransaction> listByPeriod(UUID ledgerId, LocalDateTime start, LocalDateTime end) {
        return transactionRepository.findByLedgerIdAndOccurredAtBetweenAndDeletedAtIsNull(ledgerId, start, end);
    }

    private String safeJson(Object object) {
        try {
            return objectMapper.writeValueAsString(object);
        } catch (Exception ex) {
            return "{}";
        }
    }
}
