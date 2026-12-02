package dev.varsha.quote.quote;

import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "quotes")
public class Quote {

    static final Duration VALIDITY = Duration.ofDays(30);
    static final String CURRENCY = "EUR";

    @Id
    private UUID id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private QuoteStatus status;

    @Embedded
    private Driver driver;

    @Embedded
    private Vehicle vehicle;

    @Column(name = "claims_last_5_years", nullable = false)
    private int claimsLast5Years;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal premium;

    @Column(nullable = false, length = 3)
    private String currency;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "expires_at", nullable = false)
    private Instant expiresAt;

    @Column(name = "payment_reference")
    private String paymentReference;

    protected Quote() {
    }

    public static Quote create(Driver driver, Vehicle vehicle, int claimsLast5Years, BigDecimal premium, Instant now) {
        Quote quote = new Quote();
        quote.id = UUID.randomUUID();
        quote.status = QuoteStatus.QUOTED;
        quote.driver = driver;
        quote.vehicle = vehicle;
        quote.claimsLast5Years = claimsLast5Years;
        quote.premium = premium;
        quote.currency = CURRENCY;
        quote.createdAt = now;
        quote.expiresAt = now.plus(VALIDITY);
        return quote;
    }

    public void accept(Instant now) {
        QuoteStatus next = QuoteStateMachine.next(status, QuoteAction.ACCEPT);
        if (now.isAfter(expiresAt)) {
            throw new QuoteExpiredException(id, expiresAt);
        }
        status = next;
    }

    /** Fails fast, before any money moves, when the quote cannot be paid. */
    public void ensureCanBePaid() {
        QuoteStateMachine.next(status, QuoteAction.PAY);
    }

    public void markPaid(String paymentReference) {
        status = QuoteStateMachine.next(status, QuoteAction.PAY);
        this.paymentReference = paymentReference;
    }

    public void markIssued() {
        status = QuoteStateMachine.next(status, QuoteAction.ISSUE);
    }

    public UUID getId() {
        return id;
    }

    public QuoteStatus getStatus() {
        return status;
    }

    public Driver getDriver() {
        return driver;
    }

    public Vehicle getVehicle() {
        return vehicle;
    }

    public int getClaimsLast5Years() {
        return claimsLast5Years;
    }

    public BigDecimal getPremium() {
        return premium;
    }

    public String getCurrency() {
        return currency;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getExpiresAt() {
        return expiresAt;
    }

    public String getPaymentReference() {
        return paymentReference;
    }
}
