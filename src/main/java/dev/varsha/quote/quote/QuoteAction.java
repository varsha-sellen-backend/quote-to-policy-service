package dev.varsha.quote.quote;

public enum QuoteAction {
    ACCEPT("accept"),
    PAY("pay"),
    ISSUE("issue a policy for");

    private final String verb;

    QuoteAction(String verb) {
        this.verb = verb;
    }

    public String verb() {
        return verb;
    }
}
