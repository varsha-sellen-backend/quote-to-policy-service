package dev.varsha.quote.policy;

import dev.varsha.quote.quote.Quote;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "policies")
public class Policy {

    @Id
    @Column(name = "policy_number")
    private String policyNumber;

    @Column(name = "quote_id", nullable = false, unique = true)
    private UUID quoteId;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal premium;

    @Column(nullable = false, length = 3)
    private String currency;

    @Column(name = "start_date", nullable = false)
    private LocalDate startDate;

    @Column(name = "end_date", nullable = false)
    private LocalDate endDate;

    @Column(name = "issued_at", nullable = false)
    private Instant issuedAt;

    protected Policy() {
    }

    /** A policy runs for one year: from the issue date to the day before its first anniversary. */
    static Policy issue(String policyNumber, Quote quote, LocalDate issueDate, Instant issuedAt) {
        Policy policy = new Policy();
        policy.policyNumber = policyNumber;
        policy.quoteId = quote.getId();
        policy.premium = quote.getPremium();
        policy.currency = quote.getCurrency();
        policy.startDate = issueDate;
        policy.endDate = issueDate.plusYears(1).minusDays(1);
        policy.issuedAt = issuedAt;
        return policy;
    }

    public String getPolicyNumber() {
        return policyNumber;
    }

    public UUID getQuoteId() {
        return quoteId;
    }

    public BigDecimal getPremium() {
        return premium;
    }

    public String getCurrency() {
        return currency;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public Instant getIssuedAt() {
        return issuedAt;
    }
}
