package com.clawledger;

import com.clawledger.domain.OutboxEvent;
import com.clawledger.domain.Reminder;
import com.clawledger.domain.ReminderDelivery;
import com.clawledger.notify.NotificationWorker;
import com.clawledger.repository.OutboxEventRepository;
import com.clawledger.repository.ReminderDeliveryRepository;
import com.clawledger.repository.ReminderRepository;
import com.clawledger.service.ReminderService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ApiFlowIntegrationTests {
    private static final String TEST_INTERNAL_TOKEN = "clawledger-test-internal-token";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private ReminderService reminderService;

    @Autowired
    private ReminderRepository reminderRepository;

    @Autowired
    private OutboxEventRepository outboxEventRepository;

    @Autowired
    private ReminderDeliveryRepository reminderDeliveryRepository;

    @Autowired
    private NotificationWorker notificationWorker;

    @Test
    void fullApiFlowShouldWork() throws Exception {
        String token = loginAndGetToken();

        String organizationPayload = """
                {
                  "type": "family",
                  "name": "Test Family %s",
                  "timezone": "Asia/Shanghai",
                  "defaultLocale": "zh-CN",
                  "defaultCurrency": "CNY"
                }
                """.formatted(UUID.randomUUID());
        String organizationResponse = mockMvc.perform(post("/api/v1/organizations")
                        .header("Authorization", bearer(token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(organizationPayload))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        String organizationId = readDataField(organizationResponse, "id");

        String ledgerResponse = mockMvc.perform(post("/api/v1/ledgers")
                        .header("Authorization", bearer(token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "organizationId": "%s",
                                  "type": "family",
                                  "name": "Integration Ledger",
                                  "baseCurrency": "CNY",
                                  "visibility": "shared"
                                }
                                """.formatted(organizationId)))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        String ledgerId = readDataField(ledgerResponse, "id");

        String accountResponse = mockMvc.perform(post("/api/v1/ledgers/{ledgerId}/accounts", ledgerId)
                        .header("Authorization", bearer(token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Integration Cash",
                                  "type": "cash",
                                  "currency": "CNY",
                                  "initialBalance": 500.00
                                }
                                """))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        String accountId = readDataField(accountResponse, "id");

        String categoryResponse = mockMvc.perform(post("/api/v1/ledgers/{ledgerId}/categories", ledgerId)
                        .header("Authorization", bearer(token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "type": "expense",
                                  "code": "integration-food-%s",
                                  "name": "Integration Food"
                                }
                                """.formatted(UUID.randomUUID().toString().substring(0, 8))))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        String categoryId = readDataField(categoryResponse, "id");

        String transactionResponse = mockMvc.perform(post("/api/v1/ledgers/{ledgerId}/transactions", ledgerId)
                        .header("Authorization", bearer(token))
                        .header("X-Idempotency-Key", "itx-" + UUID.randomUUID())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "accountId": "%s",
                                  "categoryId": "%s",
                                  "type": "expense",
                                  "direction": "out",
                                  "amount": 66.60,
                                  "currency": "CNY",
                                  "title": "Integration Meal",
                                  "description": "team dinner",
                                  "merchantName": "Demo",
                                  "occurredAt": "2026-03-20T18:00:00",
                                  "source": "manual",
                                  "sourceChannel": "web"
                                }
                                """.formatted(accountId, categoryId)))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        assertThat(readDataField(transactionResponse, "status")).isEqualTo("posted");

        String channelResponse = mockMvc.perform(post("/api/v1/notification-channels")
                        .header("Authorization", bearer(token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "type": "telegram",
                                  "name": "Integration TG",
                                  "default": true,
                                  "config": { "chat_id": "10001", "simulate": true }
                                }
                                """))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        String channelId = readDataField(channelResponse, "id");

        String reminderResponse = mockMvc.perform(post("/api/v1/ledgers/{ledgerId}/reminders", ledgerId)
                        .header("Authorization", bearer(token))
                        .header("X-Idempotency-Key", "irem-" + UUID.randomUUID())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title": "Due now",
                                  "content": "integration reminder",
                                  "type": "one_time",
                                  "timezone": "Asia/Shanghai",
                                  "startsAt": "%s",
                                  "schedule": {
                                    "scheduleType": "once",
                                    "runAt": "%s"
                                  },
                                  "targets": [
                                    {
                                      "channelId": "%s",
                                      "targetType": "user"
                                    }
                                  ]
                                }
                                """.formatted(
                                        LocalDateTime.now().minusMinutes(1),
                                        LocalDateTime.now().minusMinutes(1),
                                        channelId
                                )))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        String reminderId = readDataField(reminderResponse, "id");

        reminderService.scheduleDueReminders();

        Reminder reminder = reminderRepository.findById(UUID.fromString(reminderId)).orElseThrow();
        assertThat(reminder.getStatus()).isEqualTo("completed");

        OutboxEvent event = outboxEventRepository.findAll().stream()
                .filter(outbox -> "reminder_due".equals(outbox.getEventType()))
                .filter(outbox -> outbox.getPayloadJson() != null && outbox.getPayloadJson().contains(reminderId))
                .findFirst()
                .orElseThrow();
        assertThat(event.getPayloadJson()).contains(reminderId);

        notificationWorker.processEvent(event);

        ReminderDelivery delivery = reminderDeliveryRepository.findById(UUID.fromString(
                        objectMapper.readTree(event.getPayloadJson()).path("delivery_id").asText()))
                .orElseThrow();
        assertThat(delivery.getStatus()).isEqualTo("sent");

        String reportResponse = mockMvc.perform(get("/api/v1/ledgers/{ledgerId}/reports/monthly", ledgerId)
                        .header("Authorization", bearer(token))
                        .param("year", "2026")
                        .param("month", "3"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        JsonNode reportData = objectMapper.readTree(reportResponse).path("data");
        assertThat(reportData.path("expenseTotal").asDouble()).isGreaterThan(0D);

        mockMvc.perform(post("/api/v1/internal/outbox/claim")
                        .header("X-Internal-Token", TEST_INTERNAL_TOKEN)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isOk());

        mockMvc.perform(post("/api/v1/ledgers/{ledgerId}/reminders/{reminderId}/pause", ledgerId, reminderId)
                        .header("Authorization", bearer(token)))
                .andExpect(status().isOk());

        mockMvc.perform(post("/api/v1/ledgers/{ledgerId}/reminders/{reminderId}/resume", ledgerId, reminderId)
                        .header("Authorization", bearer(token)))
                .andExpect(status().isOk());

        mockMvc.perform(post("/api/v1/ledgers/{ledgerId}/reminders/{reminderId}/complete", ledgerId, reminderId)
                        .header("Authorization", bearer(token)))
                .andExpect(status().isOk());
    }

    private String loginAndGetToken() throws Exception {
        String response = mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "account": "admin",
                                  "password": "ChangeMe123!"
                                }
                                """))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        return objectMapper.readTree(response).path("data").path("access_token").asText();
    }

    private String bearer(String token) {
        return "Bearer " + token;
    }

    private String readDataField(String json, String field) throws Exception {
        return objectMapper.readTree(json).path("data").path(field).asText();
    }
}
