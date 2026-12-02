package dev.varsha.quote.payment;

import java.math.BigDecimal;
import java.util.UUID;

public record PaymentRequest(UUID quoteId, BigDecimal amount, String currency, String paymentToken) {
}
