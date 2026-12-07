package com.banking.notification.listener;

import com.banking.notification.config.RabbitConfig;
import com.banking.notification.model.NotificationRecord;
import com.banking.notification.model.TransactionEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
@Component
public class NotificationListener {
    private static final Logger log = LoggerFactory.getLogger(NotificationListener.class);
    private final List<NotificationRecord> notifications = new CopyOnWriteArrayList<>();

    @RabbitListener(queues = RabbitConfig.QUEUE)
    public void handleTransactionEvent(TransactionEvent event) {
        String message = "SUCCESSFUL".equalsIgnoreCase(event.status())
                ? String.format("Transfer #%d of %s from account %d to account %d SUCCEEDED.",
                        event.transactionId(), event.amount(), event.sourceAccountId(), event.destinationAccountId())
                : String.format("Transfer #%d of %s from account %d FAILED (%s).",
                        event.transactionId(), event.amount(), event.sourceAccountId(), event.reason());

        notifications.add(new NotificationRecord(
                event.transactionId(), event.sourceAccountId(), event.status(), message, Instant.now()
        ));
        log.info("[EMAIL/NOTIFICATION SENT] {}", message);
    }

    public List<NotificationRecord> getAll() { return List.copyOf(notifications); }

    public List<NotificationRecord> getByAccount(Long accountId) {
        return notifications.stream().filter(n -> accountId.equals(n.accountId())).toList();
    }
}
