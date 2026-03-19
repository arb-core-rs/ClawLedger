package com.clawledger.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.util.UUID;

@Entity
@Table(name = "budget_items")
public class BudgetItem extends AuditableEntity {
    @Column(name = "budget_id", nullable = false)
    private UUID budgetId;
    @Column(name = "category_id")
    private UUID categoryId;
    @Column(name = "account_id")
    private UUID accountId;
    @Column(name = "limit_amount", nullable = false)
    private BigDecimal limitAmount;
    @Column(name = "warning_threshold_percent", nullable = false)
    private BigDecimal warningThresholdPercent;
    @Column(name = "critical_threshold_percent", nullable = false)
    private BigDecimal criticalThresholdPercent;

    public UUID getBudgetId() { return budgetId; }
    public void setBudgetId(UUID budgetId) { this.budgetId = budgetId; }
    public UUID getCategoryId() { return categoryId; }
    public void setCategoryId(UUID categoryId) { this.categoryId = categoryId; }
    public UUID getAccountId() { return accountId; }
    public void setAccountId(UUID accountId) { this.accountId = accountId; }
    public BigDecimal getLimitAmount() { return limitAmount; }
    public void setLimitAmount(BigDecimal limitAmount) { this.limitAmount = limitAmount; }
    public BigDecimal getWarningThresholdPercent() { return warningThresholdPercent; }
    public void setWarningThresholdPercent(BigDecimal warningThresholdPercent) { this.warningThresholdPercent = warningThresholdPercent; }
    public BigDecimal getCriticalThresholdPercent() { return criticalThresholdPercent; }
    public void setCriticalThresholdPercent(BigDecimal criticalThresholdPercent) { this.criticalThresholdPercent = criticalThresholdPercent; }
}
