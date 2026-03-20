package com.clawledger.notify;

import com.clawledger.domain.NotificationChannel;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Component;

import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URI;
import java.util.Map;
import java.util.UUID;

@Component
public class TelegramNotificationProvider implements NotificationProvider {
    private final ObjectMapper objectMapper;

    public TelegramNotificationProvider(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @Override
    public boolean supports(String type) {
        return "telegram".equalsIgnoreCase(type);
    }

    @Override
    public NotificationResult send(NotificationChannel channel, Map<String, Object> payload) {
        try {
            JsonNode config = objectMapper.readTree(channel.getConfigJson());
            if (config.path("simulate").asBoolean(false)) {
                return NotificationResult.success("simulated-" + UUID.randomUUID());
            }
            String chatId = config.path("chat_id").asText(null);
            String botToken = config.path("bot_token").asText(null);
            if ((botToken == null || botToken.isBlank()) && config.hasNonNull("bot_token_ref")) {
                botToken = System.getenv(config.path("bot_token_ref").asText());
            }
            if (chatId == null || chatId.isBlank() || botToken == null || botToken.isBlank()) {
                return NotificationResult.failure("telegram config incomplete");
            }
            String text = payload.getOrDefault("title", "Reminder") + "\n" + payload.getOrDefault("content", "");
            URI uri = URI.create("https://api.telegram.org/bot" + botToken + "/sendMessage");
            HttpURLConnection connection = (HttpURLConnection) uri.toURL().openConnection();
            connection.setRequestMethod("POST");
            connection.setDoOutput(true);
            connection.setRequestProperty("Content-Type", "application/json");
            try (OutputStream os = connection.getOutputStream()) {
                os.write(objectMapper.writeValueAsBytes(Map.of("chat_id", chatId, "text", text)));
            }
            int code = connection.getResponseCode();
            if (code >= 200 && code < 300) {
                return NotificationResult.success("telegram-" + code);
            }
            return NotificationResult.failure("telegram send failed: " + code);
        } catch (Exception ex) {
            return NotificationResult.failure(ex.getMessage());
        }
    }
}
