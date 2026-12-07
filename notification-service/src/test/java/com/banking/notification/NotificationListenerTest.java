package com.banking.notification;

import com.banking.notification.listener.NotificationListener;
import com.banking.notification.model.TransactionEvent;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;

import static org.junit.jupiter.api.Assertions.*;

class NotificationListenerTest {
    @Test
    void shouldStoreNotificationWhenTransactionEventReceived() {
        NotificationListener listener = new NotificationListener();
        TransactionEvent event = new TransactionEvent(
                42L, 1L, 2L, new BigDecimal("100.00"), "SUCCESSFUL", "Transfer completed", Instant.now()
        );
        listener.handleTransactionEvent(event);
        assertEquals(1, listener.getAll().size());
        assertTrue(listener.getAll().get(0).message().contains("SUCCEEDED"));
    }
}
