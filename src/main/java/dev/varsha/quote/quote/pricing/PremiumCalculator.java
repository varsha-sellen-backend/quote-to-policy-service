package dev.varsha.quote.quote.pricing;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import org.springframework.stereotype.Component;

/**
 * Premium = base premium x (1 + sum of loadings), rounded once at the end, never below the minimum.
 * Rounding only at the end avoids small differences that come from rounding each step.
 */
@Component
public class PremiumCalculator {

    static final BigDecimal BASE_RATE = new BigDecimal("0.04");
    static final BigDecimal MINIMUM_PREMIUM = new BigDecimal("150.00");

    private final List<PricingRule> rules;

    public PremiumCalculator(List<PricingRule> rules) {
        this.rules = List.copyOf(rules);
    }

    public BigDecimal calculate(PricingContext context) {
        BigDecimal base = context.vehicleValue().multiply(BASE_RATE);
        BigDecimal totalLoading = rules.stream()
                .map(rule -> rule.loading(context))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal premium = base.multiply(BigDecimal.ONE.add(totalLoading))
                .setScale(2, RoundingMode.HALF_UP);
        return premium.max(MINIMUM_PREMIUM);
    }
}
