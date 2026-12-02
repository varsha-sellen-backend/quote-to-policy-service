package dev.varsha.quote.common;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import dev.varsha.quote.quote.pricing.PremiumCalculator;
import dev.varsha.quote.support.IntegrationTest;
import dev.varsha.quote.support.QuoteRequests;
import java.time.Duration;
import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.RequestBuilder;

class ErrorResponseApiTest extends IntegrationTest {

    private static final String UNKNOWN_ID = "6f1c2c5e-0000-4000-8000-000000000000";

    @MockitoSpyBean
    private PremiumCalculator premiumCalculator;

    @Test
    @DisplayName("AC10 unexpected error returns a generic 500 without internals")
    void unexpectedErrorIsGeneric() throws Exception {
        doThrow(new IllegalStateException("select * from quotes where secret = 42"))
                .when(premiumCalculator).calculate(any());

        MvcResult result = mockMvc.perform(post("/api/v1/quotes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(QuoteRequests.validQuote()))
                .andExpect(status().isInternalServerError())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.title").value("Internal error"))
                .andReturn();

        assertNoInternals(result.getResponse().getContentAsString());
    }

    static Stream<Arguments> errorRequests() {
        return Stream.of(
                Arguments.of("validation error", post("/api/v1/quotes").contentType(MediaType.APPLICATION_JSON).content("{}"), 400),
                Arguments.of("malformed JSON", post("/api/v1/quotes").contentType(MediaType.APPLICATION_JSON).content("{\"driver\": "), 400),
                Arguments.of("unknown quote", get("/api/v1/quotes/{id}", UNKNOWN_ID), 404),
                Arguments.of("malformed quote id", get("/api/v1/quotes/{id}", "1 or 1=1"), 404),
                Arguments.of("unknown policy", get("/api/v1/policies/{n}", "POL-2026-000000"), 404));
    }

    @DisplayName("AC10 every error is a complete problem detail without internals")
    @ParameterizedTest(name = "AC10 {0} -> {2}")
    @MethodSource("errorRequests")
    void errorsAreProblemDetails(String description, RequestBuilder request, int expectedStatus) throws Exception {
        MvcResult result = mockMvc.perform(request)
                .andExpect(status().is(expectedStatus))
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.type").exists())
                .andExpect(jsonPath("$.title").exists())
                .andExpect(jsonPath("$.status").value(expectedStatus))
                .andExpect(jsonPath("$.detail").exists())
                .andReturn();

        assertNoInternals(result.getResponse().getContentAsString());
    }

    @Test
    @DisplayName("AC10 business conflicts are complete problem details")
    void conflictIsProblemDetail() throws Exception {
        String quoteId = createQuote();
        clock.advance(Duration.ofDays(31));

        MvcResult result = mockMvc.perform(post("/api/v1/quotes/{id}/accept", quoteId))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.type").exists())
                .andExpect(jsonPath("$.title").exists())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.detail").exists())
                .andReturn();

        assertNoInternals(result.getResponse().getContentAsString());
    }

    private static void assertNoInternals(String body) {
        assertThat(body)
                .doesNotContainIgnoringCase("exception")
                .doesNotContainIgnoringCase("select ")
                .doesNotContain("at dev.varsha")
                .doesNotContain("at org.springframework")
                .doesNotContain("trace");
    }
}
