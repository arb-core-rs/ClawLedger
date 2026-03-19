package com.clawledger.service;

import com.clawledger.domain.Budget;
import com.clawledger.domain.BudgetItem;
import com.clawledger.domain.LedgerTransaction;
import com.clawledger.repository.BudgetItemRepository;
import com.clawledger.repository.BudgetRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class ReportService {
    private final TransactionService transactionService;
    private final BudgetRepository budgetRepository;
    private final BudgetItemRepository budgetItemRepository;
    private final LedgerAccessService ledgerAccessService;

    public ReportService(
            TransactionService transactionService,
            BudgetRepository budgetRepository,
            BudgetItemRepository budgetItemRepository,
            LedgerAccessService ledgerAccessService
    ) {
        this.transactionService = transactionService;
        this.budgetRepository = budgetRepository;
        this.budgetItemRepository = budgetItemRepository;
        this.ledgerAccessService = ledgerAccessService;
    }

    public MonthlyReport monthly(UUID ledgerId, UUID userId, int year, int month) {
        ledgerAccessService.requireBudgetView(ledgerId, userId);
        LocalDateTime start = LocalDate.of(year, month, 1).atStartOfDay();
        LocalDateTime end = start.plusMonths(1).minusSeconds(1);
        List<LedgerTransaction> transactions = transactionService.listByPeriod(ledgerId, start, end);

        BigDecimal income = sumByDirection(transactions, "in");
        BigDecimal expense = sumByDirection(transactions, "out");
        Map<UUID, BigDecimal> categoryAmounts = transactions.stream()
                .filter(tx -> tx.getCategoryId() != null && "out".equals(tx.getDirection()))
                .collect(Collectors.groupingBy(LedgerTransaction::getCategoryId,
                        Collectors.reducing(BigDecimal.ZERO, LedgerTransaction::getAmount, BigDecimal::add)));
        List<CategorySpend> topCategories = categoryAmounts.entrySet().stream()
                .sorted(Map.Entry.<UUID, BigDecimal>comparingByValue(Comparator.reverseOrder()))
                .limit(5)
                .map(entry -> new CategorySpend(entry.getKey(), entry.getValue()))
                .toList();
        return new MonthlyReport(year, month, income, expense, income.subtract(expense), topCategories);
    }

    public BudgetStatus budgetStatus(UUID ledgerId, UUID userId) {
        ledgerAccessService.requireBudgetView(ledgerId, userId);
        LocalDate today = LocalDate.now();
        List<Budget> budgets = budgetRepository.findByLedgerIdAndStatusAndStartDateLessThanEqualAndEndDateGreaterThanEqual(
                ledgerId, "active", today, today);
        List<BudgetStatusItem> items = new ArrayList<>();
        BigDecimal totalBudget = BigDecimal.ZERO;
        BigDecimal totalUsed = BigDecimal.ZERO;
        for (Budget budget : budgets) {
            List<BudgetItem> budgetItems = budgetItemRepository.findByBudgetId(budget.getId());
            List<LedgerTransaction> transactions = transactionService.listByPeriod(ledgerId, budget.getStartDate().atStartOfDay(), budget.getEndDate().plusDays(1).atStartOfDay().minusSeconds(1));
            for (BudgetItem item : budgetItems) {
                BigDecimal used = transactions.stream()
                        .filter(tx -> item.getCategoryId() == null || item.getCategoryId().equals(tx.getCategoryId()))
                        .map(LedgerTransaction::getAmount)
                        .reduce(BigDecimal.ZERO, BigDecimal::add);
                totalBudget = totalBudget.add(item.getLimitAmount());
                totalUsed = totalUsed.add(used);
                items.add(new BudgetStatusItem(item.getCategoryId(), item.getLimitAmount(), used));
            }
        }
        return new BudgetStatus(today.getYear(), today.getMonthValue(), totalBudget, totalUsed, items);
    }

    private BigDecimal sumByDirection(List<LedgerTransaction> transactions, String direction) {
        return transactions.stream()
                .filter(tx -> direction.equals(tx.getDirection()))
                .map(LedgerTransaction::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public record CategorySpend(UUID categoryId, BigDecimal amount) {}
    public record MonthlyReport(int year, int month, BigDecimal incomeTotal, BigDecimal expenseTotal, BigDecimal balance, List<CategorySpend> topExpenseCategories) {}
    public record BudgetStatus(int year, int month, BigDecimal totalBudget, BigDecimal totalUsed, List<BudgetStatusItem> items) {}
    public record BudgetStatusItem(UUID categoryId, BigDecimal budget, BigDecimal used) {}
}
