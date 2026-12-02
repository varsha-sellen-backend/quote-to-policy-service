package dev.varsha.quote.policy;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import dev.varsha.quote.support.IntegrationTest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

class GetPolicyApiTest extends IntegrationTest {

    @Test
    @DisplayName("AC9 issued policy is returned")
    void returnsPolicy() throws Exception {
        String quoteId = createPaidQuote();
        String body = mockMvc.perform(post("/api/v1/quotes/{id}/policy", quoteId))
                .andReturn().getResponse().getContentAsString();
        String policyNumber = JsonPath.read(body, "$.policyNumber");

        mockMvc.perform(get("/api/v1/policies/{number}", policyNumber))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.policyNumber").value(policyNumber))
                .andExpect(jsonPath("$.quoteId").value(quoteId))
                .andExpect(jsonPath("$.premium").value(800.00))
                .andExpect(jsonPath("$.startDate").value("2026-12-01"))
                .andExpect(jsonPath("$.endDate").value("2027-11-30"));
    }

    @Test
    @DisplayName("AC9 unknown policy number returns 404 problem detail")
    void unknownPolicyReturns404() throws Exception {
        mockMvc.perform(get("/api/v1/policies/{number}", "POL-2026-999999"))
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.title").value("Policy not found"));
    }
}
