package dev.varsha.quote.quote.pricing;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class PremiumCalculatorTest {

    private static final LocalDate QUOTE_DATE = LocalDate.of(2026, 12, 1);

    private final PremiumCalculator calculator =
            new PremiumCalculator(List.of(new YoungDriverLoading(), new ClaimsLoading()));

    @DisplayName("AC1 premium matches the worked examples in the spec")
    @ParameterizedTest(name = "AC1 value {0}, born {1}, claims {2} -> {3}")
    @CsvSource({
            "20000.00, 1990-05-10, 0, 800.00",
            "20000.00, 2003-01-15, 0, 1000.00",
            "20000.00, 1990-05-10, 2, 960.00",
            "20000.00, 2003-01-15, 3, 1240.00",
            "3000.00,  1990-05-10, 0, 150.00",
            "12345.67, 1990-05-10, 1, 543.21"
    })
    void premiumMatchesWorkedExamples(BigDecimal vehicleValue, LocalDate birthDate, int claims, BigDecimal expected) {
        PricingContext context = new PricingContext(vehicleValue, birthDate, claims, QUOTE_DATE);

        BigDecimal premium = calculator.calculate(context);

        assertThat(premium).isEqualTo(expected);
        assertThat(premium.scale()).isEqualTo(2);
    }

    @DisplayName("AC1 driver turning 25 on the quote date is no longer a young driver")
    @ParameterizedTest(name = "AC1 born {0} -> {1}")
    @CsvSource({
            "2001-12-01, 800.00",
            "2001-12-02, 1000.00"
    })
    void youngDriverBoundary(LocalDate birthDate, BigDecimal expected) {
        PricingContext context = new PricingContext(new BigDecimal("20000.00"), birthDate, 0, QUOTE_DATE);

        assertThat(calculator.calculate(context)).isEqualTo(expected);
    }
}
