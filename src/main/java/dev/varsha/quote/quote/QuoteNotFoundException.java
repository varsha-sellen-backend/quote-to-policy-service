package dev.varsha.quote.quote;

import dev.varsha.quote.common.ApiException;
import java.util.UUID;
import org.springframework.http.HttpStatus;

public class QuoteNotFoundException extends ApiException {

    public QuoteNotFoundException(UUID quoteId) {
        super(HttpStatus.NOT_FOUND, "Quote not found", "No quote exists with id " + quoteId + ".");
    }
}
