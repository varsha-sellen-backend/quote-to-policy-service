package dev.varsha.quote.quote.api;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record CreateQuoteRequest(
        @NotNull @Valid DriverDto driver,
        @NotNull @Valid VehicleDto vehicle,
        @NotNull @Min(0) @Max(3) Integer claimsLast5Years) {
}
