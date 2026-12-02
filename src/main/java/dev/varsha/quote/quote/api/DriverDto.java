package dev.varsha.quote.quote.api;

import dev.varsha.quote.quote.Driver;
import java.time.LocalDate;

public record DriverDto(String firstName, String lastName, String email, LocalDate birthDate) {

    Driver toDomain() {
        return new Driver(firstName, lastName, email, birthDate);
    }

    static DriverDto from(Driver driver) {
        return new DriverDto(driver.getFirstName(), driver.getLastName(), driver.getEmail(), driver.getBirthDate());
    }
}
