---
type: Review
title: "Test Design Review — CPS-1 Phase 1 (Consumers and Tradelines)"
description: "Pre-code test design review verifying that task-plan.yaml planned tests cover all 32 Gherkin scenarios in test-cases.feature."
generated: { by: test-reviewer, at: 2026-11-30T20:30:00Z }
status: draft
sources:
  - { title: "Test Cases (Gherkin)", path: "test-cases.feature" }
  - { title: "Test Cases & Coverage Matrix", path: "test-cases.md" }
  - { title: "Task Plan (YAML)", path: "task-plan.yaml" }
  - { title: "Requirements Traceability Matrix", path: "rtm.md" }
  - { title: "Architecture Contracts", path: "contracts.md" }
  - { title: "Testing and Quality Guardrail", path: "../../okf-test/guardrails/testing-and-quality.md" }
---

# Test Design Review — CPS-1

**Mode**: Pre-code Gate (`test_design_review`)  
**Verdict**: `APPROVED`  
**Reviewed test artifacts**: `docs/CPS-1/test-cases.feature`, `docs/CPS-1/test-cases.md`, `docs/CPS-1/task-plan.yaml`  
**Reviewed production files**: None (Pre-code Mode)  
**Summary**: `task-plan.yaml` exists and maps all 32 Gherkin scenarios in `test-cases.feature` across 12 atomic tasks, with `test_first: true` TDD unit and `@WebMvcTest` suites covering repositories, DTO validation, services, controllers, and central RFC 9457 error handling. Five non-blocking recommendations are noted below for `test-implementer` to ensure strong assertions and deterministic UTC clock behavior.

## Gherkin Scenario Coverage

| # | Scenario | Planned Task(s) | Planned Test Suite(s) | Status | Gap |
|---|---|---|---|---|---|
| 1 | Create a consumer with valid data returns 201 and generated fields | TASK-005, TASK-006, TASK-007 | `ConsumerServiceTest`, `ConsumerControllerWebMvcTest` | Covered | None |
| 2 | Get an existing consumer by id returns 200 | TASK-006, TASK-007 | `ConsumerServiceTest`, `ConsumerControllerWebMvcTest` | Covered | None |
| 3 | Get an unknown consumer by id returns 404 problem+json | TASK-002, TASK-006, TASK-007 | `GlobalExceptionHandlerTest`, `ConsumerServiceTest`, `ConsumerControllerWebMvcTest` | Covered | None |
| 4 | List all consumers returns all created consumers in insertion order | TASK-004, TASK-006, TASK-007 | `InMemoryConsumerRepositoryTest`, `ConsumerServiceTest`, `ConsumerControllerWebMvcTest` | Covered | None |
| 5 | List consumers when none exist returns an empty array | TASK-004, TASK-007 | `InMemoryConsumerRepositoryTest`, `ConsumerControllerWebMvcTest` | Covered | None |
| 6 | Duplicate consumers with identical name and dateOfBirth are allowed | TASK-006 | `ConsumerServiceTest` | Covered | None |
| 7 | Create a tradeline for an existing consumer returns 201 with generated fields | TASK-009, TASK-010, TASK-011 | `CreateTradelineRequestValidationTest`, `TradelineServiceTest`, `TradelineControllerWebMvcTest` | Covered | None |
| 8 | Post a tradeline for an unknown consumer returns 404 and stores nothing | TASK-010, TASK-011 | `TradelineServiceTest`, `TradelineControllerWebMvcTest` | Covered | None |
| 9 | List tradelines for a consumer returns only that consumer's tradelines | TASK-008, TASK-010, TASK-011 | `InMemoryTradelineRepositoryTest`, `TradelineServiceTest`, `TradelineControllerWebMvcTest` | Covered | None |
| 10 | List tradelines for an existing consumer with no tradelines returns an empty array | TASK-010, TASK-011 | `TradelineServiceTest`, `TradelineControllerWebMvcTest` | Covered | None |
| 11 | List tradelines for an unknown consumer returns 404 | TASK-010, TASK-011 | `TradelineServiceTest`, `TradelineControllerWebMvcTest` | Covered | None |
| 12 | Get a tradeline belonging to the requested consumer returns 200 | TASK-010, TASK-011 | `TradelineServiceTest`, `TradelineControllerWebMvcTest` | Covered | None |
| 13 | Tradeline requested under the wrong consumer returns 404 without revealing existence | TASK-002, TASK-008, TASK-010, TASK-011 | `InMemoryTradelineRepositoryTest`, `TradelineServiceTest`, `TradelineControllerWebMvcTest` | Covered | None |
| 14 | Get an unknown tradeline under an existing consumer returns 404 | TASK-010, TASK-011 | `TradelineServiceTest`, `TradelineControllerWebMvcTest` | Covered | None |
| 15 | Consumer with future dateOfBirth returns 400 problem+json without echoing submitted value | TASK-003, TASK-007 | `GlobalExceptionHandlerTest`, `ConsumerControllerWebMvcTest` | Covered | None |
| 16 | Consumer younger than 18 years old returns 400 on dateOfBirth | TASK-006, TASK-007 | `ConsumerServiceTest`, `ConsumerControllerWebMvcTest` | Covered | None |
| 17 | Consumer on their exact 18th birthday in UTC is accepted | TASK-006 | `ConsumerServiceTest` | Covered | None |
| 18 | Consumer input validation rejects blank or over-length names | TASK-005, TASK-007 | `ConsumerControllerWebMvcTest` | Covered | None |
| 19 | Tradeline with negative balance returns 400 without echoing submitted value | TASK-009, TASK-011 | `CreateTradelineRequestValidationTest`, `TradelineControllerWebMvcTest` | Covered | None |
| 20 | CREDIT_CARD tradeline without positive creditLimit returns 400 | TASK-009, TASK-011 | `CreateTradelineRequestValidationTest`, `TradelineControllerWebMvcTest` | Covered | None |
| 21 | Non-CREDIT_CARD tradeline accepts omitted or positive creditLimit | TASK-009, TASK-011 | `CreateTradelineRequestValidationTest`, `TradelineControllerWebMvcTest` | Covered | None |
| 22 | Full account number in accountNumberLast4 is rejected with 400 and never stored | TASK-009, TASK-011 | `CreateTradelineRequestValidationTest`, `TradelineControllerWebMvcTest` | Covered | None |
| 23 | Tradeline openedDate rejects future dates and accepts today in UTC | TASK-010 | `TradelineServiceTest` | Covered | None (see Rec 5) |
| 24 | Tradeline creditorName validation rejects blank or over-100-character values | TASK-009, TASK-011 | `CreateTradelineRequestValidationTest`, `TradelineControllerWebMvcTest` | Covered | None (see Rec 1) |
| 25 | Tradeline balance with more than 2 decimal places returns 400 | TASK-009, TASK-011 | `CreateTradelineRequestValidationTest`, `TradelineControllerWebMvcTest` | Covered | None |
| 26 | Duplicate tradelines under the same consumer are allowed | TASK-010 | `TradelineServiceTest` | Covered | None (see Rec 2) |
| 27 | Client-supplied server fields and extra PII fields are ignored | TASK-005, TASK-007, TASK-009, TASK-011 | `ConsumerControllerWebMvcTest`, `TradelineControllerWebMvcTest` | Covered | None |
| 28 | Malformed UUID in path returns 404 problem+json | TASK-003, TASK-007 | `GlobalExceptionHandlerTest`, `ConsumerControllerWebMvcTest` | Covered | None |
| 29 | Malformed JSON request body returns 400 problem+json without echoing content | TASK-003, TASK-007 | `GlobalExceptionHandlerTest`, `ConsumerControllerWebMvcTest` | Covered | None |
| 30 | Location headers match resource paths on consumer and tradeline creation | TASK-007, TASK-011 | `ConsumerControllerWebMvcTest`, `TradelineControllerWebMvcTest` | Covered | None |
| 31 | Repository seam allows swapping storage implementation without changing service behavior | TASK-004, TASK-008 | `InMemoryConsumerRepositoryTest`, `InMemoryTradelineRepositoryTest` | Covered | None (see Rec 3) |
| 32 | Clock-injected determinism controls age, openedDate, and createdAt | TASK-002, TASK-006, TASK-010 | `ConsumerServiceTest`, `TradelineServiceTest` | Covered | None |

## Constructive Recommendations (Non-Blocking)

1. **Explicitly test `creditorName` blank and `>100` char boundaries**: `TASK-009` and `TASK-011` list the `creditorName` scenario in `gherkin_scenarios`, but `tests_to_write_first` does not name it explicitly. Ensure `CreateTradelineRequestValidationTest` and `TradelineControllerWebMvcTest` include both blank (`"   "`) and 101-character `creditorName` cases.
2. **Explicitly test duplicate tradelines in `TradelineServiceTest`**: `TASK-010` lists `Duplicate tradelines under the same consumer are allowed` in `gherkin_scenarios`; ensure `TradelineServiceTest` asserts two identical tradelines under one consumer both succeed with distinct UUIDs.
3. **Exercise the repository interface seam directly**: In `ConsumerServiceTest` and `TradelineServiceTest` (or a dedicated seam test), verify service behavior against an alternate/fake `ConsumerRepository` and `TradelineRepository` implementation (beyond `InMemory*Repository`) to directly prove `NFR-002`.
4. **Assert zero value echo and `status` absence in `@WebMvcTest`**: Verify `ConsumerControllerWebMvcTest` and `TradelineControllerWebMvcTest` assert that rejected values (blank/over-length names, malformed JSON `"{invalid-json"`, negative balance, full `accountNumberLast4`) are never echoed in the `ProblemDetail` body (`NFR-005`), and that tradeline responses do not contain a `status` field (`CR-007`).
5. **Deterministic UTC `openedDate` validation across layers**: `TASK-009` plans `@PastOrPresent` on `CreateTradelineRequest.openedDate` while `TASK-010` checks `openedDate` against injected `Clock` in `TradelineService`. Ensure `@WebMvcTest` does not fail non-deterministically around UTC midnight if `@PastOrPresent` uses the system default clock rather than the injected UTC `Clock`.

---

## Scoped fix run (Attempt 2)

**Mode**: Pre-code Gate (`test_design_review` — Scoped Fix Re-run)  
**Verdict**: `APPROVED`  
**Scope**: Code-review findings 1, 2, 3, and 9 (existing 57-test suite already passed review).  
**Summary**: Planned tests for all four scoped code-review findings are adequate, deterministic, and directly cover the affected Gherkin scenarios (`#3`, `#13`, `#14`, `#15`, `#20`, `#21`, `#23`, `#28`, `#29`, `#32`) and RFC 9457 / `Clock`-determinism requirements. No blocking gaps identified.

### Scoped Finding Coverage

| Finding | Scope & Planned Fix | Planned Tests | Covered Scenarios / Reqs | Status |
|---|---|---|---|---|
| **1 (MAJOR)** | `GlobalExceptionHandler` extends `ResponseEntityExceptionHandler` (or handles Spring MVC client errors explicitly) to return RFC 9457 `ProblemDetail` with proper 4xx statuses and 500 only for unexpected errors. | 405 unsupported method, 415 unsupported media type, unknown path 404, plus unchanged existing behaviours (400 validation/malformed JSON, 404 domain/UUID, 500 unexpected). | `NFR-001`, `NFR-005`, Scenarios `#3`, `#28`, `#29` | Adequate |
| **2** | Single source of truth in `TradelineService` (using injected `Clock`) for `CREDIT_CARD` `creditLimit` and `openedDate` rules; checks run before consumer-existence lookup (400 before 404). | Service tests for both rules including boundary (`openedDate` today allowed, tomorrow rejected) and unchanged controller 400 contract. | `FR-010`, `FR-012`, `CR-003`, `NFR-008`, Scenarios `#20`, `#21`, `#23`, `#32` | Adequate |
| **3** | Validate consumer future `dateOfBirth` via injected `Clock` in `ConsumerService` (field `dateOfBirth`, 400, message `"must be a past date"`) instead of system-clock `@Past`. | Service tests (future date rejected, today rejected as not past, past date accepted) and controller 400 test. | `FR-009`, `FR-012`, `NFR-008`, Scenarios `#15`, `#32` | Adequate |
| **9** | Replace/augment mocked wrong-consumer-vs-unknown-tradeline 404 test with a real-service + in-memory-repository test comparing both 404 bodies. | Test using real `TradelineService` + `InMemoryConsumerRepository` + `InMemoryTradelineRepository` asserting both 404 `ProblemDetail` bodies are identical. | `P1-FR-06`, `FR-006`, `FR-013`, `EC-005`, `EC-007`, Scenarios `#13`, `#14` | Adequate |

### Scoped Recommendations (Non-Blocking)

1. **Finding 1**: Assert `Content-Type: application/problem+json`, `type: about:blank`, and matching `status` on the new 405, 415, and unknown-path 404 responses, and verify missing request body still yields 400 without echoing raw input.
2. **Finding 2**: Include a service test explicitly verifying 400-before-404 precedence (invalid `creditLimit` or future `openedDate` with an unknown `consumerId` returns `DomainValidationException` 400 rather than `ConsumerNotFoundException` 404), and update any DTO-only validation tests if `@AssertTrue`/`@PastOrPresent` annotations are removed from `CreateTradelineRequest`.
3. **Finding 3**: In `ConsumerControllerWebMvcTests`, assert `errors[0].field == "dateOfBirth"`, `errors[0].message == "must be a past date"`, and zero echo of the submitted `dateOfBirth`.
4. **Finding 9**: Assert both 404 responses share identical `status`, `type`, `title`, and `detail` (full JSON equality) and do not reveal tradeline existence under another consumer.

