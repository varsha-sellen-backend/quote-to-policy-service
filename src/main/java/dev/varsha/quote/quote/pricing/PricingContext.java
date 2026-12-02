package dev.varsha.quote.quote.pricing;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Everything a pricing rule may look at. */
public record PricingContext(
        BigDecimal vehicleValue,
        LocalDate driverBirthDate,
        int claimsLast5Years,
        LocalDate quoteDate) {
}
