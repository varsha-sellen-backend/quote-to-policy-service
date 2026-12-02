package dev.varsha.quote.quote;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class QuoteStateMachineTest {

    @DisplayName("AC6 allowed transitions from spec section 4")
    @ParameterizedTest(name = "AC6 {0} --{1}--> {2}")
    @CsvSource({
            "QUOTED,   ACCEPT, ACCEPTED",
            "ACCEPTED, PAY,    PAID",
            "PAID,     ISSUE,  ISSUED"
    })
    void allowedTransitions(QuoteStatus from, QuoteAction action, QuoteStatus expected) {
        assertThat(QuoteStateMachine.next(from, action)).isEqualTo(expected);
    }

    @DisplayName("AC6 every other transition is rejected and names status and action")
    @ParameterizedTest(name = "AC6 {0} --{1}--> rejected")
    @CsvSource({
            "QUOTED,   PAY",
            "QUOTED,   ISSUE",
            "ACCEPTED, ACCEPT",
            "ACCEPTED, ISSUE",
            "PAID,     ACCEPT",
            "PAID,     PAY",
            "ISSUED,   ACCEPT",
            "ISSUED,   PAY",
            "ISSUED,   ISSUE"
    })
    void rejectedTransitions(QuoteStatus from, QuoteAction action) {
        assertThatThrownBy(() -> QuoteStateMachine.next(from, action))
                .isInstanceOf(InvalidQuoteStatusException.class)
                .hasMessageContaining(from.name())
                .hasMessageContaining(action.verb());
    }
}
