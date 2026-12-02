package dev.varsha.quote.quote.pricing;

import java.math.BigDecimal;
import java.time.Period;
import org.springframework.stereotype.Component;

@Component
public class YoungDriverLoading implements PricingRule {

    private static final int YOUNG_DRIVER_AGE_LIMIT = 25;
    private static final BigDecimal LOADING = new BigDecimal("0.25");

    @Override
    public BigDecimal loading(PricingContext context) {
        int age = Period.between(context.driverBirthDate(), context.quoteDate()).getYears();
        return age < YOUNG_DRIVER_AGE_LIMIT ? LOADING : BigDecimal.ZERO;
    }
}
