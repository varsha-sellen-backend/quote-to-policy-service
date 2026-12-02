package dev.varsha.quote.policy;

import dev.varsha.quote.common.ApiException;
import org.springframework.http.HttpStatus;

public class PolicyNotFoundException extends ApiException {

    public PolicyNotFoundException(String policyNumber) {
        super(HttpStatus.NOT_FOUND, "Policy not found", "No policy exists with number " + policyNumber + ".");
    }
}
