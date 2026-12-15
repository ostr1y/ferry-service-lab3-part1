package org.ferry.service.model;

import org.ferry.service.exception.PromoCodeExpiredException;

import java.time.LocalDate;

public class PassengerTicket extends FerryTicket {
    public PassengerTicket(String ownerName, String routeName, double basePrice, double balance) {
        super(ownerName, routeName, basePrice, balance);
    }

    public PassengerTicket(String ownerName, String routeName, double basePrice,
                           String ticketClass, double balance) {
        super(ownerName, routeName, basePrice, ticketClass, balance);
    }

    @Override
    public double calculateFinalPrice() throws PromoCodeExpiredException {
        double price = calculateBaseFare();
        LocalDate today = LocalDate.now();
        for (PromoCode promo : getAppliedPromos()) {
            price = promo.applyDiscount(price, today);
        }
        return roundPrice(price);
    }
}
