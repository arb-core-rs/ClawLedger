package com.clawledger.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

import java.util.UUID;

@Entity
@Table(name = "ledger_members")
public class LedgerMember extends AuditableEntity {
    @Column(name = "ledger_id", nullable = false)
    private UUID ledgerId;
    @Column(name = "user_id", nullable = false)
    private UUID userId;
    @Column(nullable = false)
    private String role;
    @Column(name = "can_view_reports", nullable = false)
    private boolean canViewReports;
    @Column(name = "can_create_transactions", nullable = false)
    private boolean canCreateTransactions;
    @Column(name = "can_edit_transactions", nullable = false)
    private boolean canEditTransactions;
    @Column(name = "can_delete_transactions", nullable = false)
    private boolean canDeleteTransactions;
    @Column(name = "can_manage_budgets", nullable = false)
    private boolean canManageBudgets;
    @Column(name = "can_manage_reminders", nullable = false)
    private boolean canManageReminders;
    @Column(name = "can_manage_members", nullable = false)
    private boolean canManageMembers;

    public UUID getLedgerId() { return ledgerId; }
    public void setLedgerId(UUID ledgerId) { this.ledgerId = ledgerId; }
    public UUID getUserId() { return userId; }
    public void setUserId(UUID userId) { this.userId = userId; }
    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
    public boolean isCanViewReports() { return canViewReports; }
    public void setCanViewReports(boolean canViewReports) { this.canViewReports = canViewReports; }
    public boolean isCanCreateTransactions() { return canCreateTransactions; }
    public void setCanCreateTransactions(boolean canCreateTransactions) { this.canCreateTransactions = canCreateTransactions; }
    public boolean isCanEditTransactions() { return canEditTransactions; }
    public void setCanEditTransactions(boolean canEditTransactions) { this.canEditTransactions = canEditTransactions; }
    public boolean isCanDeleteTransactions() { return canDeleteTransactions; }
    public void setCanDeleteTransactions(boolean canDeleteTransactions) { this.canDeleteTransactions = canDeleteTransactions; }
    public boolean isCanManageBudgets() { return canManageBudgets; }
    public void setCanManageBudgets(boolean canManageBudgets) { this.canManageBudgets = canManageBudgets; }
    public boolean isCanManageReminders() { return canManageReminders; }
    public void setCanManageReminders(boolean canManageReminders) { this.canManageReminders = canManageReminders; }
    public boolean isCanManageMembers() { return canManageMembers; }
    public void setCanManageMembers(boolean canManageMembers) { this.canManageMembers = canManageMembers; }
}
