package dev.varsha.quote.quote;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import dev.varsha.quote.support.IntegrationTest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

class GetQuoteApiTest extends IntegrationTest {

    @Test
    @DisplayName("AC4 stored quote is returned")
    void returnsQuote() throws Exception {
        String quoteId = createQuote();

        mockMvc.perform(get("/api/v1/quotes/{id}", quoteId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(quoteId))
                .andExpect(jsonPath("$.status").value("QUOTED"))
                .andExpect(jsonPath("$.premium").value(800.00));
    }

    @Test
    @DisplayName("AC4 unknown quote id returns 404 problem detail")
    void unknownQuoteReturns404() throws Exception {
        mockMvc.perform(get("/api/v1/quotes/{id}", "6f1c2c5e-0000-4000-8000-000000000000"))
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.title").value("Quote not found"));
    }

    @Test
    @DisplayName("AC4 id that is not a UUID returns 404 problem detail")
    void malformedIdReturns404() throws Exception {
        mockMvc.perform(get("/api/v1/quotes/{id}", "not-a-uuid"))
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON));
    }
}
