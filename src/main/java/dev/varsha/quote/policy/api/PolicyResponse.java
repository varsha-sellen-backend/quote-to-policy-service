package dev.varsha.quote.policy.api;

import dev.varsha.quote.policy.Policy;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

public record PolicyResponse(
        String policyNumber,
        UUID quoteId,
        BigDecimal premium,
        String currency,
        LocalDate startDate,
        LocalDate endDate,
        Instant issuedAt) {

    public static PolicyResponse from(Policy policy) {
        return new PolicyResponse(
                policy.getPolicyNumber(),
                policy.getQuoteId(),
                policy.getPremium(),
                policy.getCurrency(),
                policy.getStartDate(),
                policy.getEndDate(),
                policy.getIssuedAt());
    }
}
