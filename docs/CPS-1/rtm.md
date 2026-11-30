---
type: Requirements Traceability Matrix
title: "RTM — CPS-1 Phase 1 (Consumers and Tradelines)"
description: Atomic functional, non-functional, constraint and edge-case requirements for CPS-1, with source and STATED/DERIVED/ASSUMED status.
generated: { by: product-feature-analyzer, at: 2026-11-30T18:35:00Z }
status: draft
sources:
  - { title: "Phase 1 - Seed", path: "okf-test/requirements/phase-1-seed.md" }
  - { title: "Credit Profile API (v1)", path: "okf-test/contracts/credit-profile-api.md" }
  - { title: "Consumer", path: "okf-test/domain/consumer.md" }
  - { title: "Tradeline", path: "okf-test/domain/tradeline.md" }
  - { title: "Glossary", path: "okf-test/domain/glossary.md" }
  - { title: "API Design", path: "okf-test/guardrails/api-design.md" }
  - { title: "Security and PII", path: "okf-test/guardrails/security-and-pii.md" }
  - { title: "Technology Stack", path: "okf-test/guardrails/technology-stack.md" }
  - { title: "Testing and Quality", path: "okf-test/guardrails/testing-and-quality.md" }
  - { title: "Coding Standards", path: "okf-test/guardrails/coding-standards.md" }
  - { title: "a_test AGENTS.md", path: "AGENTS.md" }
---

# Requirements Traceability Matrix — CPS-1

Story: As a consumer-data analyst, I can create a consumer and add tradelines (accounts) to them, and list a consumer's tradelines via a REST API, with in-memory storage and input validation. (No Jira; CPS-1 is a local key.)

Source file abbreviations: SEED = requirements/phase-1-seed.md, API = contracts/credit-profile-api.md, CON = domain/consumer.md, TL = domain/tradeline.md, APID = guardrails/api-design.md, SEC = guardrails/security-and-pii.md, STACK = guardrails/technology-stack.md, TEST = guardrails/testing-and-quality.md, CODE = guardrails/coding-standards.md, AGENTS = a_test/AGENTS.md.

## §1 Acceptance Criteria Register (verbatim from SEED)

| AC | Text | Status |
|---|---|---|
| AC-1 | Given valid consumer data, when it is posted, then the response is `201`, the body has a generated `id` and `createdAt`, and `Location` points to the new consumer. | active |
| AC-2 | Given a consumer with `dateOfBirth` in the future, when it is posted, then the response is `400` with a problem body listing the `dateOfBirth` violation. | active |
| AC-3 | Given an unknown `consumerId`, when a tradeline is posted, then the response is `404` and nothing is stored. | active |
| AC-4 | Given a tradeline with a negative `balance`, when it is posted, then the response is `400`. | active |
| AC-5 | Given two consumers each with tradelines, when one consumer's tradelines are listed, then only that consumer's tradelines are returned. | active |
| AC-6 | Given a tradeline id that belongs to consumer A, when it is requested under consumer B, then the response is `404`. | active |

## §2 Requirements

Status: STATED = literally in the bundle; DERIVED = follows directly from stated text; ASSUMED = gap not covered by the bundle.

### Functional (FR)

| ID | Requirement | Type | Source | Status | ACs |
|---|---|---|---|---|---|
| FR-001 | `POST /api/v1/consumers` creates a consumer, returns `201` with a `Location` header (P1-FR-01). | FR | SEED, API | STATED | AC-1 |
| FR-002 | `GET /api/v1/consumers/{consumerId}` returns the consumer or `404` (P1-FR-02). | FR | SEED, API | STATED | — (no AC; see OI-9) |
| FR-003 | `GET /api/v1/consumers` returns all consumers, unpaginated (P1-FR-03). | FR | SEED, API | STATED | — (no AC; see OI-9) |
| FR-004 | `POST /api/v1/consumers/{consumerId}/tradelines` creates a tradeline for an existing consumer; `404` if the consumer does not exist (P1-FR-04). | FR | SEED, API | STATED | AC-3, AC-4 |
| FR-005 | `GET /api/v1/consumers/{consumerId}/tradelines` lists that consumer's tradelines; `404` if the consumer does not exist (P1-FR-05). | FR | SEED, API | STATED | AC-5 |
| FR-006 | `GET /api/v1/consumers/{consumerId}/tradelines/{tradelineId}` returns one tradeline; `404` if it does not exist or belongs to another consumer (P1-FR-06). | FR | SEED, API | STATED | AC-6 |
| FR-007 | Identifiers are server-generated UUIDs; clients cannot supply them (P1-FR-07). | FR | SEED, API, APID | STATED | AC-1 |
| FR-008 | Consumer response contains `id`, `firstName`, `lastName`, `dateOfBirth`, `createdAt` (UTC, `Z`). | FR | API, CON | STATED | AC-1 |
| FR-009 | Consumer input validation: `firstName`/`lastName` required, not blank, 1–50 chars; `dateOfBirth` required, in the past, consumer at least 18 years old. | FR | API, CON | STATED | AC-2 |
| FR-010 | Tradeline input validation: `creditorName` required 1–100 not blank; `accountType` required enum; `accountNumberLast4` exactly 4 digits; `balance` required, ≥ 0, 2 decimals; `creditLimit` optional, > 0; `openedDate` required, not in the future. | FR | API, TL | STATED | AC-4 |
| FR-011 | `POST` tradeline returns `201` with a `Location` header and a Tradeline body (request fields plus `id`, `consumerId`, `createdAt`). | FR | API, APID | STATED | AC-3 |
| FR-012 | Validation failure returns `400` with an `errors` array of `{field, message}`. | FR | API, APID | STATED | AC-2, AC-4 |
| FR-013 | Tradeline belongs to exactly one consumer; `consumerId` is the owner and is taken from the path. | FR | TL | DERIVED | AC-5, AC-6 |

### Non-functional (NFR)

| ID | Requirement | Type | Source | Status | ACs |
|---|---|---|---|---|---|
| NFR-001 | Errors use RFC 9457 `application/problem+json` (`ProblemDetail`) through one `@RestControllerAdvice`; specific exceptions (e.g. `ConsumerNotFoundException`) are mapped centrally. | NFR | API, APID, CODE | STATED | AC-2, AC-3, AC-6 |
| NFR-002 | Storage is in-memory behind a repository interface (per feature), so Phase 3 can swap to JPA/Flyway without changing service/web layers. | NFR | SEED, STACK | STATED | AC-1, AC-3 |
| NFR-003 | Only the last four digits of an account number are stored; the full number is never stored. | NFR | SEED, TL, SEC | STATED | AC-4 |
| NFR-004 | No PII beyond the Consumer and Tradeline schema fields is accepted or stored; no SSN/government identifiers. | NFR | SEED, CON, SEC | STATED | AC-1 |
| NFR-005 | Submitted values are never echoed in error messages; PII values are never logged (ids only). | NFR | SEC, API | STATED | AC-2 |
| NFR-006 | Behavior covered by unit tests (services/rules) and `@WebMvcTest` slice tests (controllers/validation). | NFR | SEED, TEST | STATED | AC-1..AC-6 |
| NFR-007 | Every requirement id (e.g. `P1-FR-01`) is named in at least one test display name or comment. | NFR | TEST | STATED | AC-1..AC-6 |
| NFR-008 | Tests are deterministic: an injected `Clock` is used, never `LocalDate.now()` directly. | NFR | TEST, CODE | STATED | AC-2 |
| NFR-009 | `mvn verify` and `scripts/okf-guardrail-check.sh` pass before completion/PR. | NFR | TEST, AGENTS | STATED | all |
| NFR-010 | Layering `web` → `service` → `repository`; controllers never touch repositories; business rules in services/domain; constructor injection only. | NFR | STACK, CODE | STATED | all |
| NFR-011 | DTOs are records, never persistence entities; money is `BigDecimal`; `java.time` types. | NFR | APID, CODE, STACK | STATED | AC-4 |
| NFR-012 | Test data uses obviously fake values; no secrets in repo or fixtures. | NFR | TEST, SEC | STATED | all |

### Constraints (CR)

| ID | Requirement | Type | Source | Status | ACs |
|---|---|---|---|---|---|
| CR-001 | Out of scope: persistence, update/delete, pagination, authentication, status rules, scoring. | CONSTRAINT | SEED | STATED | — |
| CR-002 | `accountType` ∈ {`CREDIT_CARD`, `MORTGAGE`, `AUTO_LOAN`, `STUDENT_LOAN`, `PERSONAL_LOAN`}. | CONSTRAINT | API, TL | STATED | AC-4 |
| CR-003 | `creditLimit` is required (and > 0) when `accountType` is `CREDIT_CARD`; `CREDIT_CARD` is the only revolving type. | CONSTRAINT | API, TL | STATED | AC-4 |
| CR-004 | Base path `/api/v1`, plural lowercase nouns, JSON only; dates `YYYY-MM-DD`, timestamps UTC ISO 8601 `Z`. | CONSTRAINT | API, APID | STATED | all |
| CR-005 | Java 17, Spring Boot 4.2.x (no Boot 3), single Maven module, base package `com.example.creditprofile`, feature-first packages; Maven via Nexus `efxmaven`. | CONSTRAINT | STACK, AGENTS | STATED | — |
| CR-006 | Implementation must match the API contract; contract changes are made in the bundle first (bundle wins). | CONSTRAINT | APID, AGENTS | STATED | — |
| CR-007 | Tradeline `status` is not part of Phase 1 (added in Phase 2). | CONSTRAINT | TL, SEED | DERIVED | — |

### Edge cases (EC)

| ID | Requirement / scenario | Type | Source | Status | Linked |
|---|---|---|---|---|---|
| EC-001 | Consumer with future `dateOfBirth` → `400`, problem body lists `dateOfBirth` violation, nothing stored. | EDGE | SEED | DERIVED | AC-2, FR-009 |
| EC-002 | Tradeline POST with unknown `consumerId` → `404` problem, nothing stored. | EDGE | SEED | DERIVED | AC-3, FR-004 |
| EC-003 | Tradeline with negative `balance` → `400`. | EDGE | SEED | DERIVED | AC-4, FR-010 |
| EC-004 | Two consumers each with tradelines: listing one returns only its own. | EDGE | SEED | DERIVED | AC-5, FR-005 |
| EC-005 | **Tradeline id of consumer A requested under consumer B → `404`** (same shape as not-found; must not reveal that it exists). | EDGE | SEED | DERIVED | AC-6, FR-006 |
| EC-006 | `GET` tradelines for unknown consumer → `404`. | EDGE | SEED | DERIVED | FR-005 |
| EC-007 | `GET` tradeline with unknown `tradelineId` under existing consumer → `404`. | EDGE | SEED | DERIVED | FR-006 |
| EC-008 | Consumer younger than 18 → `400` on `dateOfBirth`. | EDGE | API, CON | DERIVED | FR-009 |
| EC-009 | `CREDIT_CARD` without `creditLimit`, or `creditLimit` ≤ 0 → `400`. | EDGE | API, TL | DERIVED | CR-003 |
| EC-010 | `accountNumberLast4` not exactly 4 digits (e.g. full number supplied) → `400`; full number never stored. | EDGE | API, SEC | DERIVED | NFR-003 |
| EC-011 | `openedDate` in the future → `400`. | EDGE | API | DERIVED | FR-010 |
| EC-012 | Blank, missing or over-length (>50 / >100) names → `400`. | EDGE | API | DERIVED | FR-009, FR-010 |
| EC-013 | Error body never echoes submitted values (e.g. a rejected `accountNumberLast4`). | EDGE | SEC, API | DERIVED | NFR-005 |
| EC-014 | No consumers yet → `GET /consumers` returns `200` with empty array. | EDGE | SEED | DERIVED | FR-003 |
| EC-015 | Existing consumer with no tradelines → `200` with empty array. | EDGE | SEED | DERIVED | FR-005 |
| EC-016 | Client-supplied `id`/`createdAt`/`consumerId` is never used as the stored value (server generates). | EDGE | SEED | DERIVED | FR-007 |

### Assumed (genuine gaps — not stated in bundle)

| ID | Gap and working assumption | Type | Source | Status | Linked |
|---|---|---|---|---|---|
| AS-01 | Duplicate consumers (same name + DOB) are allowed; no uniqueness rule. | EDGE | none | ASSUMED | FR-001 |
| AS-02 | List ordering of consumers/tradelines is unspecified; assume insertion (creation) order. | EDGE | none | ASSUMED | FR-003, FR-005 |
| AS-03 | Malformed (non-UUID) path id → `404` (vs `400`). | EDGE | none | ASSUMED | FR-002, FR-005, FR-006 |
| AS-04 | `creditLimit` supplied on non-`CREDIT_CARD` types: accepted and stored vs rejected (TL says "revolving accounts only"). | EDGE | none | ASSUMED | CR-003 |
| AS-05 | 18-year check boundary: consumer is valid on exactly their 18th birthday (inclusive), computed with injected `Clock` in UTC; "past" means strictly before today, `openedDate` of today is allowed. | EDGE | none | ASSUMED | FR-009 |
| AS-06 | `Location` header format on tradeline POST: `/api/v1/consumers/{consumerId}/tradelines/{tradelineId}` (consumer `Location` assumed `/api/v1/consumers/{id}`). | EDGE | none | ASSUMED | FR-011, FR-001 |
| AS-07 | Malformed/unreadable JSON body → `400` problem+json (no `errors` array required, no echo of content). | EDGE | none | ASSUMED | NFR-001 |
| AS-08 | Client-supplied server fields / unknown JSON properties are silently ignored rather than rejected with `400`. | EDGE | none | ASSUMED | FR-007 |
| AS-09 | `balance`/`creditLimit` with more than 2 decimals → `400` (rejected, not rounded). | EDGE | none | ASSUMED | FR-010 |
| AS-10 | Duplicate tradelines (same creditor + last4) under one consumer are allowed. | EDGE | none | ASSUMED | FR-004 |

## §3 Traceability Summary

| Req group | ACs | Edge cases | Test level (planned) | Test IDs | Coverage |
|---|---|---|---|---|---|
| FR-001, FR-007, FR-008 | AC-1 | EC-016, AS-01, AS-06 | unit + WebMvc | TBD (task-plan) | uncovered |
| FR-002, FR-003 | none | EC-014, AS-02, AS-03 | unit + WebMvc | TBD | uncovered |
| FR-004, FR-010, FR-011 | AC-3, AC-4 | EC-002, EC-003, EC-009..EC-012, AS-04, AS-09, AS-10 | unit + WebMvc | TBD | uncovered |
| FR-005 | AC-5 | EC-004, EC-006, EC-015, AS-02 | unit + WebMvc | TBD | uncovered |
| FR-006 | AC-6 | EC-005, EC-007 | unit + WebMvc | TBD | uncovered |
| FR-009, FR-012 | AC-2 | EC-001, EC-008, EC-013, AS-05 | unit + WebMvc | TBD | uncovered |
| NFR-001 | AC-2, AC-3, AC-6 | AS-07 | WebMvc | TBD | uncovered |
| NFR-002..NFR-005 | AC-1, AC-3, AC-4 | EC-010 | unit | TBD | uncovered |

## §4 Open Items & Assumptions (for the human reviewer)

| ID | Question | Related |
|---|---|---|
| OI-1 | Are duplicate consumers permitted? | AS-01 |
| OI-2 | Required ordering for list responses? | AS-02 |
| OI-3 | Malformed UUID in path: `404` or `400`? | AS-03 |
| OI-4 | `creditLimit` on non-credit-card types: reject, ignore or store? | AS-04 |
| OI-5 | Is the 18th birthday inclusive; which time zone defines "today"? | AS-05 |
| OI-6 | Exact `Location` URI format for tradelines (and consumers)? | AS-06 |
| OI-7 | Malformed JSON → `400`; any additional problem fields? | AS-07 |
| OI-8 | Unknown/client-supplied properties: ignore or reject? Over-precise decimals: reject or round? Duplicate tradelines allowed? | AS-08..AS-10 |
| OI-9 | P1-FR-02 and P1-FR-03 have no acceptance criteria; confirm the contract suffices. | FR-002, FR-003 |
| OI-10 | Problem `type`/`title` values for 404 (contract only shows `about:blank` for 400); confirm the same convention. | NFR-001 |

## §5 Counts

| Group | Count |
|---|---|
| FR | 13 |
| NFR | 12 |
| CR | 7 |
| EC (derived) | 16 |
| AS (assumed) | 10 |
| **Total** | **58** |

STATED: 30 (FR 12, NFR 12, CR 6); DERIVED: 18 (FR-013, CR-007, EC-001..016); ASSUMED: 10.

**ASSUMED count:** 10 of 58 — ratio 0.172 — ✅ pass (≤ 20%).
