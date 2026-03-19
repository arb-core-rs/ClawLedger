package com.clawledger.service;

import com.clawledger.common.ErrorCode;
import com.clawledger.common.exception.ApiException;
import com.clawledger.domain.Ledger;
import com.clawledger.domain.LedgerMember;
import com.clawledger.domain.Organization;
import com.clawledger.repository.LedgerMemberRepository;
import com.clawledger.repository.LedgerRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class LedgerService {
    private final LedgerRepository ledgerRepository;
    private final LedgerMemberRepository ledgerMemberRepository;
    private final OrganizationService organizationService;
    private final AuditService auditService;

    public LedgerService(
            LedgerRepository ledgerRepository,
            LedgerMemberRepository ledgerMemberRepository,
            OrganizationService organizationService,
            AuditService auditService
    ) {
        this.ledgerRepository = ledgerRepository;
        this.ledgerMemberRepository = ledgerMemberRepository;
        this.organizationService = organizationService;
        this.auditService = auditService;
    }

    public List<Ledger> list(UUID userId, UUID organizationId) {
        if (organizationId != null) {
            organizationService.require(organizationId, userId);
            return ledgerRepository.findByOrganizationId(organizationId);
        }
        return ledgerMemberRepository.findByUserId(userId).stream()
                .map(member -> ledgerRepository.findById(member.getLedgerId()).orElse(null))
                .filter(java.util.Objects::nonNull)
                .toList();
    }

    @Transactional
    public Ledger create(UUID userId, UUID organizationId, String type, String name, String baseCurrency, String visibility) {
        Organization organization = organizationService.require(organizationId, userId);
        Ledger ledger = new Ledger();
        ledger.setOrganizationId(organization.getId());
        ledger.setType(type);
        ledger.setName(name);
        ledger.setBaseCurrency(baseCurrency);
        ledger.setStatus("active");
        ledger.setVisibility(visibility);
        ledger.setCreatedBy(userId);
        ledger = ledgerRepository.save(ledger);

        LedgerMember member = new LedgerMember();
        member.setLedgerId(ledger.getId());
        member.setUserId(userId);
        member.setRole("owner");
        member.setCanViewReports(true);
        member.setCanCreateTransactions(true);
        member.setCanEditTransactions(true);
        member.setCanDeleteTransactions(true);
        member.setCanManageBudgets(true);
        member.setCanManageReminders(true);
        member.setCanManageMembers(true);
        ledgerMemberRepository.save(member);
        auditService.log(userId, "user", "ledger", ledger.getId(), "create", null, ledger.getName());
        return ledger;
    }

    public Ledger require(UUID ledgerId, UUID userId) {
        ledgerMemberRepository.findByLedgerIdAndUserId(ledgerId, userId)
                .orElseThrow(() -> new ApiException(ErrorCode.FORBIDDEN, "ledger access denied"));
        return ledgerRepository.findById(ledgerId)
                .orElseThrow(() -> new ApiException(ErrorCode.NOT_FOUND, "ledger not found"));
    }
}
