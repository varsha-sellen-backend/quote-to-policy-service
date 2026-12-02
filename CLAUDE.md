# Quote to policy service

Small Spring Boot service that takes an insurance quote through Accept, Pay and Issue policy.
The source of truth is `specs/quote-to-policy.md`. Read it before any work.

## Stack
- Java 21, Spring Boot 3, Maven
- PostgreSQL with Flyway migrations
- JUnit 5, Mockito, Testcontainers (real PostgreSQL, no H2)
- springdoc-openapi for API docs
- Base package: dev.varsha.quote

## How we work
- Work on ONE acceptance criterion at a time, in the order of the spec.
- Before writing code, give a short plan (files to create or change) and wait for my approval.
- Write the failing test first, show it failing, then implement, then show it passing.
- Reference the criterion number in each test name or display name (for example "AC4 expired quote returns 409").
- Run the full test suite before saying anything is done, and paste the result.
- Never change the spec or an existing test to make code pass. If you think the spec is wrong, stop and tell me.
- Do not add dependencies, endpoints or features that are not in the spec. Ask first.
- Keep commits small, one per criterion, with a clear message.

## Design rules
- Pricing rules are separate classes behind a PricingRule interface (open for extension, closed for modification).
- Quote status changes only through the state machine with explicit allowed transitions.
- Payment goes through a PaymentGateway interface. Only a mock implementation exists.
- Money is BigDecimal, scale 2, RoundingMode.HALF_UP. Never double.
- Inject java.time.Clock, never call Instant.now() directly, so expiry is testable.
- Controllers stay thin. Business logic lives in services and domain classes.

## API and security
- Validate all input with Bean Validation.
- All errors are RFC 7807 problem details. No stack traces, SQL or internal ids in responses.
- No secrets in the repo. Configuration comes from environment variables or application.yml with safe local defaults.
- Use parameterized queries only.

## Code style
- Readable names, small methods, no commented-out code.
- Short Javadoc only where the reason is not obvious from the code.
