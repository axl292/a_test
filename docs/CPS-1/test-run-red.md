---
type: Test Run Report
title: "Red Phase Test Run Evidence — CPS-1 Phase 1"
description: "Failing-first TDD test suite, compile-only stub inventory, and Maven Red-phase execution evidence for CPS-1."
generated: { by: test-implementer, at: 2026-11-30T20:09:00Z }
status: draft
sources:
  - { title: "Task Plan", path: "task-plan.yaml" }
  - { title: "Test Cases", path: "test-cases.feature" }
  - { title: "Architecture Contracts", path: "contracts.md" }
---

# Red Phase Test Run Evidence — CPS-1

## Summary

- **Command:** `mvn -B test`
- **Guardrail Check:** `scripts/okf-guardrail-check.sh` — PASSED (`okf-test @ 0e64169`)
- **Total Tests Run:** 57 (56 new Red-phase tests + 1 baseline `CreditProfileApplicationTests.contextLoads`)
- **Passed:** 2 (`CreditProfileApplicationTests.contextLoads`, `CreateTradelineRequestValidationTests.FR_010_AS_04_nonCreditCardAllowsNullOrPositiveCreditLimit`)
- **Failures:** 11
- **Errors:** 44
- **Skipped:** 0

All 8 `test_first` tasks (`TASK-003`, `TASK-004`, `TASK-006`, `TASK-007`, `TASK-008`, `TASK-009`, `TASK-010`, `TASK-011`) fail as expected against the compile-only stubs, while the existing `CreditProfileApplicationTests.contextLoads` continues to pass.

---

## Test Files Written (`src/test/java/com/example/creditprofile/...`)

1. `src/test/java/com/example/creditprofile/common/web/GlobalExceptionHandlerTests.java` (`TASK-003`, 7 tests)
   - Bean Validation 400 `ProblemDetail` with `errors[{field, message}]` and no value echo
   - `DomainValidationException` 400 `ProblemDetail`
   - Malformed JSON 400 `ProblemDetail` without echoing raw content (`AS-07`)
   - `ConsumerNotFoundException` 404 `about:blank`
   - `TradelineNotFoundException` 404 `about:blank` without owner leak
   - Malformed UUID path variable 404 `ProblemDetail` (`AS-03`)
   - Unhandled exception 500 `ProblemDetail` without internal detail leak
2. `src/test/java/com/example/creditprofile/consumer/repository/InMemoryConsumerRepositoryTests.java` (`TASK-004`, 4 tests)
   - `save` and `findById`, unknown `findById`, empty `findAll`, insertion-ordered `findAll` (`AS-02`)
3. `src/test/java/com/example/creditprofile/consumer/service/ConsumerServiceTests.java` (`TASK-006`, 7 tests)
   - `P1-FR-01`, `P1-FR-02`, `P1-FR-03`, `P1-FR-07`
   - Duplicate consumers allowed (`AS-01`), under-18 rejected on `dateOfBirth`, exact 18th birthday in UTC accepted (`AS-05`), `Clock` determinism (`NFR-008`), repository seam swap (`NFR-002`)
4. `src/test/java/com/example/creditprofile/consumer/web/ConsumerControllerWebMvcTests.java` (`TASK-007`, 11 tests)
   - `@WebMvcTest` for `POST /api/v1/consumers` (201 + `Location`, ignores client `id`/extra PII), `GET /api/v1/consumers/{id}` (200, 404, malformed UUID 404), `GET /api/v1/consumers` (200 list, empty `[]`), future/under-18 DOB 400, blank/over-50-char names 400, malformed JSON 400
5. `src/test/java/com/example/creditprofile/tradeline/repository/InMemoryTradelineRepositoryTests.java` (`TASK-008`, 3 tests)
   - Consumer-isolated `findByConsumerId` in insertion order, empty `findByConsumerId`, owner-enforced `findByConsumerIdAndId`
6. `src/test/java/com/example/creditprofile/tradeline/web/CreateTradelineRequestValidationTests.java` (`TASK-009`, 5 tests)
   - `CREDIT_CARD` `creditLimit` required & positive (`CR-003`), non-`CREDIT_CARD` optional/positive `creditLimit` (`AS-04`), `accountNumberLast4` rejects full account number (`NFR-003`), `balance` rejects negative & >2 decimals (`AS-09`), `creditorName` rejects blank & >100 chars
7. `src/test/java/com/example/creditprofile/tradeline/service/TradelineServiceTests.java` (`TASK-010`, 7 tests)
   - `P1-FR-04`, `P1-FR-05`, `P1-FR-06`, `P1-FR-07`
   - Unknown consumer 404 with zero saves (`AC-3`), `openedDate` UTC `Clock` boundary (`AS-05`), duplicate tradelines allowed (`AS-10`), consumer isolation (`AC-5`), wrong-consumer `getTradeline` 404 (`AC-6`), repository seam swap (`NFR-002`)
8. `src/test/java/com/example/creditprofile/tradeline/web/TradelineControllerWebMvcTests.java` (`TASK-011`, 12 tests)
   - `@WebMvcTest` for `POST /api/v1/consumers/{consumerId}/tradelines` (201 + `Location`, no `status` field `CR-007`, 404 unknown consumer, ignores client IDs/extra PII), `GET` list (200, empty `[]`, 404 unknown consumer), `GET` single (200, indistinguishable 404 for wrong consumer), negative `balance` 400, `CREDIT_CARD` missing/zero `creditLimit` normalized to `creditLimit` (`TP-AS-02`), full account number 400, >2 decimal `balance` 400

---

## Compile-Only Stubs Created (`src/main/java/com/example/creditprofile/...`)

Strictly minimal types, records, interfaces, exceptions, and `UnsupportedOperationException("Not implemented")` / empty stubs required for test compilation and Red-phase failure:

- `common/config/ClockConfig.java` (`@Configuration` exposing `Clock.systemUTC()`)
- `common/exception/ConsumerNotFoundException.java`
- `common/exception/TradelineNotFoundException.java`
- `common/exception/DomainValidationException.java`
- `common/web/GlobalExceptionHandler.java` (empty `@RestControllerAdvice` stub)
- `consumer/domain/Consumer.java` (record)
- `consumer/repository/ConsumerRepository.java` (interface)
- `consumer/repository/InMemoryConsumerRepository.java` (`@Repository` stub throwing `UnsupportedOperationException`)
- `consumer/web/CreateConsumerRequest.java` (record without validation annotations)
- `consumer/web/ConsumerResponse.java` (record)
- `consumer/service/ConsumerService.java` (`@Service` stub throwing `UnsupportedOperationException`)
- `consumer/web/ConsumerController.java` (`@RestController` stub throwing `UnsupportedOperationException`)
- `tradeline/domain/AccountType.java` (enum)
- `tradeline/domain/Tradeline.java` (record)
- `tradeline/repository/TradelineRepository.java` (interface)
- `tradeline/repository/InMemoryTradelineRepository.java` (`@Repository` stub throwing `UnsupportedOperationException`)
- `tradeline/web/CreateTradelineRequest.java` (record without validation annotations; `isCreditLimitValidForAccountType()` stub returning `true`)
- `tradeline/web/TradelineResponse.java` (record)
- `tradeline/service/TradelineService.java` (`@Service` stub throwing `UnsupportedOperationException`)
- `tradeline/web/TradelineController.java` (`@RestController` stub throwing `UnsupportedOperationException`)

---

## Scoped fix run (Attempt 2)

- **Command:** `mvn -B test`
- **Tests Before:** 57
- **New Tests:** 10 (67 total)
- **Red (Failures):** 5 (0 errors)
- **Green (Passed):** 62 (57 baseline/adjusted + 5 new, including item 9 integration test which passes against existing behavior as expected)
- **Skipped:** 0

### Red-Phase Failure Breakdown

1. `GlobalExceptionHandlerTests.NFR_001_NFR_005_unsupportedMethodReturns405ProblemDetail` — `Status expected:<405> but was:<500>` (catch-all `@ExceptionHandler(Exception.class)` intercepts `HttpRequestMethodNotSupportedException`).
2. `GlobalExceptionHandlerTests.NFR_001_NFR_005_unsupportedMediaTypeReturns415ProblemDetailWithoutEcho` — `Status expected:<415> but was:<500>` (catch-all intercepts `HttpMediaTypeNotSupportedException`).
3. `GlobalExceptionHandlerTests.NFR_001_NFR_005_unknownPathReturns404ProblemDetailWithoutEcho` — `Status expected:<404> but was:<500>` (catch-all intercepts `NoResourceFoundException`).
4. `ConsumerServiceTests.FR_009_FR_012_NFR_008_futureOrTodayDateOfBirthThrowsMustBePastDate` — expected `"must be a past date"` but threw `"consumer must be at least 18 years old"`.
5. `TradelineServiceTests.FR_010_FR_012_domainValidationRunsBeforeConsumerLookup` — expected `DomainValidationException` (`creditLimit`/`openedDate`) before consumer lookup, but threw `ConsumerNotFoundException`.

### Test Adjustments for Relocated Constraints

- `CreateTradelineRequestValidationTests.P1_FR_04_CR_003_creditLimitWhenProvidedMustBePositive`: removed the DTO-level `creditLimit == null` assertion (relocated to `TradelineServiceTests` per single-source-of-truth fix); kept `@DecimalMin` > 0 check for `0.00`.
- `TradelineControllerWebMvcTests`: split `creditLimit: null` (mocking `TradelineService` throwing `DomainValidationException`) from `creditLimit: 0.00` (DTO Bean Validation), and added `FR_010_EC_011_futureOpenedDateReturns400WithoutEcho`.
- `ConsumerControllerWebMvcTests.AC_2_FR_009_futureDateOfBirthReturns400WithoutValueEcho`: updated to mock `ConsumerService` throwing `DomainValidationException("dateOfBirth", "must be a past date")` instead of relying on DTO `@Past`.
- `TradelineOwnershipIntegrationTests.P1_FR_06_wrongConsumerAndUnknownTradelineReturnByteIdentical404Bodies`: added `@SpringBootTest` + `@AutoConfigureMockMvc` test using real services and in-memory repositories (already passes against existing behavior).

