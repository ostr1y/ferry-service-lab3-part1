package org.ferry.service.service.impl;

import org.ferry.service.service.NotificationService;

public class EmailNotification implements NotificationService {
    @Override
    public void sendNotification(String message, String recipient) {
        System.out.printf("[EMAIL] %s: %s%n", recipient, message);
    }
}
