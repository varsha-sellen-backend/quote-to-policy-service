package dev.varsha.quote.quote;

import dev.varsha.quote.payment.PaymentGateway;
import dev.varsha.quote.payment.PaymentRequest;
import dev.varsha.quote.payment.PaymentResult;
import dev.varsha.quote.quote.pricing.PremiumCalculator;
import dev.varsha.quote.quote.pricing.PricingContext;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class QuoteService {

    private final QuoteRepository quotes;
    private final PremiumCalculator premiumCalculator;
    private final PaymentGateway paymentGateway;
    private final Clock clock;

    public QuoteService(QuoteRepository quotes, PremiumCalculator premiumCalculator,
                        PaymentGateway paymentGateway, Clock clock) {
        this.quotes = quotes;
        this.premiumCalculator = premiumCalculator;
        this.paymentGateway = paymentGateway;
        this.clock = clock;
    }

    @Transactional
    public Quote create(Driver driver, Vehicle vehicle, int claimsLast5Years) {
        Instant now = clock.instant();
        PricingContext pricing = new PricingContext(
                vehicle.getValue(), driver.getBirthDate(), claimsLast5Years, LocalDate.now(clock));
        BigDecimal premium = premiumCalculator.calculate(pricing);
        return quotes.save(Quote.create(driver, vehicle, claimsLast5Years, premium, now));
    }

    @Transactional(readOnly = true)
    public Quote get(UUID quoteId) {
        return quotes.findById(quoteId).orElseThrow(() -> new QuoteNotFoundException(quoteId));
    }

    @Transactional
    public Quote accept(UUID quoteId) {
        Quote quote = get(quoteId);
        quote.accept(clock.instant());
        return quote;
    }

    @Transactional
    public Quote pay(UUID quoteId, String paymentToken) {
        Quote quote = get(quoteId);
        quote.ensureCanBePaid();
        PaymentResult result = paymentGateway.charge(
                new PaymentRequest(quote.getId(), quote.getPremium(), quote.getCurrency(), paymentToken));
        if (!result.approved()) {
            throw new PaymentDeclinedException(quoteId);
        }
        quote.markPaid(result.reference());
        return quote;
    }
}
