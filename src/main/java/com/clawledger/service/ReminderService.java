package com.clawledger.service;

import com.clawledger.config.ReminderProperties;
import com.clawledger.common.ErrorCode;
import com.clawledger.common.exception.ApiException;
import com.clawledger.domain.NotificationChannel;
import com.clawledger.domain.OutboxEvent;
import com.clawledger.domain.Reminder;
import com.clawledger.domain.ReminderDelivery;
import com.clawledger.domain.ReminderSchedule;
import com.clawledger.domain.ReminderTarget;
import com.clawledger.repository.OutboxEventRepository;
import com.clawledger.repository.ReminderDeliveryRepository;
import com.clawledger.repository.ReminderRepository;
import com.clawledger.repository.ReminderScheduleRepository;
import com.clawledger.repository.ReminderTargetRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class ReminderService {
    private final ReminderRepository reminderRepository;
    private final ReminderScheduleRepository reminderScheduleRepository;
    private final ReminderTargetRepository reminderTargetRepository;
    private final ReminderDeliveryRepository reminderDeliveryRepository;
    private final NotificationChannelService notificationChannelService;
    private final LedgerAccessService ledgerAccessService;
    private final IdempotencyService idempotencyService;
    private final OutboxEventRepository outboxEventRepository;
    private final AuditService auditService;
    private final ReminderProperties reminderProperties;
    private final ObjectMapper objectMapper;

    public ReminderService(
            ReminderRepository reminderRepository,
            ReminderScheduleRepository reminderScheduleRepository,
            ReminderTargetRepository reminderTargetRepository,
            ReminderDeliveryRepository reminderDeliveryRepository,
            NotificationChannelService notificationChannelService,
            LedgerAccessService ledgerAccessService,
            IdempotencyService idempotencyService,
            OutboxEventRepository outboxEventRepository,
            AuditService auditService,
            ReminderProperties reminderProperties,
            ObjectMapper objectMapper
    ) {
        this.reminderRepository = reminderRepository;
        this.reminderScheduleRepository = reminderScheduleRepository;
        this.reminderTargetRepository = reminderTargetRepository;
        this.reminderDeliveryRepository = reminderDeliveryRepository;
        this.notificationChannelService = notificationChannelService;
        this.ledgerAccessService = ledgerAccessService;
        this.idempotencyService = idempotencyService;
        this.outboxEventRepository = outboxEventRepository;
        this.auditService = auditService;
        this.reminderProperties = reminderProperties;
        this.objectMapper = objectMapper;
    }

    @Transactional
    public Reminder create(
            UUID ledgerId,
            UUID userId,
            String title,
            String content,
            String type,
            String timezone,
            LocalDateTime startsAt,
            ScheduleInput scheduleInput,
            List<TargetInput> targets,
            String idempotencyKey
    ) {
        ledgerAccessService.requireReminderManage(ledgerId, userId);
        String scope = "reminder:" + ledgerId + ":" + userId;
        var previous = idempotencyService.findResponse(scope, idempotencyKey);
        if (previous.isPresent()) {
            return reminderRepository.findById(UUID.fromString(previous.get()))
                    .orElseThrow(() -> new ApiException(ErrorCode.NOT_FOUND, "reminder not found"));
        }

        Reminder reminder = new Reminder();
        reminder.setLedgerId(ledgerId);
        reminder.setCreatorUserId(userId);
        reminder.setTitle(title);
        reminder.setContent(content);
        reminder.setType(type);
        reminder.setTimezone(timezone);
        reminder.setStartsAt(startsAt);
        reminder.setStatus("active");
        reminder.setSource("openclaw");
        reminder = reminderRepository.save(reminder);

        ReminderSchedule schedule = new ReminderSchedule();
        schedule.setReminderId(reminder.getId());
        schedule.setScheduleType(scheduleInput.scheduleType());
        schedule.setRunAt(scheduleInput.runAt());
        schedule.setIntervalValue(scheduleInput.intervalValue());
        schedule.setIntervalUnit(scheduleInput.intervalUnit());
        schedule.setCronExpr(scheduleInput.cronExpr());
        schedule.setDaysOfWeek(scheduleInput.daysOfWeek());
        schedule.setDayOfMonth(scheduleInput.dayOfMonth());
        schedule.setTimeOfDay(scheduleInput.timeOfDay());
        schedule.setRepeatUntil(scheduleInput.repeatUntil());
        schedule = reminderScheduleRepository.save(schedule);

        reminder.setNextRunAt(computeNextRun(reminder, schedule, null));
        reminderRepository.save(reminder);

        for (TargetInput target : targets) {
            NotificationChannel channel = notificationChannelService.require(target.channelId());
            ReminderTarget reminderTarget = new ReminderTarget();
            reminderTarget.setReminderId(reminder.getId());
            reminderTarget.setChannelId(channel.getId());
            reminderTarget.setUserId(target.userId());
            reminderTarget.setTargetType(target.targetType());
            reminderTargetRepository.save(reminderTarget);
        }

        auditService.log(userId, "user", "reminder", reminder.getId(), "create", null, reminder.getTitle());
        idempotencyService.saveResponse(scope, idempotencyKey, reminder.getId().toString());
        return reminder;
    }

    public List<Reminder> list(UUID ledgerId, UUID userId) {
        ledgerAccessService.requireMember(ledgerId, userId);
        return reminderRepository.findByLedgerId(ledgerId);
    }

    public Reminder get(UUID ledgerId, UUID userId, UUID reminderId) {
        ledgerAccessService.requireMember(ledgerId, userId);
        return reminderRepository.findByIdAndLedgerId(reminderId, ledgerId)
                .orElseThrow(() -> new ApiException(ErrorCode.NOT_FOUND, "reminder not found"));
    }

    @Transactional
    public Reminder updateStatus(UUID ledgerId, UUID userId, UUID reminderId, String status) {
        ledgerAccessService.requireReminderManage(ledgerId, userId);
        Reminder reminder = get(ledgerId, userId, reminderId);
        reminder.setStatus(status);
        if ("completed".equals(status)) {
            reminder.setCompletedAt(LocalDateTime.now());
        }
        reminder = reminderRepository.save(reminder);
        auditService.log(userId, "user", "reminder", reminder.getId(), "update", null, status);
        return reminder;
    }

    @Scheduled(fixedDelay = 30000)
    @Transactional
    public void scheduleDueReminders() {
        List<Reminder> dueReminders = reminderRepository.findTop50ByStatusAndNextRunAtLessThanEqualOrderByNextRunAtAsc("active", LocalDateTime.now());
        for (Reminder reminder : dueReminders.stream().limit(reminderProperties.batchSize()).toList()) {
            ReminderSchedule schedule = reminderScheduleRepository.findByReminderId(reminder.getId()).orElse(null);
            if (schedule == null) {
                continue;
            }
            List<ReminderTarget> targets = reminderTargetRepository.findByReminderId(reminder.getId());
            for (ReminderTarget target : targets) {
                NotificationChannel channel = notificationChannelService.require(target.getChannelId());
                if (reminderDeliveryRepository.findByReminderIdAndScheduledAtAndProvider(reminder.getId(), reminder.getNextRunAt(), channel.getType()).isPresent()) {
                    continue;
                }
                ReminderDelivery delivery = new ReminderDelivery();
                delivery.setReminderId(reminder.getId());
                delivery.setScheduledAt(reminder.getNextRunAt());
                delivery.setStatus("pending");
                delivery.setProvider(channel.getType());
                delivery.setIdempotencyKey(reminder.getId() + ":" + reminder.getNextRunAt() + ":" + channel.getType());
                delivery = reminderDeliveryRepository.save(delivery);

                OutboxEvent event = new OutboxEvent();
                event.setEventType("reminder_due");
                event.setAggregateType("reminder_delivery");
                event.setAggregateId(delivery.getId());
                event.setStatus("pending");
                event.setPayloadJson(writeJson(Map.of(
                        "delivery_id", delivery.getId(),
                        "reminder_id", reminder.getId(),
                        "title", reminder.getTitle(),
                        "content", reminder.getContent(),
                        "provider", channel.getType(),
                        "channel_id", channel.getId()
                )));
                outboxEventRepository.save(event);
            }
            reminder.setLastRunAt(reminder.getNextRunAt());
            reminder.setNextRunAt(computeNextRun(reminder, schedule, reminder.getNextRunAt()));
            if ("once".equals(schedule.getScheduleType())) {
                reminder.setStatus("completed");
                reminder.setCompletedAt(LocalDateTime.now());
            }
            reminderRepository.save(reminder);
        }
    }

    public record ScheduleInput(
            String scheduleType,
            LocalDateTime runAt,
            Integer intervalValue,
            String intervalUnit,
            String cronExpr,
            String daysOfWeek,
            Integer dayOfMonth,
            String timeOfDay,
            LocalDateTime repeatUntil
    ) {}

    public record TargetInput(UUID userId, UUID channelId, String targetType) {}

    private LocalDateTime computeNextRun(Reminder reminder, ReminderSchedule schedule, LocalDateTime base) {
        LocalDateTime reference = base != null ? base : (schedule.getRunAt() != null ? schedule.getRunAt() : reminder.getStartsAt());
        if (reference == null) {
            reference = LocalDateTime.now().plusMinutes(1);
        }
        return switch (schedule.getScheduleType()) {
            case "once" -> schedule.getRunAt();
            case "daily" -> reference.plusDays(schedule.getIntervalValue() == null ? 1 : schedule.getIntervalValue());
            case "weekly" -> {
                if (schedule.getDaysOfWeek() != null && !schedule.getDaysOfWeek().isBlank()) {
                    List<Integer> days = java.util.Arrays.stream(schedule.getDaysOfWeek().split(",")).map(Integer::parseInt).sorted().toList();
                    LocalDateTime cursor = reference.plusDays(1);
                    while (true) {
                        int isoDow = cursor.getDayOfWeek().getValue();
                        if (days.contains(isoDow)) {
                            yield cursor.with(LocalTime.parse(schedule.getTimeOfDay() == null ? "09:00:00" : schedule.getTimeOfDay()));
                        }
                        cursor = cursor.plusDays(1);
                    }
                }
                yield reference.plusWeeks(1);
            }
            case "monthly" -> {
                int dayOfMonth = schedule.getDayOfMonth() == null ? reference.getDayOfMonth() : schedule.getDayOfMonth();
                LocalDateTime next = reference.plusMonths(1).withDayOfMonth(1);
                int safeDay = Math.min(dayOfMonth, next.toLocalDate().lengthOfMonth());
                yield next.withDayOfMonth(safeDay).with(LocalTime.parse(schedule.getTimeOfDay() == null ? "09:00:00" : schedule.getTimeOfDay()));
            }
            default -> reference.plusDays(1);
        };
    }

    private String writeJson(Object value) {
        try {
            return objectMapper.writeValueAsString(value);
        } catch (Exception ex) {
            return "{}";
        }
    }
}
