package com.clawledger.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "reminders")
public class Reminder extends AuditableEntity {
    @Column(name = "ledger_id", nullable = false)
    private UUID ledgerId;
    @Column(name = "creator_user_id", nullable = false)
    private UUID creatorUserId;
    @Column(nullable = false)
    private String title;
    private String content;
    @Column(nullable = false)
    private String type;
    @Column(nullable = false)
    private String priority = "normal";
    @Column(nullable = false)
    private String timezone;
    @Column(nullable = false)
    private String status;
    @Column(name = "starts_at")
    private LocalDateTime startsAt;
    @Column(name = "next_run_at")
    private LocalDateTime nextRunAt;
    @Column(name = "last_run_at")
    private LocalDateTime lastRunAt;
    @Column(name = "last_success_at")
    private LocalDateTime lastSuccessAt;
    @Column(name = "completed_at")
    private LocalDateTime completedAt;
    @Column(nullable = false)
    private String source;

    public UUID getLedgerId() { return ledgerId; }
    public void setLedgerId(UUID ledgerId) { this.ledgerId = ledgerId; }
    public UUID getCreatorUserId() { return creatorUserId; }
    public void setCreatorUserId(UUID creatorUserId) { this.creatorUserId = creatorUserId; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    public String getPriority() { return priority; }
    public void setPriority(String priority) { this.priority = priority; }
    public String getTimezone() { return timezone; }
    public void setTimezone(String timezone) { this.timezone = timezone; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public LocalDateTime getStartsAt() { return startsAt; }
    public void setStartsAt(LocalDateTime startsAt) { this.startsAt = startsAt; }
    public LocalDateTime getNextRunAt() { return nextRunAt; }
    public void setNextRunAt(LocalDateTime nextRunAt) { this.nextRunAt = nextRunAt; }
    public LocalDateTime getLastRunAt() { return lastRunAt; }
    public void setLastRunAt(LocalDateTime lastRunAt) { this.lastRunAt = lastRunAt; }
    public LocalDateTime getLastSuccessAt() { return lastSuccessAt; }
    public void setLastSuccessAt(LocalDateTime lastSuccessAt) { this.lastSuccessAt = lastSuccessAt; }
    public LocalDateTime getCompletedAt() { return completedAt; }
    public void setCompletedAt(LocalDateTime completedAt) { this.completedAt = completedAt; }
    public String getSource() { return source; }
    public void setSource(String source) { this.source = source; }
}
