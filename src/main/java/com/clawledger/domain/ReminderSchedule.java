package com.clawledger.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "reminder_schedules")
public class ReminderSchedule extends AuditableEntity {
    @Column(name = "reminder_id", nullable = false)
    private UUID reminderId;
    @Column(name = "schedule_type", nullable = false)
    private String scheduleType;
    @Column(name = "run_at")
    private LocalDateTime runAt;
    @Column(name = "interval_value")
    private Integer intervalValue;
    @Column(name = "interval_unit")
    private String intervalUnit;
    @Column(name = "cron_expr")
    private String cronExpr;
    @Column(name = "days_of_week")
    private String daysOfWeek;
    @Column(name = "day_of_month")
    private Integer dayOfMonth;
    @Column(name = "time_of_day")
    private String timeOfDay;
    @Column(name = "repeat_until")
    private LocalDateTime repeatUntil;
    @Column(name = "max_occurrences")
    private Integer maxOccurrences;
    @Column(name = "occurrence_count", nullable = false)
    private Integer occurrenceCount = 0;

    public UUID getReminderId() { return reminderId; }
    public void setReminderId(UUID reminderId) { this.reminderId = reminderId; }
    public String getScheduleType() { return scheduleType; }
    public void setScheduleType(String scheduleType) { this.scheduleType = scheduleType; }
    public LocalDateTime getRunAt() { return runAt; }
    public void setRunAt(LocalDateTime runAt) { this.runAt = runAt; }
    public Integer getIntervalValue() { return intervalValue; }
    public void setIntervalValue(Integer intervalValue) { this.intervalValue = intervalValue; }
    public String getIntervalUnit() { return intervalUnit; }
    public void setIntervalUnit(String intervalUnit) { this.intervalUnit = intervalUnit; }
    public String getCronExpr() { return cronExpr; }
    public void setCronExpr(String cronExpr) { this.cronExpr = cronExpr; }
    public String getDaysOfWeek() { return daysOfWeek; }
    public void setDaysOfWeek(String daysOfWeek) { this.daysOfWeek = daysOfWeek; }
    public Integer getDayOfMonth() { return dayOfMonth; }
    public void setDayOfMonth(Integer dayOfMonth) { this.dayOfMonth = dayOfMonth; }
    public String getTimeOfDay() { return timeOfDay; }
    public void setTimeOfDay(String timeOfDay) { this.timeOfDay = timeOfDay; }
    public LocalDateTime getRepeatUntil() { return repeatUntil; }
    public void setRepeatUntil(LocalDateTime repeatUntil) { this.repeatUntil = repeatUntil; }
    public Integer getMaxOccurrences() { return maxOccurrences; }
    public void setMaxOccurrences(Integer maxOccurrences) { this.maxOccurrences = maxOccurrences; }
    public Integer getOccurrenceCount() { return occurrenceCount; }
    public void setOccurrenceCount(Integer occurrenceCount) { this.occurrenceCount = occurrenceCount; }
}
