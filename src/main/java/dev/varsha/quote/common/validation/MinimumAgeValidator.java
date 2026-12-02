package dev.varsha.quote.common.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import java.time.Clock;
import java.time.LocalDate;
import java.time.Period;

/** Spring creates this validator, so the injected {@link Clock} keeps age checks testable. */
public class MinimumAgeValidator implements ConstraintValidator<MinimumAge, LocalDate> {

    private final Clock clock;
    private int minimumAge;

    public MinimumAgeValidator(Clock clock) {
        this.clock = clock;
    }

    @Override
    public void initialize(MinimumAge annotation) {
        this.minimumAge = annotation.value();
    }

    @Override
    public boolean isValid(LocalDate birthDate, ConstraintValidatorContext context) {
        if (birthDate == null) {
            return true;
        }
        return Period.between(birthDate, LocalDate.now(clock)).getYears() >= minimumAge;
    }
}
