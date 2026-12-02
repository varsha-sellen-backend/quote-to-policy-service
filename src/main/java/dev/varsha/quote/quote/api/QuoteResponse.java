package dev.varsha.quote.quote.api;

import dev.varsha.quote.quote.Quote;
import dev.varsha.quote.quote.QuoteStatus;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record QuoteResponse(
        UUID id,
        QuoteStatus status,
        BigDecimal premium,
        String currency,
        Instant createdAt,
        Instant expiresAt,
        DriverDto driver,
        VehicleDto vehicle,
        int claimsLast5Years,
        String paymentReference) {

    public static QuoteResponse from(Quote quote) {
        return new QuoteResponse(
                quote.getId(),
                quote.getStatus(),
                quote.getPremium(),
                quote.getCurrency(),
                quote.getCreatedAt(),
                quote.getExpiresAt(),
                DriverDto.from(quote.getDriver()),
                VehicleDto.from(quote.getVehicle()),
                quote.getClaimsLast5Years(),
                quote.getPaymentReference());
    }
}
