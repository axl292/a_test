---
type: Test Run Report
title: "Green Phase Build Log — CPS-1 Phase 1"
description: "Production implementation of CPS-1 (consumers and tradelines) that turns the Red-phase suite green, with Maven and guardrail evidence."
generated: { by: code-feature-implementer, at: 2026-11-30T20:13:00Z }
status: draft
sources:
  - { title: "Task Plan", path: "task-plan.yaml" }
  - { title: "Architecture Contracts", path: "contracts.md" }
  - { title: "Red Phase Test Run Evidence", path: "test-run-red.md" }
---

# Green Phase Build Log — CPS-1

## Summary

- **Workflow / step:** `task-build` / `implement`, attempt 1
- **Command:** `mvn -B test`, then `mvn -B verify`. Both result in **BUILD SUCCESS**.
- **Tests:** 57 run, 57 passed, 0 failures, 0 errors, 0 skipped. The Red phase had 2 passing tests.
- **Guardrail check:** `scripts/okf-guardrail-check.sh` passed (`okf-test @ 0e64169`).
- **Tests modified:** none. **`pom.xml` modified:** none. **Commits/pushes:** none.

## Implementation by Task (plan order)

| Task | Files (`src/main/java/com/example/creditprofile/...`) | Change |
|---|---|---|
| TASK-002 | `common/config/ClockConfig.java`, `common/exception/*` | No changes needed. The Red-phase versions already match the contract. |
| TASK-003 | `common/web/GlobalExceptionHandler.java` | Maps exceptions to RFC 9457 `ProblemDetail` with `type: about:blank`. Covers 400 validation and domain errors (`errors[{field,message}]`, no value echo), malformed JSON 400, consumer/tradeline 404, malformed UUID 404 (AS-03) and generic 500. Renames `creditLimitValidForAccountType` to `creditLimit` in error output (TP-AS-02). |
| TASK-004 | `consumer/repository/InMemoryConsumerRepository.java` | A synchronized `LinkedHashMap` that keeps insertion order (AS-02). |
| TASK-005 | `consumer/web/CreateConsumerRequest.java` | Bean Validation annotations as specified in the contract. |
| TASK-006 | `consumer/service/ConsumerService.java` | Uses the injected `Clock` to check the 18+ age rule. The exact 18th birthday is accepted (AS-05). Generates the UUID and `createdAt`. Logs the id only. |
| TASK-007 | `consumer/web/ConsumerController.java` | Returns 201 with `Location: /api/v1/consumers/{id}` (AS-06). Returns 200 for list and get. |
| TASK-008 | `tradeline/repository/InMemoryTradelineRepository.java` | Insertion-ordered map. Lookups filter by owning consumer (EC-005). |
| TASK-009 | `tradeline/web/CreateTradelineRequest.java` | Bean Validation annotations plus the `@AssertTrue` cross-field rule: `CREDIT_CARD` requires `creditLimit` (CR-003). |
| TASK-010 | `tradeline/service/TradelineService.java` | Checks that the consumer exists before saving. Checks `openedDate` against the `Clock`. Generates the UUID and `createdAt`. Logs ids only. |
| TASK-011 | `tradeline/web/TradelineController.java` | Returns 201 with `Location: /api/v1/consumers/{consumerId}/tradelines/{id}`. Returns 200 for list and get. |
| TASK-012 | — | `mvn -B verify` and the guardrail check both pass. |

## Judgment Calls / Findings

- **Spring Framework 7.1 `ProblemDetail.type` is null by default.** By default it is omitted from JSON. The handler sets `type` to `about:blank` explicitly, as the contract and tests require.
- **The service checks `creditLimit` for `CREDIT_CARD` again**, even though the DTO already validates it. The contract asks the service to validate this rule. It fails with `DomainValidationException("creditLimit", …)`.
- **The 500 handler logs only the exception class name.** It does not log the message, so PII and internal details cannot leak into logs.
- **ASSUMED items:** no new assumptions. The implementation follows the accepted items AS-01..AS-10 and TP-AS-01..03.

## Scoped Fix Run (Attempt 2)

- **Workflow / step:** `task-build` / `implement`, attempt 2 (scoped fix for review findings 1, 2, 3, 9)
- **Command:** `scripts/okf-guardrail-check.sh` and `mvn -B verify`. Both result in **BUILD SUCCESS**.
- **Tests:** 67 run, 67 passed, 0 failures, 0 errors, 0 skipped (up from 57; 5 Red-phase failures resolved).
- **Changes applied (`src/main/java/com/example/creditprofile/...`):**
  - `common/web/GlobalExceptionHandler.java` (Finding 1): Extended `ResponseEntityExceptionHandler` so Spring MVC client errors (405, 415, missing/invalid body 400, unknown path 404) return RFC 9457 `ProblemDetail` with `type: about:blank` and without echoing submitted values or unknown paths; kept 500 only for unexpected errors (logging exception class name only); removed dead `FIELD_ALIASES`.
  - `tradeline/web/CreateTradelineRequest.java` & `tradeline/service/TradelineService.java` (Finding 2): Removed `@AssertTrue` and `@PastOrPresent` from `CreateTradelineRequest` so `TradelineService` is the single source of truth using the injected `Clock`, and moved `creditLimit` and `openedDate` domain checks before `requireConsumerExists` (400-before-404 precedence).
  - `consumer/web/CreateConsumerRequest.java` & `consumer/service/ConsumerService.java` (Finding 3): Removed `@Past` from `CreateConsumerRequest.dateOfBirth` (kept `@NotNull`) and added Clock-based `!isBefore(today)` check in `ConsumerService` with field `dateOfBirth` and message `"must be a past date"` before the under-18 check.
  - Finding 9 was test-only; no production code change required.
