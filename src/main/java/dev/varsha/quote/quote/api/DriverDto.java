package dev.varsha.quote.quote.api;

import dev.varsha.quote.common.validation.MinimumAge;
import dev.varsha.quote.quote.Driver;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

public record DriverDto(
        @NotBlank @Size(max = 100) String firstName,
        @NotBlank @Size(max = 100) String lastName,
        @NotBlank @Email @Size(max = 254) String email,
        @NotNull @MinimumAge(18) LocalDate birthDate) {

    Driver toDomain() {
        return new Driver(firstName, lastName, email, birthDate);
    }

    static DriverDto from(Driver driver) {
        return new DriverDto(driver.getFirstName(), driver.getLastName(), driver.getEmail(), driver.getBirthDate());
    }
}
