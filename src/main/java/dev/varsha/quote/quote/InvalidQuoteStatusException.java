package dev.varsha.quote.quote;

import dev.varsha.quote.common.ApiException;
import org.springframework.http.HttpStatus;

public class InvalidQuoteStatusException extends ApiException {

    public InvalidQuoteStatusException(QuoteStatus current, QuoteAction action) {
        super(HttpStatus.CONFLICT, "Invalid quote status",
                "Cannot " + action.verb() + " a quote in status " + current + ".");
    }
}
