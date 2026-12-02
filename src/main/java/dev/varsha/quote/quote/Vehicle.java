package dev.varsha.quote.quote;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import java.math.BigDecimal;

@Embeddable
public class Vehicle {

    @Column(name = "vehicle_registration", nullable = false)
    private String registration;

    @Column(name = "vehicle_value", nullable = false, precision = 12, scale = 2)
    private BigDecimal value;

    protected Vehicle() {
    }

    public Vehicle(String registration, BigDecimal value) {
        this.registration = registration;
        this.value = value;
    }

    public String getRegistration() {
        return registration;
    }

    public BigDecimal getValue() {
        return value;
    }
}
