package dev.varsha.quote.payment;

/** Charges a customer. The service only talks to payments through this interface. */
public interface PaymentGateway {

    PaymentResult charge(PaymentRequest request);
}
