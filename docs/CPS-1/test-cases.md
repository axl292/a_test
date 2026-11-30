---
type: Reference
title: "Test Cases & Coverage Matrix — CPS-1 Phase 1 (Consumers and Tradelines)"
description: "OKF Reference concept linking to the Gherkin test scenarios in test-cases.feature and mapping every RTM requirement, edge case, assumption, and NFR to scenario names."
generated: { by: test-case-generator, at: 2026-11-30T18:45:00Z }
status: draft
sources:
  - { title: "RTM — CPS-1 Phase 1", path: "rtm.md" }
  - { title: "Phase 1 - Seed", path: "../../okf-test/requirements/phase-1-seed.md" }
  - { title: "Credit Profile API (v1)", path: "../../okf-test/contracts/credit-profile-api.md" }
  - { title: "Testing and Quality", path: "../../okf-test/guardrails/testing-and-quality.md" }
---

# Test Cases & Coverage Matrix — CPS-1 Phase 1

Gherkin feature file: [test-cases.feature](test-cases.feature) (32 scenarios covering all Phase 1 functional requirements, acceptance criteria, edge cases, assumptions, and behavioral NFRs).

Assumed behaviors (`AS-01`..`AS-10`) are tagged `@assumed` in [test-cases.feature](test-cases.feature) so they can be filtered independently of bundle-stated requirements.

## 1. Bundle Functional Requirements (`P1-FR-01`..`P1-FR-07`)

| ID | Scenario(s) |
|---|---|
| `P1-FR-01` | Create a consumer with valid data returns 201 and generated fields; Location headers match resource paths on consumer and tradeline creation |
| `P1-FR-02` | Get an existing consumer by id returns 200; Get an unknown consumer by id returns 404 problem+json |
| `P1-FR-03` | List all consumers returns all created consumers in insertion order; List consumers when none exist returns an empty array |
| `P1-FR-04` | Create a tradeline for an existing consumer returns 201 with generated fields; Post a tradeline for an unknown consumer returns 404 and stores nothing; Location headers match resource paths on consumer and tradeline creation |
| `P1-FR-05` | List tradelines for a consumer returns only that consumer's tradelines; List tradelines for an existing consumer with no tradelines returns an empty array; List tradelines for an unknown consumer returns 404 |
| `P1-FR-06` | Get a tradeline belonging to the requested consumer returns 200; Tradeline requested under the wrong consumer returns 404 without revealing existence; Get an unknown tradeline under an existing consumer returns 404 |
| `P1-FR-07` | Create a consumer with valid data returns 201 and generated fields; Create a tradeline for an existing consumer returns 201 with generated fields; Client-supplied server fields and extra PII fields are ignored |

## 2. Acceptance Criteria (`AC-1`..`AC-6`)

| ID | Scenario(s) |
|---|---|
| `AC-1` | Create a consumer with valid data returns 201 and generated fields |
| `AC-2` | Consumer with future dateOfBirth returns 400 problem+json without echoing submitted value |
| `AC-3` | Post a tradeline for an unknown consumer returns 404 and stores nothing |
| `AC-4` | Tradeline with negative balance returns 400 without echoing submitted value |
| `AC-5` | List tradelines for a consumer returns only that consumer's tradelines |
| `AC-6` | Tradeline requested under the wrong consumer returns 404 without revealing existence |

## 3. Functional Requirements (`FR-001`..`FR-013`)

| ID | Scenario(s) |
|---|---|
| `FR-001` | Create a consumer with valid data returns 201 and generated fields; Duplicate consumers with identical name and dateOfBirth are allowed; Location headers match resource paths on consumer and tradeline creation; Repository seam allows swapping storage implementation without changing service behavior |
| `FR-002` | Get an existing consumer by id returns 200; Get an unknown consumer by id returns 404 problem+json; Malformed UUID in path returns 404 problem+json |
| `FR-003` | List all consumers returns all created consumers in insertion order; List consumers when none exist returns an empty array |
| `FR-004` | Create a tradeline for an existing consumer returns 201 with generated fields; Post a tradeline for an unknown consumer returns 404 and stores nothing; Duplicate tradelines under the same consumer are allowed; Repository seam allows swapping storage implementation without changing service behavior |
| `FR-005` | List tradelines for a consumer returns only that consumer's tradelines; List tradelines for an existing consumer with no tradelines returns an empty array; List tradelines for an unknown consumer returns 404; Malformed UUID in path returns 404 problem+json |
| `FR-006` | Get a tradeline belonging to the requested consumer returns 200; Tradeline requested under the wrong consumer returns 404 without revealing existence; Get an unknown tradeline under an existing consumer returns 404; Malformed UUID in path returns 404 problem+json |
| `FR-007` | Create a consumer with valid data returns 201 and generated fields; Create a tradeline for an existing consumer returns 201 with generated fields; Client-supplied server fields and extra PII fields are ignored |
| `FR-008` | Create a consumer with valid data returns 201 and generated fields; Get an existing consumer by id returns 200; Clock-injected determinism controls age, openedDate, and createdAt |
| `FR-009` | Consumer with future dateOfBirth returns 400 problem+json without echoing submitted value; Consumer younger than 18 years old returns 400 on dateOfBirth; Consumer on their exact 18th birthday in UTC is accepted; Consumer input validation rejects blank or over-length names; Clock-injected determinism controls age, openedDate, and createdAt |
| `FR-010` | Create a tradeline for an existing consumer returns 201 with generated fields; Tradeline with negative balance returns 400 without echoing submitted value; CREDIT_CARD tradeline without positive creditLimit returns 400; Non-CREDIT_CARD tradeline accepts omitted or positive creditLimit; Full account number in accountNumberLast4 is rejected with 400 and never stored; Tradeline openedDate rejects future dates and accepts today in UTC; Tradeline creditorName validation rejects blank or over-100-character values; Tradeline balance with more than 2 decimal places returns 400; Clock-injected determinism controls age, openedDate, and createdAt |
| `FR-011` | Create a tradeline for an existing consumer returns 201 with generated fields; Location headers match resource paths on consumer and tradeline creation |
| `FR-012` | Consumer with future dateOfBirth returns 400 problem+json without echoing submitted value; Consumer younger than 18 years old returns 400 on dateOfBirth; Consumer input validation rejects blank or over-length names; Tradeline with negative balance returns 400 without echoing submitted value; CREDIT_CARD tradeline without positive creditLimit returns 400; Full account number in accountNumberLast4 is rejected with 400 and never stored; Tradeline openedDate rejects future dates and accepts today in UTC; Tradeline creditorName validation rejects blank or over-100-character values; Tradeline balance with more than 2 decimal places returns 400 |
| `FR-013` | Create a tradeline for an existing consumer returns 201 with generated fields; List tradelines for a consumer returns only that consumer's tradelines; Get a tradeline belonging to the requested consumer returns 200; Tradeline requested under the wrong consumer returns 404 without revealing existence |

## 4. Edge Cases (`EC-001`..`EC-016`)

| ID | Scenario(s) |
|---|---|
| `EC-001` | Consumer with future dateOfBirth returns 400 problem+json without echoing submitted value |
| `EC-002` | Post a tradeline for an unknown consumer returns 404 and stores nothing |
| `EC-003` | Tradeline with negative balance returns 400 without echoing submitted value |
| `EC-004` | List tradelines for a consumer returns only that consumer's tradelines |
| `EC-005` | Tradeline requested under the wrong consumer returns 404 without revealing existence |
| `EC-006` | List tradelines for an unknown consumer returns 404 |
| `EC-007` | Get an unknown tradeline under an existing consumer returns 404 |
| `EC-008` | Consumer younger than 18 years old returns 400 on dateOfBirth |
| `EC-009` | CREDIT_CARD tradeline without positive creditLimit returns 400 |
| `EC-010` | Full account number in accountNumberLast4 is rejected with 400 and never stored |
| `EC-011` | Tradeline openedDate rejects future dates and accepts today in UTC |
| `EC-012` | Consumer input validation rejects blank or over-length names; Tradeline creditorName validation rejects blank or over-100-character values |
| `EC-013` | Consumer with future dateOfBirth returns 400 problem+json without echoing submitted value; Consumer younger than 18 years old returns 400 on dateOfBirth; Consumer input validation rejects blank or over-length names; Tradeline with negative balance returns 400 without echoing submitted value; CREDIT_CARD tradeline without positive creditLimit returns 400; Full account number in accountNumberLast4 is rejected with 400 and never stored; Tradeline creditorName validation rejects blank or over-100-character values |
| `EC-014` | List consumers when none exist returns an empty array |
| `EC-015` | List tradelines for an existing consumer with no tradelines returns an empty array |
| `EC-016` | Client-supplied server fields and extra PII fields are ignored |

## 5. Assumed Items (`AS-01`..`AS-10`, all tagged `@assumed`)

| ID | Scenario(s) |
|---|---|
| `AS-01` | Duplicate consumers with identical name and dateOfBirth are allowed |
| `AS-02` | List all consumers returns all created consumers in insertion order; List tradelines for a consumer returns only that consumer's tradelines |
| `AS-03` | Malformed UUID in path returns 404 problem+json |
| `AS-04` | Non-CREDIT_CARD tradeline accepts omitted or positive creditLimit |
| `AS-05` | Consumer on their exact 18th birthday in UTC is accepted; Tradeline openedDate rejects future dates and accepts today in UTC |
| `AS-06` | Location headers match resource paths on consumer and tradeline creation |
| `AS-07` | Malformed JSON request body returns 400 problem+json without echoing content |
| `AS-08` | Client-supplied server fields and extra PII fields are ignored |
| `AS-09` | Tradeline balance with more than 2 decimal places returns 400 |
| `AS-10` | Duplicate tradelines under the same consumer are allowed |

## 6. Non-Functional Requirements (`NFR-001`..`NFR-012`) & Constraints (`CR-001`..`CR-007`)

| ID | Scenario(s) / Status |
|---|---|
| `NFR-001` | Covered by all `400` and `404` `application/problem+json` scenarios (e.g., Get an unknown consumer by id returns 404 problem+json; Consumer with future dateOfBirth returns 400 problem+json without echoing submitted value) |
| `NFR-002` | Repository seam allows swapping storage implementation without changing service behavior |
| `NFR-003` | Create a tradeline for an existing consumer returns 201 with generated fields; Full account number in accountNumberLast4 is rejected with 400 and never stored; Client-supplied server fields and extra PII fields are ignored |
| `NFR-004` | Create a consumer with valid data returns 201 and generated fields; Client-supplied server fields and extra PII fields are ignored |
| `NFR-005` | Consumer with future dateOfBirth returns 400 problem+json without echoing submitted value; Tradeline with negative balance returns 400 without echoing submitted value; Full account number in accountNumberLast4 is rejected with 400 and never stored; Malformed JSON request body returns 400 problem+json without echoing content |
| `NFR-008` | Consumer younger than 18 years old returns 400 on dateOfBirth; Consumer on their exact 18th birthday in UTC is accepted; Tradeline openedDate rejects future dates and accepts today in UTC; Clock-injected determinism controls age, openedDate, and createdAt |
| `NFR-012` | Create a consumer with valid data returns 201 and generated fields (and all scenarios use obviously fake test data) |
| `CR-002` | Create a tradeline for an existing consumer returns 201 with generated fields; Non-CREDIT_CARD tradeline accepts omitted or positive creditLimit |
| `CR-003` | CREDIT_CARD tradeline without positive creditLimit returns 400; Non-CREDIT_CARD tradeline accepts omitted or positive creditLimit |
| `CR-004` | Create a tradeline for an existing consumer returns 201 with generated fields |
| `CR-007` | Create a tradeline for an existing consumer returns 201 with generated fields |

## 7. Uncovered Requirements

* **Uncovered FRs (`FR-001`..`FR-013`, `P1-FR-01`..`P1-FR-07`)**: None (`0` uncovered).
* **Uncovered ECs (`EC-001`..`EC-016`)**: None (`0` uncovered).
* **Uncovered AS (`AS-01`..`AS-10`)**: None (`0` uncovered).
* **Uncovered NFRs / Constraints (Non-Behavioral / Build & Architecture)**:
  * `NFR-006`: Unit and `@WebMvcTest` test pyramid structure (enforced at test-implementation & code review).
  * `NFR-007`: Requirement IDs in JUnit `@DisplayName` or comments (enforced at test-implementation; Gherkin tags already carry all IDs).
  * `NFR-009`: `mvn verify` and `scripts/okf-guardrail-check.sh` build gates.
  * `NFR-010`: Package layering (`web -> service -> repository`) and constructor injection.
  * `NFR-011`: Java 17 records, `BigDecimal`, and `java.time` types.
  * `CR-001`, `CR-005`, `CR-006`: Scope boundaries, Java 17 / Spring Boot 4.2 stack, and bundle-first contract governance.
