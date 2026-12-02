package dev.varsha.quote.quote;

import dev.varsha.quote.common.ApiException;
import java.util.UUID;
import org.springframework.http.HttpStatus;

public class PaymentDeclinedException extends ApiException {

    public PaymentDeclinedException(UUID quoteId) {
        super(HttpStatus.PAYMENT_REQUIRED, "Payment declined",
                "The payment for quote " + quoteId + " was declined. The quote is still ACCEPTED.");
    }
}
