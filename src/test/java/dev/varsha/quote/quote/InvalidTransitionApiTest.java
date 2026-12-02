package dev.varsha.quote.quote;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import dev.varsha.quote.support.IntegrationTest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

class InvalidTransitionApiTest extends IntegrationTest {

    @Test
    @DisplayName("AC6 accepting an ACCEPTED quote returns 409 Invalid quote status")
    void acceptingTwiceIsRejected() throws Exception {
        String quoteId = createQuote();
        mockMvc.perform(post("/api/v1/quotes/{id}/accept", quoteId)).andExpect(status().isOk());

        mockMvc.perform(post("/api/v1/quotes/{id}/accept", quoteId))
                .andExpect(status().isConflict())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.title").value("Invalid quote status"))
                .andExpect(jsonPath("$.detail", containsString("ACCEPTED")))
                .andExpect(jsonPath("$.detail", containsString("accept")));

        mockMvc.perform(get("/api/v1/quotes/{id}", quoteId))
                .andExpect(jsonPath("$.status").value("ACCEPTED"));
    }
}
