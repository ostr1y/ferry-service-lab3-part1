package org.ferry.service.model;

import org.ferry.service.exception.InsufficientFundsException;
import org.ferry.service.exception.InvalidTicketException;
import org.ferry.service.exception.PromoCodeExpiredException;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

public abstract class FerryTicket {
    private final String ownerName;
    private final String routeName;
    private final double basePrice;
    private final String ticketClass;
    private final double classModifier;
    private final List<PromoCode> appliedPromos = new ArrayList<>();
    private double balance;

    protected FerryTicket(String ownerName, String routeName, double basePrice, double balance) {
        this(ownerName, routeName, basePrice, "обычный", balance);
    }

    protected FerryTicket(String ownerName, String routeName, double basePrice,
                          String ticketClass, double balance) {
        if (ownerName == null || ownerName.isBlank()) {
            throw new InvalidTicketException("Укажите имя владельца билета.");
        }
        if (!Double.isFinite(basePrice) || basePrice <= 0) {
            throw new InvalidTicketException("Базовая цена билета должна быть больше нуля.");
        }
        if (routeName == null || routeName.isBlank()) {
            throw new InvalidTicketException("Укажите маршрут.");
        }
        if (!Double.isFinite(balance) || balance < 0) {
            throw new InvalidTicketException("Баланс должен быть неотрицательным числом.");
        }
        if (ticketClass == null) {
            throw new InvalidTicketException("Укажите класс билета.");
        }
        this.ownerName = ownerName.strip();
        this.routeName = routeName.strip();
        this.basePrice = basePrice;
        this.balance = roundPrice(balance);
        this.ticketClass = ticketClass.strip().toLowerCase(Locale.ROOT);
        this.classModifier = switch (this.ticketClass) {
            case "эконом" -> 1.0;
            case "обычный" -> 1.2;
            case "комфорт" -> 1.5;
            default -> throw new InvalidTicketException("Неизвестный класс билета: " + this.ticketClass);
        };
    }

    public void addPromo(PromoCode promo) {
        if (promo == null) {
            throw new IllegalArgumentException("Промокод не может быть null.");
        }
        appliedPromos.add(promo);
    }

    public abstract double calculateFinalPrice() throws PromoCodeExpiredException;

    protected double calculateBaseFare() {
        return roundPrice(basePrice * classModifier);
    }

    protected Iterable<PromoCode> getAppliedPromos() {
        return Collections.unmodifiableList(appliedPromos);
    }

    protected static double roundPrice(double price) {
        return Math.round(price * 100.0) / 100.0;
    }

    public void debit(double amount) throws InsufficientFundsException {
        if (!Double.isFinite(amount) || amount < 0) {
            throw new IllegalArgumentException("Некорректная сумма списания.");
        }
        if (balance < amount) {
            throw new InsufficientFundsException(String.format(Locale.ROOT,
                    "У клиента %s недостаточно средств. Нужно %.2f руб., доступно %.2f руб.",
                    ownerName, amount, balance));
        }
        balance = roundPrice(balance - amount);
    }

    public String getOwnerName() {
        return ownerName;
    }

    public String getRouteName() {
        return routeName;
    }

    public double getBasePrice() {
        return basePrice;
    }

    public String getTicketClass() {
        return ticketClass;
    }

    public double getBalance() {
        return balance;
    }
}
