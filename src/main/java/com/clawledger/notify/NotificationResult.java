package com.clawledger.notify;

public record NotificationResult(
        boolean success,
        String providerMessageId,
        String error
) {
    public static NotificationResult success(String providerMessageId) {
        return new NotificationResult(true, providerMessageId, null);
    }

    public static NotificationResult failure(String error) {
        return new NotificationResult(false, null, error);
    }
}
