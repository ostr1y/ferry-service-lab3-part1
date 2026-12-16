package org.ferry.service;

import org.ferry.service.billing.FerryTerminal;
import org.ferry.service.exception.DuplicateTicketException;
import org.ferry.service.exception.InsufficientFundsException;
import org.ferry.service.exception.InvalidEmailException;
import org.ferry.service.exception.InvalidPromoCodeException;
import org.ferry.service.exception.InvalidTicketException;
import org.ferry.service.exception.PromoCodeExpiredException;
import org.ferry.service.exception.TicketNotFoundException;
import org.ferry.service.model.CarPlace;
import org.ferry.service.model.FerryTicket;
import org.ferry.service.model.PassengerTicket;
import org.ferry.service.model.PromoCode;
import org.ferry.service.model.VehicleTicket;
import org.ferry.service.service.impl.EmailNotification;
import org.ferry.service.service.impl.SmsNotification;

import java.time.LocalDate;
import java.util.List;

public class Main {
    public static void main(String[] args) {
        FerryTerminal terminal = new FerryTerminal(new EmailNotification());
        FerryTerminal smsTerminal = new FerryTerminal(new SmsNotification());
        LocalDate today = LocalDate.now();
        PromoCode weekend = new PromoCode("WEEKEND", 10, today.plusDays(7));
        PromoCode loyalty = new PromoCode("LOYALTY", 5, today.plusDays(14));

        FerryTicket passenger = new PassengerTicket("Анна", "Маршрут 1", 100.0, 500.0);
        FerryTicket vehicle = new VehicleTicket("Иван", "Маршрут 2", 180.0, "обычный",
                new CarPlace("car", 50.0), 5, 5_000.0);
        FerryTicket lowBalance = new PassengerTicket("Олег", "Маршрут 3", 200.0, "эконом", 50.0);
        for (FerryTicket ticket : List.of(passenger, vehicle, lowBalance)) {
            ticket.addPromo(weekend);
            ticket.addPromo(loyalty);
        }

        try {
            terminal.registerTicket("anna@example.com", passenger);
            smsTerminal.registerTicket("ivan@example.com", vehicle);
            terminal.registerTicket("oleg@example.com", lowBalance);

            System.out.println("1. Оплата зарегистрированного билета");
            terminal.processPaymentByEmail("anna@example.com");

            System.out.println("\n2. Оплата по неизвестному email");
            try {
                terminal.processPaymentByEmail("fake@mail.com");
            } catch (TicketNotFoundException exception) {
                printError(exception);
            }

            System.out.println("\n3. Некорректные данные билета");
            try {
                new PassengerTicket("Анна", "Маршрут 1", -100.0, 500.0);
            } catch (InvalidTicketException exception) {
                printError(exception);
            }

            try {
                new PassengerTicket("   ", "Маршрут 1", 100.0, 500.0);
            } catch (InvalidTicketException exception) {
                printError(exception);
            }

            System.out.println("\n4. Повторная регистрация email");
            try {
                terminal.registerTicket("ANNA@example.com", vehicle);
            } catch (DuplicateTicketException exception) {
                printError(exception);
            }

            System.out.println("\n5. Неверный email");
            try {
                terminal.registerTicket("anna@example", passenger);
            } catch (InvalidEmailException exception) {
                printError(exception);
            }

            System.out.println("\n6. Некорректный промокод");
            try {
                new PromoCode("BAD CODE", 10, today);
            } catch (InvalidPromoCodeException exception) {
                printError(exception);
            }

            System.out.println("\n7. Недостаточно средств");
            try {
                terminal.processPaymentByEmail("oleg@example.com");
            } catch (InsufficientFundsException exception) {
                printError(exception);
            }

            System.out.println("\n8. Оплата транспортного билета");
            smsTerminal.processPaymentByEmail("ivan@example.com", "+79000000000");

            System.out.println("\n9. Просроченный промокод");
            vehicle.addPromo(new PromoCode("OLD", 20, today.minusDays(1)));
            try {
                smsTerminal.processPaymentByEmail("ivan@example.com", "+79000000000");
            } catch (PromoCodeExpiredException exception) {
                printError(exception);
            }

            System.out.println("\n10. Добавление null вместо промокода");
            try {
                passenger.addPromo(null);
            } catch (IllegalArgumentException exception) {
                printError(exception);
            }
        } catch (DuplicateTicketException | TicketNotFoundException |
                 PromoCodeExpiredException | InsufficientFundsException exception) {
            printError(exception);
        } finally {
            System.out.println("\nИтоги демонстрации");
            FerryTerminal.printGlobalStats();
        }
    }

    private static void printError(Exception exception) {
        System.out.printf("%s: %s%n", exception.getClass().getSimpleName(), exception.getMessage());
    }
}
