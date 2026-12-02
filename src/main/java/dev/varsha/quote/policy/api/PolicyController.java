package dev.varsha.quote.policy.api;

import dev.varsha.quote.policy.Policy;
import dev.varsha.quote.policy.PolicyService;
import java.net.URI;
import java.util.UUID;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@RestController
@RequestMapping("/api/v1")
public class PolicyController {

    private final PolicyService policyService;

    public PolicyController(PolicyService policyService) {
        this.policyService = policyService;
    }

    @PostMapping("/quotes/{quoteId}/policy")
    public ResponseEntity<PolicyResponse> issue(@PathVariable UUID quoteId) {
        Policy policy = policyService.issue(quoteId);
        URI location = ServletUriComponentsBuilder.fromCurrentContextPath()
                .path("/api/v1/policies/{policyNumber}")
                .buildAndExpand(policy.getPolicyNumber())
                .toUri();
        return ResponseEntity.created(location).body(PolicyResponse.from(policy));
    }

    @GetMapping("/policies/{policyNumber}")
    public PolicyResponse get(@PathVariable String policyNumber) {
        return PolicyResponse.from(policyService.get(policyNumber));
    }
}
