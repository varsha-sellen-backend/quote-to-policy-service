package dev.varsha.quote.quote.api;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record PayQuoteRequest(@NotBlank @Size(max = 200) String paymentToken) {
}
