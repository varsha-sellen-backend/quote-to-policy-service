package dev.varsha.quote.quote;

import java.util.EnumMap;
import java.util.Map;

/** The only allowed status changes of a quote (spec section 4). Anything else is rejected. */
public final class QuoteStateMachine {

    private static final Map<QuoteStatus, Map<QuoteAction, QuoteStatus>> TRANSITIONS = new EnumMap<>(Map.of(
            QuoteStatus.QUOTED, Map.of(QuoteAction.ACCEPT, QuoteStatus.ACCEPTED),
            QuoteStatus.ACCEPTED, Map.of(QuoteAction.PAY, QuoteStatus.PAID),
            QuoteStatus.PAID, Map.of(QuoteAction.ISSUE, QuoteStatus.ISSUED),
            QuoteStatus.ISSUED, Map.of()));

    private QuoteStateMachine() {
    }

    public static QuoteStatus next(QuoteStatus current, QuoteAction action) {
        QuoteStatus next = TRANSITIONS.get(current).get(action);
        if (next == null) {
            throw new InvalidQuoteStatusException(current, action);
        }
        return next;
    }
}
