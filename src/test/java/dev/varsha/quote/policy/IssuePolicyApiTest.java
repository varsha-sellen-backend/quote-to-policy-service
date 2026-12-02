package dev.varsha.quote.policy;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.matchesPattern;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import dev.varsha.quote.support.IntegrationTest;
import java.time.Instant;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class IssuePolicyApiTest extends IntegrationTest {

    private static final String POLICY_NUMBER = "POL-2026-\\d{6}";

    @Test
    @DisplayName("AC8 paid quote issues a one year policy and the quote becomes ISSUED")
    void issuesPolicy() throws Exception {
        String quoteId = createPaidQuote();

        mockMvc.perform(post("/api/v1/quotes/{id}/policy", quoteId))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", matchesPattern(".*/api/v1/policies/" + POLICY_NUMBER + "$")))
                .andExpect(jsonPath("$.policyNumber", matchesPattern(POLICY_NUMBER)))
                .andExpect(jsonPath("$.quoteId").value(quoteId))
                .andExpect(jsonPath("$.premium").value(800.00))
                .andExpect(jsonPath("$.currency").value("EUR"))
                .andExpect(jsonPath("$.startDate").value("2026-12-01"))
                .andExpect(jsonPath("$.endDate").value("2027-11-30"))
                .andExpect(jsonPath("$.issuedAt").value("2026-12-01T09:00:00Z"));

        mockMvc.perform(get("/api/v1/quotes/{id}", quoteId))
                .andExpect(jsonPath("$.status").value("ISSUED"));
    }

    @Test
    @DisplayName("AC8 policy numbers are unique")
    void policyNumbersAreUnique() throws Exception {
        String first = issuePolicy(createPaidQuote());
        String second = issuePolicy(createPaidQuote());

        assertThat(first).isNotEqualTo(second);
    }

    @Test
    @DisplayName("AC8 policy starting 29 February follows the spec rule literally (open question in AI_WORKFLOW.md)")
    void leapYearEndDate() throws Exception {
        clock.setInstant(Instant.parse("2028-02-29T10:00:00Z"));
        String quoteId = createPaidQuote();

        mockMvc.perform(post("/api/v1/quotes/{id}/policy", quoteId))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.startDate").value("2028-02-29"))
                .andExpect(jsonPath("$.endDate").value("2029-02-27"));
    }

    @Test
    @DisplayName("AC6 issuing a policy for an ACCEPTED quote returns 409")
    void issuingAcceptedQuoteIsRejected() throws Exception {
        String quoteId = createAcceptedQuote();

        mockMvc.perform(post("/api/v1/quotes/{id}/policy", quoteId))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.title").value("Invalid quote status"));

        assertThat(jdbcTemplate.queryForObject("select count(*) from policies", Integer.class)).isZero();
    }

    @Test
    @DisplayName("AC6 issuing a second policy for the same quote returns 409")
    void issuingTwiceIsRejected() throws Exception {
        String quoteId = createPaidQuote();
        issuePolicy(quoteId);

        mockMvc.perform(post("/api/v1/quotes/{id}/policy", quoteId))
                .andExpect(status().isConflict());
    }

    private String issuePolicy(String quoteId) throws Exception {
        String body = mockMvc.perform(post("/api/v1/quotes/{id}/policy", quoteId))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return JsonPath.read(body, "$.policyNumber");
    }
}
