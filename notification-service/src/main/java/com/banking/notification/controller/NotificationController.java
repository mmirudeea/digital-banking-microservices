package com.banking.notification.controller;

import com.banking.notification.listener.NotificationListener;
import com.banking.notification.model.NotificationRecord;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {
    private final NotificationListener listener;

    public NotificationController(NotificationListener listener) {
        this.listener = listener;
    }

    @GetMapping
    public List<NotificationRecord> getAllNotifications() {
        return listener.getAll();
    }

    @GetMapping("/account/{accountId}")
    public List<NotificationRecord> getByAccount(@PathVariable Long accountId) {
        return listener.getByAccount(accountId);
    }
}
