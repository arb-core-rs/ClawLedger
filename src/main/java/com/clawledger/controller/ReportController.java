package com.clawledger.controller;

import com.clawledger.common.ApiResponse;
import com.clawledger.common.web.RequestIdHolder;
import com.clawledger.security.CurrentActorService;
import com.clawledger.service.ReportService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/ledgers/{ledgerId}/reports")
public class ReportController {
    private final ReportService reportService;
    private final CurrentActorService currentActorService;

    public ReportController(ReportService reportService, CurrentActorService currentActorService) {
        this.reportService = reportService;
        this.currentActorService = currentActorService;
    }

    @GetMapping("/monthly")
    public ApiResponse<ReportService.MonthlyReport> monthly(
            @PathVariable UUID ledgerId,
            @RequestParam int year,
            @RequestParam int month
    ) {
        return ApiResponse.ok(reportService.monthly(ledgerId, currentActorService.requireUserId(), year, month), RequestIdHolder.get());
    }

    @GetMapping("/budget-status")
    public ApiResponse<ReportService.BudgetStatus> budgetStatus(@PathVariable UUID ledgerId) {
        return ApiResponse.ok(reportService.budgetStatus(ledgerId, currentActorService.requireUserId()), RequestIdHolder.get());
    }
}
