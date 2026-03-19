package com.clawledger.service;

import com.clawledger.common.ErrorCode;
import com.clawledger.common.exception.ApiException;
import com.clawledger.domain.LedgerMember;
import com.clawledger.repository.LedgerMemberRepository;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class LedgerAccessService {
    private final LedgerMemberRepository ledgerMemberRepository;

    public LedgerAccessService(LedgerMemberRepository ledgerMemberRepository) {
        this.ledgerMemberRepository = ledgerMemberRepository;
    }

    public LedgerMember requireMember(UUID ledgerId, UUID userId) {
        return ledgerMemberRepository.findByLedgerIdAndUserId(ledgerId, userId)
                .orElseThrow(() -> new ApiException(ErrorCode.FORBIDDEN, "ledger access denied"));
    }

    public void requireTransactionWrite(UUID ledgerId, UUID userId) {
        LedgerMember member = requireMember(ledgerId, userId);
        if (!member.isCanCreateTransactions()) {
            throw new ApiException(ErrorCode.FORBIDDEN, "transaction write denied");
        }
    }

    public void requireReminderManage(UUID ledgerId, UUID userId) {
        LedgerMember member = requireMember(ledgerId, userId);
        if (!member.isCanManageReminders()) {
            throw new ApiException(ErrorCode.FORBIDDEN, "reminder management denied");
        }
    }

    public void requireBudgetView(UUID ledgerId, UUID userId) {
        LedgerMember member = requireMember(ledgerId, userId);
        if (!member.isCanViewReports()) {
            throw new ApiException(ErrorCode.FORBIDDEN, "report access denied");
        }
    }
}
