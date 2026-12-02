package dev.varsha.quote.quote.pricing;

import java.math.BigDecimal;
import org.springframework.stereotype.Component;

@Component
public class ClaimsLoading implements PricingRule {

    private static final BigDecimal LOADING_PER_CLAIM = new BigDecimal("0.10");

    @Override
    public BigDecimal loading(PricingContext context) {
        return LOADING_PER_CLAIM.multiply(BigDecimal.valueOf(context.claimsLast5Years()));
    }
}
