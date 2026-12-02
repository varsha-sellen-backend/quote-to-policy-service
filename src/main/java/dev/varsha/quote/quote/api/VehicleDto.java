package dev.varsha.quote.quote.api;

import dev.varsha.quote.quote.Vehicle;
import java.math.BigDecimal;

public record VehicleDto(String registration, BigDecimal value) {

    Vehicle toDomain() {
        return new Vehicle(registration, value);
    }

    static VehicleDto from(Vehicle vehicle) {
        return new VehicleDto(vehicle.getRegistration(), vehicle.getValue());
    }
}
