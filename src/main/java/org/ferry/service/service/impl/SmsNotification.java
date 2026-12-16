package org.ferry.service.service.impl;

import org.ferry.service.service.NotificationService;

public class SmsNotification implements NotificationService {
    @Override
    public void validateRecipient(String recipient) {
        if (recipient == null || !recipient.matches("(?:\\+7|8)[0-9]{10}")) {
            throw new IllegalArgumentException("Некорректный номер телефона: " + recipient);
        }
    }

    @Override
    public void sendNotification(String message, String recipient) {
        validateRecipient(recipient);
        try {
            Thread.sleep(1000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.err.println("Отправка SMS прервана.");
            return;
        }
        System.out.printf("[SMS] %s: %s%n", recipient, message);
    }
}
