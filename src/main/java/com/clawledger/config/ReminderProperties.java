package com.clawledger.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app.reminders")
public record ReminderProperties(int batchSize) {
}
