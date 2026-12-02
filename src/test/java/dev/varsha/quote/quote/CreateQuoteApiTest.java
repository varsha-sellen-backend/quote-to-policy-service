package dev.varsha.quote.quote;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.matchesPattern;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import dev.varsha.quote.support.IntegrationTest;
import dev.varsha.quote.support.QuoteRequests;
import java.math.BigDecimal;
import java.util.Map;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

class CreateQuoteApiTest extends IntegrationTest {

    @Test
    @DisplayName("AC2 valid request creates a QUOTED quote that expires in 30 days")
    void createsQuote() throws Exception {
        mockMvc.perform(post("/api/v1/quotes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(QuoteRequests.validQuote()))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", matchesPattern(".*/api/v1/quotes/[0-9a-f-]{36}$")))
                .andExpect(jsonPath("$.id").isNotEmpty())
                .andExpect(jsonPath("$.status").value("QUOTED"))
                .andExpect(jsonPath("$.premium").value(800.00))
                .andExpect(jsonPath("$.currency").value("EUR"))
                .andExpect(jsonPath("$.createdAt").value("2026-12-01T09:00:00Z"))
                .andExpect(jsonPath("$.expiresAt").value("2026-12-31T09:00:00Z"))
                .andExpect(jsonPath("$.driver.email").value("anna.rossi@example.com"))
                .andExpect(jsonPath("$.vehicle.registration").value("AB123CD"))
                .andExpect(jsonPath("$.claimsLast5Years").value(0));
    }

    @Test
    @DisplayName("AC2 quote is stored with the exact premium")
    void storesQuote() throws Exception {
        mockMvc.perform(post("/api/v1/quotes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(QuoteRequests.validQuote()))
                .andExpect(status().isCreated());

        Map<String, Object> row = jdbcTemplate.queryForMap("select status, premium, currency from quotes");
        assertThat(row.get("status")).isEqualTo("QUOTED");
        assertThat(row.get("premium")).isEqualTo(new BigDecimal("800.00"));
        assertThat(row.get("currency")).isEqualTo("EUR");
    }
}
