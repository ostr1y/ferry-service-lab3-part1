package org.ferry.service.model;

import org.ferry.service.exception.InvalidTicketException;

import java.util.Locale;

public final class CarPlace {
    private final String vehicleType;
    private double baseCost;

    public CarPlace(String vehicleType, double baseCost) {
        if (vehicleType == null || !vehicleType.matches("(?i)nothing|motorcycle|car")) {
            throw new InvalidTicketException("Неизвестный тип транспорта: " + vehicleType);
        }
        this.vehicleType = vehicleType.toLowerCase(Locale.ROOT);
        setBaseCost(baseCost);
    }

    public String getVehicleType() {
        return vehicleType;
    }

    public double getBaseCost() {
        return baseCost;
    }

    public void setBaseCost(double baseCost) {
        if (!Double.isFinite(baseCost) || baseCost < 0) {
            throw new InvalidTicketException("Стоимость места для транспорта не может быть отрицательной.");
        }
        this.baseCost = baseCost;
    }
}
