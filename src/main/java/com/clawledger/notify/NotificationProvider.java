package com.clawledger.notify;

import com.clawledger.domain.NotificationChannel;

import java.util.Map;

public interface NotificationProvider {
    boolean supports(String type);

    NotificationResult send(NotificationChannel channel, Map<String, Object> payload);
}
