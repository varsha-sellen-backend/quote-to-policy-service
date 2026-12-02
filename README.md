# Quote to policy service

[![CI](https://github.com/varsha-sellen-backend/quote-to-policy-service/actions/workflows/ci.yml/badge.svg)](https://github.com/varsha-sellen-backend/quote-to-policy-service/actions/workflows/ci.yml)

A small Spring Boot service for motor insurance. A customer gets a **quote**, **accepts** it, **pays**, and a **policy** is issued.

The project is also an experiment in **spec-driven, AI-assisted development**:

| File | What it is |
|---|---|
| [`specs/quote-to-policy.md`](specs/quote-to-policy.md) | The spec, with numbered acceptance criteria (AC1 to AC10). The source of truth. |
| [`CLAUDE.md`](CLAUDE.md) | The rules the AI coding agent must follow (test first, one criterion at a time, never edit a test to make code pass). |
| [`AI_WORKFLOW.md`](AI_WORKFLOW.md) | An honest log of how the AI was used, where it went wrong or found gaps, and how the output was checked. |

Every test name starts with the acceptance criterion it proves, and the git history has one commit per criterion.

## Quote lifecycle

```
QUOTED ──accept──> ACCEPTED ──pay──> PAID ──issue──> ISSUED
```

Any other action returns `409 Invalid quote status`. An expired quote cannot be accepted (`409 Quote expired`). A declined payment returns `402` and leaves the quote `ACCEPTED`.

## API

| Method | Path | Result |
|---|---|---|
| POST | `/api/v1/quotes` | `201` quote with calculated premium |
| GET | `/api/v1/quotes/{quoteId}` | `200` quote |
| POST | `/api/v1/quotes/{quoteId}/accept` | `200` quote, status `ACCEPTED` |
| POST | `/api/v1/quotes/{quoteId}/payments` | `200` quote, status `PAID` |
| POST | `/api/v1/quotes/{quoteId}/policy` | `201` policy |
| GET | `/api/v1/policies/{policyNumber}` | `200` policy |

All errors are RFC 7807 problem details (`application/problem+json`). Interactive docs: `http://localhost:8080/swagger-ui.html`.

### Try it

```bash
curl -s -X POST localhost:8080/api/v1/quotes -H 'Content-Type: application/json' -d '{
  "driver":  { "firstName": "Anna", "lastName": "Rossi", "email": "anna.rossi@example.com", "birthDate": "1990-05-10" },
  "vehicle": { "registration": "AB123CD", "value": 20000.00 },
  "claimsLast5Years": 0
}'
# then, with the returned id:
curl -s -X POST localhost:8080/api/v1/quotes/<id>/accept
curl -s -X POST localhost:8080/api/v1/quotes/<id>/payments -H 'Content-Type: application/json' -d '{"paymentToken":"tok_visa_ok"}'
curl -s -X POST localhost:8080/api/v1/quotes/<id>/policy
```

Use the token `tok_declined` to see a declined payment.

## Pricing

Base premium is 4% of the vehicle value. Loadings are added on the base: +25% for a driver under 25, +10% per claim in the last 5 years. Rounded once at the end (HALF_UP, 2 decimals), minimum 150.00 EUR. Worked examples are in the spec and in `PremiumCalculatorTest`.

## Design decisions

- **Pricing rules are pluggable (Open/Closed).** Each loading is a `PricingRule` bean. A new risk factor is a new class; `PremiumCalculator` does not change.
- **Explicit state machine.** `QuoteStateMachine` holds the only allowed transitions. The `Quote` entity cannot change status any other way.
- **Payment behind an interface (Dependency Inversion).** `QuoteService` depends on `PaymentGateway`; only `MockPaymentGateway` exists. The state is checked *before* the gateway is called, so an invalid request never charges the customer.
- **Money is `BigDecimal`**, scale 2, HALF_UP. Never `double`.
- **Time is injected** as a `java.time.Clock`, so tests can expire a quote or issue a policy on 29 February without waiting.
- **One error model.** Business errors extend `ApiException` (status + title). The handler needs no change when a new error is added. Unexpected errors become a generic `500` and are logged, never shown.
- **Real PostgreSQL in tests**, managed by Flyway migrations. No H2.

## Run it

Requirements: Java 21, Maven, Docker.

```bash
# database
docker run -d --name quotes-db -p 5432:5432 \
  -e POSTGRES_DB=quotes -e POSTGRES_USER=quotes -e POSTGRES_PASSWORD=quotes postgres:16-alpine

# application
mvn spring-boot:run
```

Connection settings come from `DB_URL`, `DB_USERNAME` and `DB_PASSWORD` (safe local defaults in `application.yml`).

## Tests

```bash
mvn verify
```

Integration tests start PostgreSQL with Testcontainers. If Docker cannot pull images on your machine, point the tests at any PostgreSQL instead:

```bash
TEST_DATABASE_URL=jdbc:postgresql://localhost:5432/quotes_test \
TEST_DATABASE_USERNAME=postgres TEST_DATABASE_PASSWORD=postgres mvn verify
```

## Known limitations (next steps)

- The database transaction stays open while the payment gateway is called. With a real provider, the charge should happen outside the transaction (or through an outbox) to avoid long locks.
- No idempotency key on payments and no optimistic locking: two concurrent pay requests could both reach the gateway.
- The policy number sequence does not restart each year.
- No authentication (out of scope in the spec).

## Project structure

```
src/main/java/dev/varsha/quote
├── common        error handling, Clock, custom validation
├── quote         Quote entity, state machine, service
│   ├── api       controller and DTOs
│   └── pricing   PricingRule and its implementations
├── payment       PaymentGateway and the mock implementation
└── policy        Policy entity, number generator, service
    └── api       controller and DTOs
```
