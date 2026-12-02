package dev.varsha.quote.policy;

import dev.varsha.quote.quote.Quote;
import dev.varsha.quote.quote.QuoteNotFoundException;
import dev.varsha.quote.quote.QuoteRepository;
import java.time.Clock;
import java.time.LocalDate;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PolicyService {

    private final QuoteRepository quotes;
    private final PolicyRepository policies;
    private final PolicyNumberGenerator policyNumbers;
    private final Clock clock;

    public PolicyService(QuoteRepository quotes, PolicyRepository policies,
                         PolicyNumberGenerator policyNumbers, Clock clock) {
        this.quotes = quotes;
        this.policies = policies;
        this.policyNumbers = policyNumbers;
        this.clock = clock;
    }

    @Transactional
    public Policy issue(UUID quoteId) {
        Quote quote = quotes.findById(quoteId).orElseThrow(() -> new QuoteNotFoundException(quoteId));
        quote.markIssued();
        LocalDate issueDate = LocalDate.now(clock);
        Policy policy = Policy.issue(policyNumbers.next(issueDate), quote, issueDate, clock.instant());
        return policies.save(policy);
    }

    @Transactional(readOnly = true)
    public Policy get(String policyNumber) {
        return policies.findById(policyNumber).orElseThrow(() -> new PolicyNotFoundException(policyNumber));
    }
}
