package dev.varsha.quote.quote.api;

import dev.varsha.quote.quote.Vehicle;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import java.math.BigDecimal;

public record VehicleDto(
        @NotNull @Pattern(regexp = "[A-Z0-9]{5,10}", message = "must be 5 to 10 upper case letters or digits")
        String registration,
        @NotNull @DecimalMin("1000.00") @DecimalMax("200000.00") @Digits(integer = 6, fraction = 2)
        BigDecimal value) {

    Vehicle toDomain() {
        return new Vehicle(registration, value);
    }

    static VehicleDto from(Vehicle vehicle) {
        return new VehicleDto(vehicle.getRegistration(), vehicle.getValue());
    }
}
