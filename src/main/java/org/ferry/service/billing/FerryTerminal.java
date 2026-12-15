package org.ferry.service.billing;

import org.ferry.service.exception.DuplicateTicketException;
import org.ferry.service.exception.InsufficientFundsException;
import org.ferry.service.exception.InvalidEmailException;
import org.ferry.service.exception.PromoCodeExpiredException;
import org.ferry.service.exception.TicketNotFoundException;
import org.ferry.service.model.FerryTicket;
import org.ferry.service.service.NotificationService;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.regex.Pattern;

public class FerryTerminal {
    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("[A-Za-z0-9_+%-]+(?:\\.[A-Za-z0-9_+%-]+)*@"
                    + "(?:[A-Za-z0-9](?:[A-Za-z0-9-]*[A-Za-z0-9])?\\.)+[A-Za-z]{2,}");
    private static int totalOrdersCount;
    private static double totalRevenue;

    private final Map<String, FerryTicket> database = new HashMap<>();
    private final NotificationService notificationService;

    public FerryTerminal(NotificationService notificationService) {
        this.notificationService = Objects.requireNonNull(notificationService);
    }

    public void registerTicket(String email, FerryTicket ticket) throws DuplicateTicketException {
        if (email == null || !EMAIL_PATTERN.matcher(email).matches()) {
            throw new InvalidEmailException("Некорректный email: " + email);
        }
        String key = email.toLowerCase(Locale.ROOT);
        if (database.containsKey(key)) {
            throw new DuplicateTicketException("На email " + email + " уже зарегистрирован билет.");
        }
        if (ticket == null) {
            throw new IllegalArgumentException("Билет не может быть null.");
        }
        database.put(key, ticket);
    }

    public void processPaymentByEmail(String email)
            throws TicketNotFoundException, PromoCodeExpiredException, InsufficientFundsException {
        processPaymentByEmail(email, email);
    }

    public void processPaymentByEmail(String email, String contact)
            throws TicketNotFoundException, PromoCodeExpiredException, InsufficientFundsException {
        String key = email == null ? null : email.toLowerCase(Locale.ROOT);
        FerryTicket ticket = database.get(key);
        if (ticket == null) {
            throw new TicketNotFoundException("Билет для email " + email + " не зарегистрирован.");
        }

        double price = ticket.calculateFinalPrice();
        notificationService.validateRecipient(contact);
        ticket.debit(price);
        totalOrdersCount++;
        totalRevenue += price;
        String receipt = String.format(Locale.ROOT,
                "%s, оплата %.2f руб. прошла. Маршрут: %s. Класс: %s. Остаток: %.2f руб.",
                ticket.getOwnerName(), price, ticket.getRouteName(), ticket.getTicketClass(), ticket.getBalance());
        notificationService.sendNotification(receipt, contact);
    }

    public static void printGlobalStats() {
        System.out.println("Успешных оплат: " + totalOrdersCount);
        System.out.printf(Locale.ROOT, "Общая выручка: %.2f руб.%n", totalRevenue);
    }
}
