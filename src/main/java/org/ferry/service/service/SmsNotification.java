package org.ferry.service.service;

public class SmsNotification implements NotificationService {
    @Override
    public void validateRecipient(String recipient) {
        if (recipient == null || !recipient.matches("(?:\\+7|8)[0-9]{10}")) {
            throw new IllegalArgumentException("Некорректный номер телефона: " + recipient);
        }
    }

    @Override
    public void sendNotification(String message, String recipient) {
        System.out.printf("[SMS] %s: %s%n", recipient, message);
    }
}
