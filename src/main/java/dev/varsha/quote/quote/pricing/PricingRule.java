package dev.varsha.quote.quote.pricing;

import java.math.BigDecimal;

/**
 * A risk loading, expressed as a fraction of the base premium (0.25 means +25%).
 * New risk factors are added as new implementations; existing rules and the calculator stay unchanged.
 */
public interface PricingRule {

    BigDecimal loading(PricingContext context);
}
