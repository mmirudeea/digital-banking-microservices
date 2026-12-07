package com.banking.notification.model;

import java.math.BigDecimal;
import java.time.Instant;

public record TransactionEvent(
        Long transactionId,
        Long sourceAccountId,
        Long destinationAccountId,
        BigDecimal amount,
        String status,
        String reason,
        Instant timestamp
) {}
