package com.clawledger.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

import java.util.UUID;

@Entity
@Table(name = "reminder_targets")
public class ReminderTarget extends AuditableEntity {
    @Column(name = "reminder_id", nullable = false)
    private UUID reminderId;
    @Column(name = "user_id")
    private UUID userId;
    @Column(name = "channel_id", nullable = false)
    private UUID channelId;
    @Column(name = "target_type", nullable = false)
    private String targetType;
    @Column(name = "is_enabled", nullable = false)
    private boolean enabled = true;

    public UUID getReminderId() { return reminderId; }
    public void setReminderId(UUID reminderId) { this.reminderId = reminderId; }
    public UUID getUserId() { return userId; }
    public void setUserId(UUID userId) { this.userId = userId; }
    public UUID getChannelId() { return channelId; }
    public void setChannelId(UUID channelId) { this.channelId = channelId; }
    public String getTargetType() { return targetType; }
    public void setTargetType(String targetType) { this.targetType = targetType; }
    public boolean isEnabled() { return enabled; }
    public void setEnabled(boolean enabled) { this.enabled = enabled; }
}
