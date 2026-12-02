package dev.varsha.quote.quote;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import dev.varsha.quote.support.IntegrationTest;
import java.time.Duration;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

class AcceptQuoteApiTest extends IntegrationTest {

    @Test
    @DisplayName("AC5 QUOTED quote that has not expired is accepted")
    void acceptsQuote() throws Exception {
        String quoteId = createQuote();

        mockMvc.perform(post("/api/v1/quotes/{id}/accept", quoteId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("ACCEPTED"));

        mockMvc.perform(get("/api/v1/quotes/{id}", quoteId))
                .andExpect(jsonPath("$.status").value("ACCEPTED"));
    }

    @Test
    @DisplayName("AC5 quote can still be accepted at the exact expiry time")
    void acceptsAtExpiryInstant() throws Exception {
        String quoteId = createQuote();
        clock.advance(Duration.ofDays(30));

        mockMvc.perform(post("/api/v1/quotes/{id}/accept", quoteId))
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("AC5 expired quote returns 409 Quote expired and stays QUOTED")
    void rejectsExpiredQuote() throws Exception {
        String quoteId = createQuote();
        clock.advance(Duration.ofDays(30).plusSeconds(1));

        mockMvc.perform(post("/api/v1/quotes/{id}/accept", quoteId))
                .andExpect(status().isConflict())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.title").value("Quote expired"));

        mockMvc.perform(get("/api/v1/quotes/{id}", quoteId))
                .andExpect(jsonPath("$.status").value("QUOTED"));
    }

    @Test
    @DisplayName("AC5 accepting an unknown quote returns 404")
    void unknownQuoteReturns404() throws Exception {
        mockMvc.perform(post("/api/v1/quotes/{id}/accept", "6f1c2c5e-0000-4000-8000-000000000000"))
                .andExpect(status().isNotFound());
    }
}
