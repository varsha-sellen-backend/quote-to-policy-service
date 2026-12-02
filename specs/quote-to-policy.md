# Spec: Quote to policy (motor insurance)

Status: approved, version 1.0
Owner: Varsha Sellen

## 1. Goal

A customer gets a price for car insurance (a quote), accepts it, pays for it, and receives a policy.
This service owns that lifecycle. It is a backend only service with a REST API.

## 2. Scope

In scope:
- Creating a quote and calculating the premium
- Reading a quote
- Accepting a quote
- Paying for an accepted quote through a payment gateway
- Issuing a policy for a paid quote
- Reading a policy

Out of scope (version 1.0):
- Authentication and authorisation
- Real payment providers (a mock gateway is enough)
- Cancellation, renewal and endorsements
- Multiple currencies (everything is EUR)
- Sending emails or documents

## 3. Glossary

| Term | Meaning |
|---|---|
| Quote | A priced offer for one driver and one vehicle. Valid for 30 days. |
| Premium | The yearly price of the policy, in EUR. |
| Loading | A percentage added to the base premium because of a risk factor. |
| Payment token | An opaque string that represents the customer's card at the payment provider. |
| Policy | The insurance contract created after payment. |

## 4. Quote lifecycle

```
QUOTED ──accept──> ACCEPTED ──pay──> PAID ──issue──> ISSUED
```

Allowed transitions are exactly:

| From | Action | To |
|---|---|---|
| QUOTED | accept | ACCEPTED |
| ACCEPTED | pay (successful) | PAID |
| PAID | issue | ISSUED |

Any other action on a quote is an invalid transition.
A declined payment does not change the status.

## 5. Pricing rules

All amounts are EUR, BigDecimal, scale 2, rounding HALF_UP.

1. Base premium = 4% of the vehicle value.
2. Young driver loading: +25% of the base premium when the driver is younger than 25 years on the quote date.
3. Claims loading: +10% of the base premium for each claim in the last 5 years.
4. Premium = base premium + all loadings, rounded once at the end.
5. Minimum premium: if the result is lower than 150.00, the premium is 150.00.

Worked examples (quote date 2026-12-01):

| Vehicle value | Birth date | Claims | Base | Loadings | Premium |
|---|---|---|---|---|---|
| 20000.00 | 1990-05-10 | 0 | 800.00 | 0% | 800.00 |
| 20000.00 | 2003-01-15 | 0 | 800.00 | 25% | 1000.00 |
| 20000.00 | 1990-05-10 | 2 | 800.00 | 20% | 960.00 |
| 20000.00 | 2003-01-15 | 3 | 800.00 | 55% | 1240.00 |
| 3000.00 | 1990-05-10 | 0 | 120.00 | 0% | 150.00 |
| 12345.67 | 1990-05-10 | 1 | 493.83 | 10% | 543.21 |

Note on the last row: 12345.67 x 0.04 = 493.8268 and 493.8268 x 1.10 = 543.20948, rounded to 543.21.

## 6. API

Base path: `/api/v1`. JSON in and out. Errors use RFC 7807 problem details (`application/problem+json`).

| Method | Path | Purpose |
|---|---|---|
| POST | /quotes | Create a quote |
| GET | /quotes/{quoteId} | Read a quote |
| POST | /quotes/{quoteId}/accept | Accept a quote |
| POST | /quotes/{quoteId}/payments | Pay for an accepted quote |
| POST | /quotes/{quoteId}/policy | Issue a policy for a paid quote |
| GET | /policies/{policyNumber} | Read a policy |

Create quote request:

```json
{
  "driver": { "firstName": "Anna", "lastName": "Rossi", "email": "anna.rossi@example.com", "birthDate": "1990-05-10" },
  "vehicle": { "registration": "AB123CD", "value": 20000.00 },
  "claimsLast5Years": 0
}
```

Quote response:

```json
{
  "id": "6f1c...uuid",
  "status": "QUOTED",
  "premium": 800.00,
  "currency": "EUR",
  "createdAt": "2026-12-01T09:00:00Z",
  "expiresAt": "2026-12-31T09:00:00Z",
  "driver": { "...": "same as request" },
  "vehicle": { "...": "same as request" },
  "claimsLast5Years": 0
}
```

Payment request: `{ "paymentToken": "tok_visa_ok" }`

Policy response:

```json
{
  "policyNumber": "POL-2026-000001",
  "quoteId": "6f1c...uuid",
  "premium": 800.00,
  "currency": "EUR",
  "startDate": "2026-12-01",
  "endDate": "2027-11-30",
  "issuedAt": "2026-12-01T09:05:00Z"
}
```

## 7. Acceptance criteria

Each criterion is implemented and tested on its own, in this order.

### AC1 Premium calculation
Given the pricing rules in section 5,
when the premium is calculated for each row of the worked examples table,
then the result equals the Premium column exactly (value and scale 2).

### AC2 Create a quote
Given a valid create quote request,
when the client calls `POST /api/v1/quotes`,
then the response is `201 Created` with a `Location` header pointing to the new quote,
and the body has status `QUOTED`, the premium from AC1, currency `EUR`,
`createdAt` equal to the current time and `expiresAt` equal to `createdAt` plus 30 days,
and the quote is stored in the database.

### AC3 Reject invalid quote requests
Given a create quote request that breaks any of these rules:
- driver, vehicle, first name, last name, email, birth date, registration, vehicle value and claims in the last 5 years are required
- email must be a valid email address
- the driver must be at least 18 years old on the quote date
- vehicle value must be between 1000.00 and 200000.00 inclusive, with at most 2 decimals
- registration must be 5 to 10 upper case letters or digits
- claims in the last 5 years must be between 0 and 3 inclusive
when the client calls `POST /api/v1/quotes`,
then the response is `400 Bad Request` as a problem detail with an `errors` list naming each invalid field,
and nothing is stored.

### AC4 Read a quote
Given a stored quote,
when the client calls `GET /api/v1/quotes/{quoteId}`,
then the response is `200 OK` with the quote.
Given an id that does not exist (or is not a valid UUID),
then the response is `404 Not Found` as a problem detail.

### AC5 Accept a quote
Given a quote in status `QUOTED` that has not expired,
when the client calls `POST /api/v1/quotes/{quoteId}/accept`,
then the response is `200 OK` and the quote status is `ACCEPTED`.
Given a quote whose `expiresAt` is in the past,
then the response is `409 Conflict` as a problem detail with title `Quote expired`,
and the status does not change.

### AC6 Invalid transitions are rejected
Given a quote in any status,
when the client asks for an action that is not an allowed transition in section 4
(for example accepting an `ACCEPTED` quote, paying a `QUOTED` quote, or issuing an `ACCEPTED` quote),
then the response is `409 Conflict` as a problem detail with title `Invalid quote status`,
the detail names the current status and the action,
and the quote does not change.

### AC7 Pay for an accepted quote
Given a quote in status `ACCEPTED`,
when the client calls `POST /api/v1/quotes/{quoteId}/payments` with a payment token,
then the service charges the premium through the PaymentGateway.
If the gateway approves, the response is `200 OK`, the quote status is `PAID`
and the payment reference from the gateway is stored on the quote.
If the gateway declines, the response is `402 Payment Required` as a problem detail with title `Payment declined`,
and the quote stays `ACCEPTED`.
The mock gateway declines the token `tok_declined` and approves every other token.
A missing or blank payment token returns `400 Bad Request`.

### AC8 Issue a policy
Given a quote in status `PAID`,
when the client calls `POST /api/v1/quotes/{quoteId}/policy`,
then the response is `201 Created` with a `Location` header pointing to the policy,
the quote status is `ISSUED`,
the policy number has the format `POL-<year>-<6 digit sequence>` and is unique,
`startDate` is the issue date, `endDate` is `startDate` plus 1 year minus 1 day,
and the premium equals the quote premium.

### AC9 Read a policy
Given an issued policy,
when the client calls `GET /api/v1/policies/{policyNumber}`,
then the response is `200 OK` with the policy.
Given a policy number that does not exist,
then the response is `404 Not Found` as a problem detail.

### AC10 Errors never leak internals
For every error response from this service,
the body is `application/problem+json` with `type`, `title`, `status` and `detail`,
and it never contains a stack trace, an exception class name or SQL.
Unexpected errors return `500 Internal Server Error` with the generic title `Internal error`.

## 8. Non functional requirements

- Java 21, Spring Boot 3, PostgreSQL, Flyway.
- Integration tests run against a real PostgreSQL (Testcontainers), not an in memory database.
- Time is read from an injected `java.time.Clock`.
- OpenAPI documentation is served at `/swagger-ui.html`.
