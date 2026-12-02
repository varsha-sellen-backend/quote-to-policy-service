package dev.varsha.quote.payment;

import java.util.UUID;
import org.springframework.stereotype.Component;

/** Stand in for a real provider: declines {@value #DECLINED_TOKEN}, approves everything else. */
@Component
public class MockPaymentGateway implements PaymentGateway {

    public static final String DECLINED_TOKEN = "tok_declined";

    @Override
    public PaymentResult charge(PaymentRequest request) {
        if (DECLINED_TOKEN.equals(request.paymentToken())) {
            return PaymentResult.declined();
        }
        return PaymentResult.approved("PAY-" + UUID.randomUUID());
    }
}
