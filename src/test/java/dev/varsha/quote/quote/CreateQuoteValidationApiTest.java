package dev.varsha.quote.quote;

import static dev.varsha.quote.support.QuoteRequests.quote;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import dev.varsha.quote.support.IntegrationTest;
import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.http.MediaType;

class CreateQuoteValidationApiTest extends IntegrationTest {

    static Stream<Arguments> invalidRequests() {
        return Stream.of(
                Arguments.of("missing first name", quote(null, "Rossi", "anna@example.com", "1990-05-10", "AB123CD", "20000.00", "0"), "driver.firstName"),
                Arguments.of("blank last name", quote("Anna", " ", "anna@example.com", "1990-05-10", "AB123CD", "20000.00", "0"), "driver.lastName"),
                Arguments.of("missing email", quote("Anna", "Rossi", null, "1990-05-10", "AB123CD", "20000.00", "0"), "driver.email"),
                Arguments.of("invalid email", quote("Anna", "Rossi", "not-an-email", "1990-05-10", "AB123CD", "20000.00", "0"), "driver.email"),
                Arguments.of("missing birth date", quote("Anna", "Rossi", "anna@example.com", null, "AB123CD", "20000.00", "0"), "driver.birthDate"),
                Arguments.of("driver is 17", quote("Anna", "Rossi", "anna@example.com", "2008-12-02", "AB123CD", "20000.00", "0"), "driver.birthDate"),
                Arguments.of("missing registration", quote("Anna", "Rossi", "anna@example.com", "1990-05-10", null, "20000.00", "0"), "vehicle.registration"),
                Arguments.of("registration too short", quote("Anna", "Rossi", "anna@example.com", "1990-05-10", "AB12", "20000.00", "0"), "vehicle.registration"),
                Arguments.of("registration lower case", quote("Anna", "Rossi", "anna@example.com", "1990-05-10", "ab123cd", "20000.00", "0"), "vehicle.registration"),
                Arguments.of("missing vehicle value", quote("Anna", "Rossi", "anna@example.com", "1990-05-10", "AB123CD", null, "0"), "vehicle.value"),
                Arguments.of("vehicle value too low", quote("Anna", "Rossi", "anna@example.com", "1990-05-10", "AB123CD", "999.99", "0"), "vehicle.value"),
                Arguments.of("vehicle value too high", quote("Anna", "Rossi", "anna@example.com", "1990-05-10", "AB123CD", "200000.01", "0"), "vehicle.value"),
                Arguments.of("vehicle value with 3 decimals", quote("Anna", "Rossi", "anna@example.com", "1990-05-10", "AB123CD", "20000.001", "0"), "vehicle.value"),
                Arguments.of("missing claims", quote("Anna", "Rossi", "anna@example.com", "1990-05-10", "AB123CD", "20000.00", null), "claimsLast5Years"),
                Arguments.of("negative claims", quote("Anna", "Rossi", "anna@example.com", "1990-05-10", "AB123CD", "20000.00", "-1"), "claimsLast5Years"),
                Arguments.of("four claims", quote("Anna", "Rossi", "anna@example.com", "1990-05-10", "AB123CD", "20000.00", "4"), "claimsLast5Years"));
    }

    @DisplayName("AC3 invalid request returns 400 naming the field and stores nothing")
    @ParameterizedTest(name = "AC3 {0} -> 400 on {2}")
    @MethodSource("invalidRequests")
    void rejectsInvalidRequest(String description, String body, String field) throws Exception {
        mockMvc.perform(post("/api/v1/quotes").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.errors[*].field", hasItem(field)));

        assertThat(jdbcTemplate.queryForObject("select count(*) from quotes", Integer.class)).isZero();
    }

    @Test
    @DisplayName("AC3 boundary values are accepted (18 today, 1000.00, 200000.00, 3 claims)")
    void acceptsBoundaryValues() throws Exception {
        String lowest = quote("Anna", "Rossi", "anna@example.com", "2008-12-01", "AB123", "1000.00", "3");
        String highest = quote("Anna", "Rossi", "anna@example.com", "1990-05-10", "AB123CD456", "200000.00", "0");

        mockMvc.perform(post("/api/v1/quotes").contentType(MediaType.APPLICATION_JSON).content(lowest))
                .andExpect(status().isCreated());
        mockMvc.perform(post("/api/v1/quotes").contentType(MediaType.APPLICATION_JSON).content(highest))
                .andExpect(status().isCreated());
    }

    @Test
    @DisplayName("AC3 missing driver and vehicle objects are reported")
    void rejectsMissingObjects() throws Exception {
        mockMvc.perform(post("/api/v1/quotes").contentType(MediaType.APPLICATION_JSON).content("{\"claimsLast5Years\": 0}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[*].field", hasItem("driver")))
                .andExpect(jsonPath("$.errors[*].field", hasItem("vehicle")));
    }
}
