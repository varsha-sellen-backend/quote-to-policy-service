package dev.varsha.quote.payment;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.startsWith;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import dev.varsha.quote.support.IntegrationTest;
import java.math.BigDecimal;
import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;
import org.springframework.test.web.servlet.RequestBuilder;

class PayQuoteApiTest extends IntegrationTest {

    @MockitoSpyBean
    private PaymentGateway paymentGateway;

    @Test
    @DisplayName("AC7 approved payment moves the quote to PAID and stores the reference")
    void approvedPayment() throws Exception {
        String quoteId = createAcceptedQuote();

        mockMvc.perform(pay(quoteId, "tok_visa_ok"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("PAID"))
                .andExpect(jsonPath("$.paymentReference", startsWith("PAY-")));

        String stored = jdbcTemplate.queryForObject(
                "select payment_reference from quotes where id = ?", String.class, UUID.fromString(quoteId));
        assertThat(stored).startsWith("PAY-");
    }

    @Test
    @DisplayName("AC7 gateway is charged the quote premium in EUR")
    void chargesPremium() throws Exception {
        String quoteId = createAcceptedQuote();

        mockMvc.perform(pay(quoteId, "tok_visa_ok")).andExpect(status().isOk());

        ArgumentCaptor<PaymentRequest> charged = ArgumentCaptor.forClass(PaymentRequest.class);
        verify(paymentGateway).charge(charged.capture());
        assertThat(charged.getValue().amount()).isEqualTo(new BigDecimal("800.00"));
        assertThat(charged.getValue().currency()).isEqualTo("EUR");
        assertThat(charged.getValue().paymentToken()).isEqualTo("tok_visa_ok");
    }

    @Test
    @DisplayName("AC7 declined payment returns 402 and the quote stays ACCEPTED")
    void declinedPayment() throws Exception {
        String quoteId = createAcceptedQuote();

        mockMvc.perform(pay(quoteId, MockPaymentGateway.DECLINED_TOKEN))
                .andExpect(status().isPaymentRequired())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.title").value("Payment declined"));

        mockMvc.perform(get("/api/v1/quotes/{id}", quoteId))
                .andExpect(jsonPath("$.status").value("ACCEPTED"))
                .andExpect(jsonPath("$.paymentReference").doesNotExist());
    }

    @Test
    @DisplayName("AC7 blank payment token returns 400")
    void blankToken() throws Exception {
        String quoteId = createAcceptedQuote();

        mockMvc.perform(pay(quoteId, " "))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[0].field").value("paymentToken"));
    }

    @Test
    @DisplayName("AC7 missing payment token returns 400")
    void missingToken() throws Exception {
        String quoteId = createAcceptedQuote();

        mockMvc.perform(post("/api/v1/quotes/{id}/payments", quoteId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("AC6 paying a QUOTED quote returns 409 and never charges the gateway")
    void payingQuotedQuoteIsRejected() throws Exception {
        String quoteId = createQuote();

        mockMvc.perform(pay(quoteId, "tok_visa_ok"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.title").value("Invalid quote status"));

        verify(paymentGateway, never()).charge(any());
    }

    @Test
    @DisplayName("AC6 paying a PAID quote again returns 409 and never charges twice")
    void payingTwiceIsRejected() throws Exception {
        String quoteId = createPaidQuote();

        mockMvc.perform(pay(quoteId, "tok_visa_ok"))
                .andExpect(status().isConflict());

        verify(paymentGateway, times(1)).charge(any());
    }

    private static RequestBuilder pay(String quoteId, String token) {
        return post("/api/v1/quotes/{id}/payments", quoteId)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"paymentToken\": \"" + token + "\"}");
    }
}
