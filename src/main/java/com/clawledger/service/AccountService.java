package com.clawledger.service;

import com.clawledger.common.ErrorCode;
import com.clawledger.common.exception.ApiException;
import com.clawledger.domain.Account;
import com.clawledger.repository.AccountRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Service
public class AccountService {
    private final AccountRepository accountRepository;
    private final LedgerService ledgerService;
    private final AuditService auditService;

    public AccountService(AccountRepository accountRepository, LedgerService ledgerService, AuditService auditService) {
        this.accountRepository = accountRepository;
        this.ledgerService = ledgerService;
        this.auditService = auditService;
    }

    public List<Account> list(UUID ledgerId, UUID userId) {
        ledgerService.require(ledgerId, userId);
        return accountRepository.findByLedgerIdAndArchivedFalse(ledgerId);
    }

    @Transactional
    public Account create(UUID ledgerId, UUID userId, String name, String type, String currency, BigDecimal initialBalance) {
        ledgerService.require(ledgerId, userId);
        Account account = new Account();
        account.setLedgerId(ledgerId);
        account.setName(name);
        account.setType(type);
        account.setCurrency(currency);
        account.setInitialBalance(initialBalance);
        account.setBalance(initialBalance);
        account = accountRepository.save(account);
        auditService.log(userId, "user", "account", account.getId(), "create", null, account.getName());
        return account;
    }

    public Account require(UUID ledgerId, UUID accountId) {
        return accountRepository.findByIdAndLedgerId(accountId, ledgerId)
                .orElseThrow(() -> new ApiException(ErrorCode.NOT_FOUND, "account not found"));
    }
}
