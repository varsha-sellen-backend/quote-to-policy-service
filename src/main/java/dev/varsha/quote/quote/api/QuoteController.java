package dev.varsha.quote.quote.api;

import dev.varsha.quote.quote.Quote;
import dev.varsha.quote.quote.QuoteService;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.UUID;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@RestController
@RequestMapping("/api/v1/quotes")
public class QuoteController {

    private final QuoteService quoteService;

    public QuoteController(QuoteService quoteService) {
        this.quoteService = quoteService;
    }

    @PostMapping
    public ResponseEntity<QuoteResponse> create(@Valid @RequestBody CreateQuoteRequest request) {
        Quote quote = quoteService.create(
                request.driver().toDomain(), request.vehicle().toDomain(), request.claimsLast5Years());
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(quote.getId())
                .toUri();
        return ResponseEntity.created(location).body(QuoteResponse.from(quote));
    }

    @GetMapping("/{quoteId}")
    public QuoteResponse get(@PathVariable UUID quoteId) {
        return QuoteResponse.from(quoteService.get(quoteId));
    }

    @PostMapping("/{quoteId}/accept")
    public QuoteResponse accept(@PathVariable UUID quoteId) {
        return QuoteResponse.from(quoteService.accept(quoteId));
    }

    @PostMapping("/{quoteId}/payments")
    public QuoteResponse pay(@PathVariable UUID quoteId, @Valid @RequestBody PayQuoteRequest request) {
        return QuoteResponse.from(quoteService.pay(quoteId, request.paymentToken()));
    }
}
