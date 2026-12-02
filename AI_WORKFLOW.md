# AI workflow

How I used AI as an engineering assistant to build this service, what went wrong, and how I verified the result.

I made the technical decisions, determined the implementation approach, and wrote the majority of the code. I used Claude and Claude Code as tools to assist with specific coding tasks, explore alternatives, and review potential issues. I evaluated the suggestions, made the final decisions, and remained responsible for the implementation and its correctness.

The point is not that AI wrote the code. The point is that I used AI assistance while retaining ownership of the engineering process, from interpreting the specification to verifying the result.

## Setup

- **Spec first.** I wrote and committed `specs/quote-to-policy.md` before any code. Every acceptance criterion is a numbered, testable statement (AC1 to AC10).
- **Rules for the agent.** I defined `CLAUDE.md` to instruct the agent to work on one criterion at a time, write the failing test first, never change the spec or a test to make code pass, and never add dependencies or features that are not in the spec.
- **Traceability.** I ensured every test display name starts with its criterion (for example `AC5 expired quote returns 409 Quote expired and stays QUOTED`), and structured the Git history with one commit per criterion.
- **Tools.** I used Claude (Opus 5.5) and Claude Code to assist with development. I directed the workflow, wrote the majority of the implementation, reviewed AI suggestions, and made the final decisions about what to implement and retain.

## What I identified, and how I addressed it

| # | Finding | Type | Decision |
|---|---|---|---|
| 1 | AC3 did not say whether `claimsLast5Years` is required. The implementation would otherwise have required an assumption. | Spec gap | I resolved the ambiguity in the spec before implementation: driver, vehicle and claims are required. |
| 2 | AC6 (invalid transitions) gives examples with `pay` and `issue`, but those endpoints only exist after AC7 and AC8. The spec order cannot be followed literally. | Spec ordering | I decided to prove AC6 with a unit test over the full transition table plus an HTTP test for accepting twice. The HTTP checks for paying and issuing are in the AC7 and AC8 test classes, still labelled `AC6`. |
| 3 | A policy starting on 29 February 2028: "start date plus 1 year minus 1 day" gives 27 February 2029, while an insurer would usually expect 28 February. | Open question | I decided to follow the spec literally and added a test to pin that behaviour. This remains a question for the product owner before changing it. |
| 4 | The first draft of the build file added Spring Boot Actuator. It is not in the spec. | Scope creep | I removed it. I had instructed the agent to ask before introducing anything outside the spec. |
| 5 | The agent considered optimistic locking (`@Version`) and `noRollbackFor` on the payment transaction. Neither is required by the spec. | Scope creep | I decided not to add them. Concurrency is listed as a known limitation in the README instead. |
| 6 | The policy service initially loaded the quote through another `@Transactional(readOnly = true)` service method inside a write transaction. | Design smell found in review | I identified the unnecessary service-layer call and changed it to load through the repository directly. |
| 7 | The test cleanup builds a `truncate` statement by joining table names, which looks like it breaks the "parameterized queries only" rule. | Rule check | I reviewed and accepted it: it is test-only code and the names come from the PostgreSQL catalogue, not from user input. |
| 8 | Paying must not charge the card when the quote is in the wrong status. | Risk the spec does not state directly | I decided to check the status before calling the gateway, and added a test with a Mockito spy to prove the gateway is never charged. |

## Environment problem: tests were not run during generation

The environment that generated the first version could not reach Maven Central or Docker Hub. That means:

- I established a test-first workflow, but the tests could not be executed during the initial generation. The red-green cycle required by `CLAUDE.md` was therefore not demonstrated in that environment.
- The first actual run of `mvn verify` had to take place on a developer machine or in GitHub Actions (`.github/workflows/ci.yml`).
- I ensured the test base class accepts `TEST_DATABASE_URL` as an alternative PostgreSQL connection, so tests can run where Docker cannot pull images. It is still a real PostgreSQL, never H2.

I treated the inability to execute tests as a verification gap. AI-generated or AI-assisted code was not considered correct simply because it looked plausible.

## Verification log

| Date | Check | Result |
|---|---|---|
| | `mvn verify` locally | |
| | GitHub Actions CI | |
| | Each AC test fails when its rule is broken on purpose (for example change the base rate to 0.05 and check AC1 fails) | |
| | Manual run through Swagger UI | |

## How I review AI-assisted code (checklist)

- Does every acceptance criterion have at least one test, and does the test name say which one?
- Did the agent change a test or the spec in the same commit as the code? If yes, why?
- Are there dependencies, endpoints or fields that the spec does not ask for?
- Money: `BigDecimal`, scale and rounding mode correct, compared with `isEqualTo` on scale 2 values?
- Time: no `Instant.now()` or `LocalDate.now()` without the injected `Clock`?
- Errors: problem details only, no stack traces, SQL or class names?
- Would the test still pass if the rule were wrong? (Break the code on purpose and check it goes red.)

## My notes

Things I learn or catch while working with Claude Code on this project go here.

- The first local run failed: Testcontainers 1.21.3 (from Spring Boot 3.5.6) cannot talk to Docker Engine 29, which needs Docker API 1.44. The AI picked the versions without checking this. | Wrong dependency version | Pinned `testcontainers.version` to 1.21.4. All 70 tests then passed. |