package dev.varsha.quote.quote.api;

public record CreateQuoteRequest(DriverDto driver, VehicleDto vehicle, Integer claimsLast5Years) {
}
