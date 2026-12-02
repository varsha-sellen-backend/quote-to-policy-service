package dev.varsha.quote.quote;

import dev.varsha.quote.common.ApiException;
import java.time.Instant;
import java.util.UUID;
import org.springframework.http.HttpStatus;

public class QuoteExpiredException extends ApiException {

    public QuoteExpiredException(UUID quoteId, Instant expiresAt) {
        super(HttpStatus.CONFLICT, "Quote expired", "Quote " + quoteId + " expired at " + expiresAt + ".");
    }
}
