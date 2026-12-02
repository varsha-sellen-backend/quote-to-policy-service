# AI workflow

How AI was used to build this service, what went wrong, and how the output was checked.
The point is not that AI wrote code. The point is that every AI decision was checked against the spec, and the human stays responsible for the result.

## Setup

- **Spec first.** `specs/quote-to-policy.md` was written and committed before any code. Every acceptance criterion is a numbered, testable statement (AC1 to AC10).
- **Rules for the agent.** `CLAUDE.md` tells the agent to work on one criterion at a time, write the failing test first, never change the spec or a test to make code pass, and never add dependencies or features that are not in the spec.
- **Traceability.** Every test display name starts with its criterion (for example `AC5 expired quote returns 409 Quote expired and stays QUOTED`), and the git history has one commit per criterion.
- **Tools.** The first version was generated with Claude (Opus 5.5) following `CLAUDE.md`. Ongoing work uses Claude Code in the repository.

## What the AI found or got wrong, and what was done

| # | Finding | Type | Decision |
|---|---|---|---|
| 1 | AC3 did not say whether `claimsLast5Years` is required. The agent would have had to guess. | Spec gap | Spec fixed before any code was written: driver, vehicle and claims are required. |
| 2 | AC6 (invalid transitions) gives examples with *pay* and *issue*, but those endpoints only exist after AC7 and AC8. The spec order cannot be followed literally. | Spec ordering | AC6 is proven by a unit test over the full transition table plus an HTTP test for accepting twice. The HTTP checks for paying and issuing are in the AC7 and AC8 test classes, still labelled `AC6`. |
| 3 | A policy starting on 29 February 2028: "start date plus 1 year minus 1 day" gives 27 February 2029, while an insurer would usually expect 28 February. | Open question | The code follows the spec literally and a test pins that behaviour. **Question for the product owner** before changing it. |
| 4 | The first draft of the build file added Spring Boot Actuator. It is not in the spec. | Scope creep | Removed. `CLAUDE.md` says "ask first". |
| 5 | The agent considered optimistic locking (`@Version`) and `noRollbackFor` on the payment transaction. Neither is required by the spec. | Scope creep | Not added. Concurrency is listed as a known limitation in the README instead. |
| 6 | The policy service first loaded the quote through another `@Transactional(readOnly = true)` service method inside a write transaction. | Design smell found in review | Changed to load through the repository directly. |
| 7 | The test cleanup builds a `truncate` statement by joining table names, which looks like it breaks the "parameterized queries only" rule. | Rule check | Accepted: it is test only code and the names come from the PostgreSQL catalogue, not from user input. |
| 8 | Paying must not charge the card when the quote is in the wrong status. | Risk the spec does not state directly | Status is checked before the gateway is called, and a test with a Mockito spy proves the gateway is never charged. |

## Environment problem: tests were not run during generation

The environment that generated the first version could not reach Maven Central or Docker Hub. That means:

- The code was **written test first but not executed** in that environment. The red then green cycle that `CLAUDE.md` asks for was not shown.
- The first real run is `mvn verify` on a developer machine or in GitHub Actions (`.github/workflows/ci.yml`).
- To make tests runnable where Docker cannot pull images, the test base class accepts `TEST_DATABASE_URL` as an alternative PostgreSQL. It is still a real PostgreSQL, never H2.

This is exactly the kind of AI output that must not be trusted until it has been run. See the verification log below.

## Verification log

| Date | Check | Result |
|---|---|---|
| | `mvn verify` locally | |
| | GitHub Actions CI | |
| | Each AC test fails when its rule is broken on purpose (for example change the base rate to 0.05 and check AC1 fails) | |
| | Manual run through Swagger UI | |

## How I review AI output (checklist)

- Does every acceptance criterion have at least one test, and does the test name say which one?
- Did the agent change a test or the spec in the same commit as the code? If yes, why?
- Are there dependencies, endpoints or fields that the spec does not ask for?
- Money: `BigDecimal`, scale and rounding mode correct, compared with `isEqualTo` on scale 2 values?
- Time: no `Instant.now()` or `LocalDate.now()` without the injected `Clock`?
- Errors: problem details only, no stack traces, SQL or class names?
- Would the test still pass if the rule were wrong? (Break the code on purpose and check it goes red.)

## My notes

Things I learn or catch while working with Claude Code on this project go here.

-
