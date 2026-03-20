package com.clawledger.notify;

import com.clawledger.domain.NotificationChannel;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.UUID;

@Component
public class EmailNotificationProvider implements NotificationProvider {
    private final JavaMailSender mailSender;
    private final ObjectMapper objectMapper;

    public EmailNotificationProvider(JavaMailSender mailSender, ObjectMapper objectMapper) {
        this.mailSender = mailSender;
        this.objectMapper = objectMapper;
    }

    @Override
    public boolean supports(String type) {
        return "email".equalsIgnoreCase(type);
    }

    @Override
    public NotificationResult send(NotificationChannel channel, Map<String, Object> payload) {
        try {
            JsonNode config = objectMapper.readTree(channel.getConfigJson());
            if (config.path("simulate").asBoolean(false)) {
                return NotificationResult.success("simulated-" + UUID.randomUUID());
            }
            String email = config.path("email_address").asText(null);
            if (email == null || email.isBlank()) {
                return NotificationResult.failure("email config incomplete");
            }
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(email);
            message.setSubject(String.valueOf(payload.getOrDefault("title", "ClawLedger Reminder")));
            message.setText(String.valueOf(payload.getOrDefault("content", "")));
            mailSender.send(message);
            return NotificationResult.success("email-" + UUID.randomUUID());
        } catch (Exception ex) {
            return NotificationResult.failure(ex.getMessage());
        }
    }
}
