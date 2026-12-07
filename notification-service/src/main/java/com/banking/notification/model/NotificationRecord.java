package com.banking.notification.model;

import java.time.Instant;

public record NotificationRecord(
        Long transactionId,
        Long accountId,
        String status,
        String message,
        Instant sentAt
) {}
