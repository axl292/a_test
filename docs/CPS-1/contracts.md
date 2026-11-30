---
type: Architecture Contracts
title: "Architecture Contracts — CPS-1 Phase 1 (Consumers and Tradelines)"
description: "API endpoint contracts, Java 17 DTO and domain records, repository/service/controller signatures, in-memory data schema, RFC 9457 error taxonomy, and NFR constraints for CPS-1."
generated: { by: code-architect, at: 2026-11-30T18:42:00Z }
status: draft
sources:
  - { title: "RTM — CPS-1 Phase 1", path: "rtm.md" }
  - { title: "System Architecture — CPS-1 Phase 1", path: "architecture.md" }
  - { title: "Credit Profile API (v1)", path: "../../okf-test/contracts/credit-profile-api.md" }
  - { title: "Consumer", path: "../../okf-test/domain/consumer.md" }
  - { title: "Tradeline", path: "../../okf-test/domain/tradeline.md" }
  - { title: "Phase 1 - Seed", path: "../../okf-test/requirements/phase-1-seed.md" }
  - { title: "Phase 3 - Persistence", path: "../../okf-test/requirements/phase-3-persistence.md" }
  - { title: "API Design", path: "../../okf-test/guardrails/api-design.md" }
  - { title: "Security and PII", path: "../../okf-test/guardrails/security-and-pii.md" }
  - { title: "Coding Standards", path: "../../okf-test/guardrails/coding-standards.md" }
  - { title: "Testing and Quality", path: "../../okf-test/guardrails/testing-and-quality.md" }
---

# Architecture Contracts — CPS-1 Phase 1

This document defines the exact Phase 1 contracts for `credit-profile-service` (`com.example.creditprofile`). It conforms to the authoritative `okf-test` bundle (`contracts/credit-profile-api.md`, `domain/*`, `guardrails/*`, `requirements/phase-1-seed.md`), [the CPS-1 RTM](rtm.md), and [the CPS-1 System Architecture](architecture.md).

Items marked `[ASSUMED]` (`AS-xx`) extend beyond what is explicitly specified in `okf-test` and reuse the assumption IDs from [the CPS-1 RTM](rtm.md).

---

## 1. API Endpoint Contracts

Base path: `/api/v1` (`CR-004`). Content type: `application/json`; error content type: `application/problem+json` (`NFR-001`).

### Endpoint Summary Table

| Method | Path | Bundle Req | RTM IDs | Success | Errors | `Location` Header |
|---|---|---|---|---|---|---|
| `POST` | `/api/v1/consumers` | `P1-FR-01`, `P1-FR-07` | `FR-001`, `FR-007`, `FR-008`, `FR-009` | `201` (`ConsumerResponse`) | `400` | `/api/v1/consumers/{consumerId}` `[AS-06]` |
| `GET` | `/api/v1/consumers` | `P1-FR-03` | `FR-003` | `200` (`List<ConsumerResponse>`) | — | — |
| `GET` | `/api/v1/consumers/{consumerId}` | `P1-FR-02` | `FR-002` | `200` (`ConsumerResponse`) | `404` | — |
| `POST` | `/api/v1/consumers/{consumerId}/tradelines` | `P1-FR-04`, `P1-FR-07` | `FR-004`, `FR-007`, `FR-010`, `FR-011`, `FR-013` | `201` (`TradelineResponse`) | `400`, `404` | `/api/v1/consumers/{consumerId}/tradelines/{tradelineId}` `[AS-06]` |
| `GET` | `/api/v1/consumers/{consumerId}/tradelines` | `P1-FR-05` | `FR-005`, `FR-013` | `200` (`List<TradelineResponse>`) | `404` | — |
| `GET` | `/api/v1/consumers/{consumerId}/tradelines/{tradelineId}` | `P1-FR-06` | `FR-006`, `FR-013` | `200` (`TradelineResponse`) | `404` | — |

### Endpoint YAML Specifications

Linked requirements: `[P1-FR-01, P1-FR-07, FR-001, FR-007, FR-008, FR-009, FR-012]`
```yaml
endpoint: POST /api/v1/consumers
version: v1
change_type: NEW
breaking: false
request:
  body:
    firstName: string (required, not blank, 1..50 chars)
    lastName: string (required, not blank, 1..50 chars)
    dateOfBirth: date (YYYY-MM-DD, required, past, age >= 18 via Clock UTC)
response:
  201: ConsumerResponse (Location: /api/v1/consumers/{consumerId})
  400: ProblemDetail (validation failure or malformed JSON)
```

Linked requirements: `[P1-FR-03, FR-003, EC-014, AS-02]`
```yaml
endpoint: GET /api/v1/consumers
version: v1
change_type: NEW
breaking: false
request: {}
response:
  200: List<ConsumerResponse> (unpaginated; empty array [] when none exist; insertion order [AS-02])
```

Linked requirements: `[P1-FR-02, FR-002, AS-03]`
```yaml
endpoint: GET /api/v1/consumers/{consumerId}
version: v1
change_type: NEW
breaking: false
request:
  path:
    consumerId: uuid (required)
response:
  200: ConsumerResponse
  404: ProblemDetail (consumer not found or malformed UUID [AS-03])
```

Linked requirements: `[P1-FR-04, P1-FR-07, FR-004, FR-007, FR-010, FR-011, FR-013, CR-002, CR-003]`
```yaml
endpoint: POST /api/v1/consumers/{consumerId}/tradelines
version: v1
change_type: NEW
breaking: false
request:
  path:
    consumerId: uuid (required)
  body:
    creditorName: string (required, not blank, 1..100 chars)
    accountType: enum (required: CREDIT_CARD | MORTGAGE | AUTO_LOAN | STUDENT_LOAN | PERSONAL_LOAN)
    accountNumberLast4: string (required, exactly 4 digits ^\d{4}$)
    balance: decimal (required, >= 0.00, max 2 decimal places)
    creditLimit: decimal (optional, > 0.00, max 2 decimal places; required when accountType == CREDIT_CARD)
    openedDate: date (YYYY-MM-DD, required, <= today UTC)
response:
  201: TradelineResponse (Location: /api/v1/consumers/{consumerId}/tradelines/{tradelineId})
  400: ProblemDetail (validation failure or malformed JSON)
  404: ProblemDetail (consumer not found or malformed UUID [AS-03]; nothing stored)
```

Linked requirements: `[P1-FR-05, FR-005, FR-013, EC-004, EC-006, EC-015, AS-02, AS-03]`
```yaml
endpoint: GET /api/v1/consumers/{consumerId}/tradelines
version: v1
change_type: NEW
breaking: false
request:
  path:
    consumerId: uuid (required)
response:
  200: List<TradelineResponse> (only consumerId's tradelines; empty array [] if none; insertion order [AS-02])
  404: ProblemDetail (consumer not found or malformed UUID [AS-03])
```

Linked requirements: `[P1-FR-06, FR-006, FR-013, EC-005, EC-007, AS-03]`
```yaml
endpoint: GET /api/v1/consumers/{consumerId}/tradelines/{tradelineId}
version: v1
change_type: NEW
breaking: false
request:
  path:
    consumerId: uuid (required)
    tradelineId: uuid (required)
response:
  200: TradelineResponse
  404: ProblemDetail (consumer not found, tradeline not found, tradeline owned by another consumer, or malformed UUID [AS-03])
```

---

## 2. DTO Records and Domain Records

All DTOs and domain models are immutable Java 17 `record`s (`NFR-011`). Monetary fields use `java.math.BigDecimal`; dates use `java.time.LocalDate`; timestamps use `java.time.Instant` (serialized as UTC ISO-8601 with `Z`). No Lombok is used.

### Consumer DTOs (`com.example.creditprofile.consumer.web`)

Linked requirements: `[FR-001, FR-007, FR-008, FR-009, EC-001, EC-008, EC-012, AS-05, AS-08]`

```java
public record CreateConsumerRequest(
    @NotBlank(message = "must not be blank")
    @Size(min = 1, max = 50, message = "must be between 1 and 50 characters")
    String firstName,

    @NotBlank(message = "must not be blank")
    @Size(min = 1, max = 50, message = "must be between 1 and 50 characters")
    String lastName,

    @NotNull(message = "must not be null")
    @Past(message = "must be a past date")
    LocalDate dateOfBirth
) {}

public record ConsumerResponse(
    UUID id,
    String firstName,
    String lastName,
    LocalDate dateOfBirth,
    Instant createdAt
) {}
```

* **18+ Age Rule (`FR-009`, `EC-008`, `NFR-008`, `AS-05`)**: `@Past` on `CreateConsumerRequest.dateOfBirth` catches future or today dates at the DTO boundary. The 18-years-or-older check (`!dateOfBirth.isAfter(LocalDate.now(clock).minusYears(18))` in UTC `[AS-05]`) is evaluated in `ConsumerService` using the injected `java.time.Clock` so tests remain deterministic (`NFR-008`). If the consumer is under 18, `ConsumerService` raises a validation/domain-rule exception mapped to `400` `ProblemDetail` with `errors: [{ "field": "dateOfBirth", "message": "consumer must be at least 18 years old" }]` (never echoing the submitted date).
* **Unknown / Server-Generated Properties (`FR-007`, `EC-016`, `AS-08`)**: `CreateConsumerRequest` has no `id` or `createdAt` fields; Jackson's default `FAIL_ON_UNKNOWN_PROPERTIES = false` ignores any extra client-supplied fields `[AS-08]`.

### Consumer Domain Record (`com.example.creditprofile.consumer.domain`)

Linked requirements: `[FR-008, NFR-004, NFR-011]`

```java
public record Consumer(
    UUID id,
    String firstName,
    String lastName,
    LocalDate dateOfBirth,
    Instant createdAt
) {}
```

### Tradeline DTOs (`com.example.creditprofile.tradeline.web`)

Linked requirements: `[FR-004, FR-007, FR-010, FR-011, CR-002, CR-003, CR-007, EC-003, EC-009..EC-012, AS-04, AS-05, AS-08, AS-09]`

```java
public record CreateTradelineRequest(
    @NotBlank(message = "must not be blank")
    @Size(min = 1, max = 100, message = "must be between 1 and 100 characters")
    String creditorName,

    @NotNull(message = "must not be null")
    AccountType accountType,

    @NotNull(message = "must not be null")
    @Pattern(regexp = "\\d{4}", message = "must be exactly 4 digits")
    String accountNumberLast4,

    @NotNull(message = "must not be null")
    @DecimalMin(value = "0.00", inclusive = true, message = "must be 0 or greater")
    @Digits(integer = 15, fraction = 2, message = "must have at most 2 decimal places") // [AS-09]
    BigDecimal balance,

    @DecimalMin(value = "0.00", inclusive = false, message = "must be greater than 0")
    @Digits(integer = 15, fraction = 2, message = "must have at most 2 decimal places") // [AS-09]
    BigDecimal creditLimit,

    @NotNull(message = "must not be null")
    @PastOrPresent(message = "must not be in the future")
    LocalDate openedDate
) {
    // Cross-field rule (CR-003): creditLimit is required when accountType is CREDIT_CARD.
    @AssertTrue(message = "must not be null for CREDIT_CARD")
    public boolean isCreditLimitValidForAccountType() {
        // Return true when accountType != AccountType.CREDIT_CARD || creditLimit != null
    }
}

public record TradelineResponse(
    UUID id,
    UUID consumerId,
    String creditorName,
    AccountType accountType,
    String accountNumberLast4,
    BigDecimal balance,
    BigDecimal creditLimit,
    LocalDate openedDate,
    Instant createdAt
) {}
```

* **Cross-field `creditLimit` Rule (`CR-003`, `EC-009`)**: Bean Validation invokes `isCreditLimitValidForAccountType()`; if `accountType == CREDIT_CARD` and `creditLimit == null`, `GlobalExceptionHandler` normalizes the field name to `"creditLimit"` in `errors[]` (rather than `"creditLimitValidForAccountType"`). If `creditLimit` is supplied on a non-`CREDIT_CARD` type, it is accepted and stored provided it is `> 0` (`[AS-04]`).
* **Deterministic `openedDate` (`NFR-008`, `AS-05`)**: `@PastOrPresent` provides declarative DTO validation; `TradelineService` also verifies `!openedDate.isAfter(LocalDate.now(clock))` using the injected UTC `Clock` so clock-controlled tests are deterministic.
* **No Full Account Number (`NFR-003`, `EC-010`)**: `CreateTradelineRequest` has no `accountNumber` field—only `accountNumberLast4` (`^\d{4}$`). Any full account number passed in `accountNumberLast4` fails `@Pattern` with `400`, and the rejected value is never echoed (`NFR-005`).
* **Decimal Precision (`AS-09`)**: `@Digits(integer = 15, fraction = 2)` rejects values with more than 2 decimal places (`400`) rather than rounding (`integer = 15` is `[ASSUMED]`).

### Tradeline Domain Record & Enum (`com.example.creditprofile.tradeline.domain`)

Linked requirements: `[CR-002, CR-007, NFR-003, NFR-011]`

```java
public enum AccountType {
    CREDIT_CARD,
    MORTGAGE,
    AUTO_LOAN,
    STUDENT_LOAN,
    PERSONAL_LOAN
}

public record Tradeline(
    UUID id,
    UUID consumerId,
    String creditorName,
    AccountType accountType,
    String accountNumberLast4,
    BigDecimal balance,
    BigDecimal creditLimit,
    LocalDate openedDate,
    Instant createdAt
) {}
```

*(Note: `status` is intentionally omitted in Phase 1 per `CR-007`; it is added in Phase 2.)*

---

## 3. Method Signatures (Repository Seam, Services, Controllers)

Layering rule (`NFR-010`): `web -> service -> repository`. Controllers never import or call repositories. Constructor injection only (`final` fields).

### Repository Interfaces (Phase 3 Swap Seam)

Linked requirements: `[NFR-002, FR-001..FR-006, EC-005]`

No Spring Data, JPA, or persistence-specific types appear in these interfaces. Phase 3 replaces `InMemory*Repository` with JPA adapters implementing these exact signatures.

```java
// com.example.creditprofile.consumer.repository.ConsumerRepository
public interface ConsumerRepository {
    Consumer save(Consumer consumer);
        // Persists a new Consumer (Phase 1: in-memory insertion-ordered map).
        // Side-effects: stores consumer by consumer.id().

    Optional<Consumer> findById(UUID id);
        // Returns the Consumer for id, or Optional.empty() if absent.

    List<Consumer> findAll();
        // Returns all Consumers in insertion order [AS-02]; empty list if none.
}

// com.example.creditprofile.tradeline.repository.TradelineRepository
public interface TradelineRepository {
    Tradeline save(Tradeline tradeline);
        // Persists a new Tradeline (Phase 1: in-memory insertion-ordered map).
        // Side-effects: stores tradeline by tradeline.id().

    List<Tradeline> findByConsumerId(UUID consumerId);
        // Returns all Tradelines owned by consumerId in insertion order [AS-02]; empty list if none.

    Optional<Tradeline> findByConsumerIdAndId(UUID consumerId, UUID id);
        // Returns the Tradeline only if both id matches AND tradeline.consumerId().equals(consumerId).
        // Ensures cross-consumer lookups return Optional.empty() (EC-005).
}
```

### Services

Linked requirements: `[FR-001..FR-013, NFR-005, NFR-008, NFR-010]`

```java
// com.example.creditprofile.consumer.service.ConsumerService
// Dependencies (constructor-injected): ConsumerRepository, Clock
public interface ConsumerServiceContract { // Concrete class ConsumerService in implementation
    ConsumerResponse createConsumer(CreateConsumerRequest request);
        // Validates age >= 18 using injected Clock (UTC) [AS-05]; generates UUID id & Instant.now(clock).
        // Logs consumerId only (never PII) [NFR-005].
        // Raises: ConsumerValidationException (or MethodArgumentNotValid-equivalent 400) if age < 18.
        // Side-effects: saves Consumer via ConsumerRepository.

    ConsumerResponse getConsumer(UUID consumerId);
        // Raises: ConsumerNotFoundException(consumerId) -> 404 if not found.

    List<ConsumerResponse> listConsumers();
        // Returns all consumers in insertion order [AS-02].
}

// com.example.creditprofile.tradeline.service.TradelineService
// Dependencies (constructor-injected): TradelineRepository, ConsumerRepository, Clock
public interface TradelineServiceContract { // Concrete class TradelineService in implementation
    TradelineResponse createTradeline(UUID consumerId, CreateTradelineRequest request);
        // Verifies consumerId exists via ConsumerRepository.findById(consumerId) BEFORE creating.
        // Validates openedDate <= LocalDate.now(clock) and CREDIT_CARD creditLimit rule.
        // Generates UUID id & Instant.now(clock); binds consumerId from path.
        // Logs consumerId and tradelineId only (never creditorName or last4) [NFR-005].
        // Raises: ConsumerNotFoundException(consumerId) -> 404 (nothing stored [EC-002]).
        // Side-effects: saves Tradeline via TradelineRepository.

    List<TradelineResponse> listTradelines(UUID consumerId);
        // Verifies consumerId exists via ConsumerRepository.findById(consumerId).
        // Raises: ConsumerNotFoundException(consumerId) -> 404 [EC-006].
        // Returns only tradelines owned by consumerId [EC-004].

    TradelineResponse getTradeline(UUID consumerId, UUID tradelineId);
        // Calls TradelineRepository.findByConsumerIdAndId(consumerId, tradelineId).
        // Raises: TradelineNotFoundException(consumerId, tradelineId) -> 404 if absent OR owned by another consumer [EC-005].
}
```

### Controllers

Linked requirements: `[FR-001..FR-006, FR-011, NFR-010]`

```java
// com.example.creditprofile.consumer.web.ConsumerController
// @RestController, @RequestMapping("/api/v1/consumers")
// Dependencies (constructor-injected): ConsumerService
public ResponseEntity<ConsumerResponse> createConsumer(@Valid @RequestBody CreateConsumerRequest request);
    // Returns 201 Created with Location: /api/v1/consumers/{id} and ConsumerResponse body.

public ResponseEntity<List<ConsumerResponse>> listConsumers();
    // Returns 200 OK with List<ConsumerResponse>.

public ResponseEntity<ConsumerResponse> getConsumer(@PathVariable UUID consumerId);
    // Returns 200 OK with ConsumerResponse; 404 if not found.

// com.example.creditprofile.tradeline.web.TradelineController
// @RestController, @RequestMapping("/api/v1/consumers/{consumerId}/tradelines")
// Dependencies (constructor-injected): TradelineService
public ResponseEntity<TradelineResponse> createTradeline(
    @PathVariable UUID consumerId,
    @Valid @RequestBody CreateTradelineRequest request);
    // Returns 201 Created with Location: /api/v1/consumers/{consumerId}/tradelines/{id} and TradelineResponse body.

public ResponseEntity<List<TradelineResponse>> listTradelines(@PathVariable UUID consumerId);
    // Returns 200 OK with List<TradelineResponse>; 404 if consumerId not found.

public ResponseEntity<TradelineResponse> getTradeline(
    @PathVariable UUID consumerId,
    @PathVariable UUID tradelineId);
    // Returns 200 OK with TradelineResponse; 404 if consumer/tradeline not found or mismatched owner.
```

---

## 4. Data Model / Schema Changes

Linked requirements: `[NFR-002, NFR-003, NFR-004, CR-001, CR-007, AS-02]`

**No database schema change.** Phase 1 has **no database**; all state is held in-memory behind the `ConsumerRepository` and `TradelineRepository` interfaces (`CR-001`, `NFR-002`).

### Phase 1 In-Memory Structure

* `InMemoryConsumerRepository`: Thread-safe insertion-ordered map (`Collections.synchronizedMap(new LinkedHashMap<UUID, Consumer>())` or `ConcurrentHashMap` + insertion order `[AS-02]`), keyed by `Consumer.id()`.
* `InMemoryTradelineRepository`: Thread-safe insertion-ordered map (`Collections.synchronizedMap(new LinkedHashMap<UUID, Tradeline>())`), keyed by `Tradeline.id()`, with `findByConsumerId` filtering by `tradeline.consumerId().equals(consumerId)` and `findByConsumerIdAndId` matching both `consumerId` and `id`.
* **Account number & PII minimization (`NFR-003`, `NFR-004`)**: **ONLY `accountNumberLast4` is stored.** No full account number field exists anywhere in `CreateTradelineRequest`, `Tradeline`, `TradelineResponse`, or `InMemoryTradelineRepository`. No SSN or government identifier field exists anywhere in Phase 1.

### Phase 3 Relational Schema Sketch (Informational Only `[ASSUMED]`)

When Phase 3 (`okf-test/requirements/phase-3-persistence.md`) swaps the repository implementations to Spring Data JPA + Flyway + PostgreSQL, the relational schema will map as follows (no API contract change):

* **`consumers` table**: `id UUID PRIMARY KEY`, `first_name VARCHAR(50) NOT NULL`, `last_name VARCHAR(50) NOT NULL`, `date_of_birth DATE NOT NULL`, `created_at TIMESTAMPTZ NOT NULL`.
* **`tradelines` table**: `id UUID PRIMARY KEY`, `consumer_id UUID NOT NULL REFERENCES consumers(id)`, `creditor_name VARCHAR(100) NOT NULL`, `account_type VARCHAR(32) NOT NULL`, `account_number_last4 CHAR(4) NOT NULL`, `balance NUMERIC(17,2) NOT NULL`, `credit_limit NUMERIC(17,2) NULL`, `opened_date DATE NOT NULL`, `created_at TIMESTAMPTZ NOT NULL`. Index: `idx_tradelines_consumer_id ON tradelines(consumer_id)`.

---

## 5. Error Taxonomy

Linked requirements: `[NFR-001, NFR-005, FR-012, EC-001..EC-013, AS-03, AS-07]`

All errors are returned as RFC 9457 `application/problem+json` (`org.springframework.http.ProblemDetail`) from a single `@RestControllerAdvice` (`com.example.creditprofile.common.web.GlobalExceptionHandler` `[ASSUMED]`). **Submitted values are never echoed** in `detail` or `errors[]` (`NFR-005`).

**`409 Conflict` is not used in Phase 1** (reserved for Phase 2 invalid status transitions).

| HTTP Status | Exception / Trigger | Problem `title` | `errors` Array | PII / Echo Rules | Linked Reqs |
|---|---|---|---|---|---|
| `400` | `MethodArgumentNotValidException` / `DomainValidationException` (e.g., future/under-18 `dateOfBirth`, negative `balance`, missing `creditLimit` on `CREDIT_CARD`, bad `accountNumberLast4`) | `"Bad Request"` | `[{ "field": "<name>", "message": "<msg>" }]` | Field name + message only; **never echo values** | `FR-012`, `NFR-005`, `EC-001`, `EC-003`, `EC-008..EC-013` |
| `400` | `HttpMessageNotReadableException` (malformed JSON, invalid enum, unparseable date/decimal) `[AS-07]` | `"Bad Request"` | Omitted (or empty) | Generic `"Malformed request body"`; **never echo raw JSON** | `NFR-001`, `NFR-005`, `AS-07` |
| `404` | `ConsumerNotFoundException` | `"Not Found"` | Omitted | Generic `"Consumer not found"`; no PII | `FR-002`, `FR-004`, `FR-005`, `EC-002`, `EC-006` |
| `404` | `TradelineNotFoundException` (absent `tradelineId` OR owned by another consumer) | `"Not Found"` | Omitted | Generic `"Tradeline not found"`; **indistinguishable** whether tradeline exists under another consumer | `FR-006`, `EC-005`, `EC-007` |
| `404` | `MethodArgumentTypeMismatchException` on UUID path variable `[AS-03]` | `"Not Found"` | Omitted | Generic `"Resource not found"`; never echo invalid path segment | `AS-03`, `NFR-005` |
| `500` | Unhandled `Exception` | `"Internal Server Error"` | Omitted | Generic `"An unexpected error occurred"`; no stack trace or PII | `NFR-001`, `NFR-005` |

### Sample `application/problem+json` Bodies

**400 — Validation Failure (`FR-012`, matches `credit-profile-api.md`):**
```json
{
  "type": "about:blank",
  "title": "Bad Request",
  "status": 400,
  "detail": "Validation failed",
  "errors": [
    { "field": "dateOfBirth", "message": "must be a past date" }
  ]
}
```

**400 — Malformed JSON (`[AS-07]`):**
```json
{
  "type": "about:blank",
  "title": "Bad Request",
  "status": 400,
  "detail": "Malformed request body"
}
```

**404 — Not Found (`ConsumerNotFoundException` / `TradelineNotFoundException`, `[OI-10]`):**
```json
{
  "type": "about:blank",
  "title": "Not Found",
  "status": 404,
  "detail": "Consumer not found"
}
```

**500 — Generic Internal Error:**
```json
{
  "type": "about:blank",
  "title": "Internal Server Error",
  "status": 500,
  "detail": "An unexpected error occurred"
}
```

---

## 6. NFR Constraints

Linked requirements: `[NFR-001..NFR-012, CR-004..CR-006]`

* **PII & Security (`NFR-003`, `NFR-004`, `NFR-005`, `NFR-012`)**:
  * PII fields (`firstName`, `lastName`, `dateOfBirth`, `accountNumberLast4`) must **never** be written to logs; log UUIDs only.
  * Submitted values must **never** be echoed in error responses.
  * No full account number field or SSN/government identifier is accepted or stored.
  * Test fixtures must use obviously fake data and zero secrets.
* **Layering & Coding Standards (`NFR-010`, `NFR-011`, `CR-005`)**:
  * Strict package layering: `web -> service -> repository`. Controllers must never import or invoke repositories.
  * Constructor injection only (`final` fields); no field injection; no Lombok.
  * Java 17, Spring Boot 4.2.0, single Maven module, base package `com.example.creditprofile`, Nexus `efxmaven` mirror.
* **Deterministic Time (`NFR-008`)**:
  * Inject `java.time.Clock` (configured as `Clock.systemUTC()` in `ClockConfig`) into services; never call `LocalDate.now()` or `Instant.now()` without `clock`.
* **Testing & Quality Gates (`NFR-006`, `NFR-007`, `NFR-009`)**:
  * Unit tests cover services and validation/domain rules (with fixed `Clock`); `@WebMvcTest` slice tests cover controllers, serialization, status codes, `Location` headers, and `ProblemDetail` responses.
  * Every functional requirement ID (`P1-FR-01` .. `P1-FR-07`) must appear in at least one test `@DisplayName` or comment.
  * Both `mvn -B verify` and `scripts/okf-guardrail-check.sh` must pass before completion.

---

## 7. Proposed Bundle Updates

*(No changes were made to `/home/efx_container_user/workspaces/okf-test`. The items below are surfaced for human review if the bundle is updated later; Phase 1 implementation proceeds under the RTM assumptions `AS-01..AS-10`.)*

1. **`Location` header templates (`AS-06` / `OI-6`)**: Explicitly state `/api/v1/consumers/{consumerId}` and `/api/v1/consumers/{consumerId}/tradelines/{tradelineId}` in `contracts/credit-profile-api.md`.
2. **`404` `ProblemDetail` convention (`OI-10`)**: Add an example `404` `application/problem+json` body in `contracts/credit-profile-api.md` confirming `type: "about:blank"` and `title: "Not Found"`.
3. **Decimal integer precision (`AS-09`)**: Confirm maximum integer digits for `balance` and `creditLimit` (assumed `integer = 15, fraction = 2`).
4. **Edge-case clarifications (`OI-1..OI-5`, `OI-7`, `OI-8`)**: Confirm duplicate consumers/tradelines (`AS-01`, `AS-10`), insertion ordering (`AS-02`), non-UUID path `404` (`AS-03`), `creditLimit` on non-`CREDIT_CARD` (`AS-04`), inclusive 18th birthday in UTC (`AS-05`), malformed JSON `400` (`AS-07`), and ignoring unknown JSON properties (`AS-08`).
