package dev.varsha.quote.quote;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import java.time.LocalDate;

@Embeddable
public class Driver {

    @Column(name = "driver_first_name", nullable = false)
    private String firstName;

    @Column(name = "driver_last_name", nullable = false)
    private String lastName;

    @Column(name = "driver_email", nullable = false)
    private String email;

    @Column(name = "driver_birth_date", nullable = false)
    private LocalDate birthDate;

    protected Driver() {
    }

    public Driver(String firstName, String lastName, String email, LocalDate birthDate) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.birthDate = birthDate;
    }

    public String getFirstName() {
        return firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public String getEmail() {
        return email;
    }

    public LocalDate getBirthDate() {
        return birthDate;
    }
}
