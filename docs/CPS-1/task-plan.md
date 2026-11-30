---
type: Reference
title: "Task Plan — CPS-1 Phase 1 (Consumers and Tradelines)"
description: "OKF Reference concept summarizing the Phase 1 implementation task plan, dependency order, pom.xml dependency check, requirement traceability table, bypass flags, and ASSUMED items, linking to task-plan.yaml."
generated: { by: task-planner, at: 2026-11-30T19:53:42Z }
status: draft
sources:
  - { title: "RTM — CPS-1 Phase 1", path: "rtm.md" }
  - { title: "System Architecture — CPS-1 Phase 1", path: "architecture.md" }
  - { title: "Architecture Contracts — CPS-1 Phase 1", path: "contracts.md" }
  - { title: "Test Cases & Coverage Matrix — CPS-1 Phase 1", path: "test-cases.md" }
  - { title: "Gherkin Scenarios — CPS-1 Phase 1", path: "test-cases.feature" }
  - { title: "Maven POM", path: "../../pom.xml" }
---

# Task Plan — CPS-1 Phase 1

Machine-readable task plan: [task-plan.yaml](task-plan.yaml) (12 atomic tasks, estimated in **hours**, total ~21h, `tdd_refactor_required: true`).

## 1. Dependency Check (`pom.xml`)

Inspected `pom.xml` (no builds or dependency fetches executed):

* **Java**: `17`
* **Spring Boot Parent**: `4.2.0`
* **Required Starters Already Present**:
  * `org.springframework.boot:spring-boot-starter-webmvc`
  * `org.springframework.boot:spring-boot-starter-validation`
  * `org.springframework.boot:spring-boot-starter-actuator`
  * `org.springframework.boot:spring-boot-starter-webmvc-test` (`test`)
  * `org.springframework.boot:spring-boot-starter-validation-test` (`test`)
* **Result**: All required dependencies are already declared; **no `pom.xml` additions or user confirmation for dependency fetches are needed**.

## 2. Dependency Order & Task Summary

1. **Setup**: `TASK-001` (1h, low risk) — verify `pom.xml` and baseline state.
2. **Shared Foundation**:
   * `TASK-002` (1h, low risk, parallelizable) — `ClockConfig` (`Clock.systemUTC()`), `ConsumerNotFoundException`, `TradelineNotFoundException`, `DomainValidationException`.
   * `TASK-003` (2h, medium risk, `test_first: true`) — `GlobalExceptionHandler` (`@RestControllerAdvice`, RFC 9457 `ProblemDetail`, `errors[{field, message}]`, no PII/value echo, `about:blank` for 400/404/500, malformed UUID -> 404).
3. **Consumer Feature**:
   * `TASK-004` (1.5h, low risk, `test_first: true`) — `Consumer` record, `ConsumerRepository` interface (Phase 3 seam), `InMemoryConsumerRepository`.
   * `TASK-005` (1h, low risk) — `CreateConsumerRequest` & `ConsumerResponse` DTO records.
   * `TASK-006` (2h, medium risk, `test_first: true`) — `ConsumerService` + `ConsumerServiceTest` (`Clock`-deterministic 18+ age rule, zero-PII logging).
   * `TASK-007` (2.5h, medium risk, `test_first: true`) — `ConsumerController` + `ConsumerControllerWebMvcTest` (`@WebMvcTest`).
4. **Tradeline Feature**:
   * `TASK-008` (1.5h, low risk, `test_first: true`) — `AccountType` enum, `Tradeline` record (no `status` in Phase 1), `TradelineRepository` interface (Phase 3 seam), `InMemoryTradelineRepository`.
   * `TASK-009` (1.5h, medium risk, `test_first: true`) — `CreateTradelineRequest` & `TradelineResponse` DTO records (including `CREDIT_CARD` `creditLimit` `@AssertTrue` rule, `\\d{4}`, `@Digits(integer=15, fraction=2)`).
   * `TASK-010` (2.5h, medium risk, `test_first: true`) — `TradelineService` + `TradelineServiceTest` (consumer existence check before save, consumer isolation, `Clock`-deterministic `openedDate`).
   * `TASK-011` (3h, medium risk, `test_first: true`) — `TradelineController` + `TradelineControllerWebMvcTest` (`@WebMvcTest`).
5. **Final Verification**:
   * `TASK-012` (1h, low risk) — `mvn -B verify`, `scripts/okf-guardrail-check.sh`, and `P1-FR-01`..`P1-FR-07` test traceability check.

## 3. Traceability Table (`Requirement ID -> Task IDs`)

Every `P1-FR-xx` and RTM requirement is mapped with zero unmapped requirements:

| Requirement ID | Task IDs |
|---|---|
| `P1-FR-01` | `TASK-004`, `TASK-005`, `TASK-006`, `TASK-007`, `TASK-012` |
| `P1-FR-02` | `TASK-004`, `TASK-006`, `TASK-007`, `TASK-012` |
| `P1-FR-03` | `TASK-004`, `TASK-006`, `TASK-007`, `TASK-012` |
| `P1-FR-04` | `TASK-008`, `TASK-009`, `TASK-010`, `TASK-011`, `TASK-012` |
| `P1-FR-05` | `TASK-008`, `TASK-010`, `TASK-011`, `TASK-012` |
| `P1-FR-06` | `TASK-008`, `TASK-010`, `TASK-011`, `TASK-012` |
| `P1-FR-07` | `TASK-005`, `TASK-006`, `TASK-007`, `TASK-009`, `TASK-010`, `TASK-011`, `TASK-012` |
| `FR-001`..`FR-003` | `TASK-002`, `TASK-004`, `TASK-005`, `TASK-006`, `TASK-007` |
| `FR-004`..`FR-006` | `TASK-002`, `TASK-008`, `TASK-009`, `TASK-010`, `TASK-011` |
| `FR-007`..`FR-013` | `TASK-002`, `TASK-003`, `TASK-004`..`TASK-011` |
| `NFR-001`..`NFR-012` | `TASK-001`..`TASK-012` |
| `CR-001`..`CR-007` | `TASK-001`, `TASK-005`, `TASK-007`, `TASK-008`..`TASK-012` |
| `EC-001`..`EC-016` | `TASK-003`..`TASK-011` |
| `AS-01`..`AS-10` | `TASK-003`..`TASK-011` |

## 4. Bypass Flags

* `no-database-schema`: Phase 1 uses in-memory repositories behind `ConsumerRepository` and `TradelineRepository` interfaces (`NFR-002`, `CR-001`); JPA/Flyway belong to Phase 3.
* `no-security-auth`: Phase 1 has no authentication/authorization (`CR-001`); PII minimization and non-echoing error handling are enforced (`NFR-003`..`NFR-005`).
* `no-frontend`: CPS-1 is a REST API service only.

## 5. Assumed Items

* `TP-AS-01` `[ASSUMED]`: Standardize the service-layer validation exception name as `DomainValidationException` in `com.example.creditprofile.common.exception` (reconciling `ConsumerValidationException` in `contracts.md` §3 with `DomainValidationException` in `contracts.md` §5).
* `TP-AS-02` `[ASSUMED]`: `GlobalExceptionHandler` normalizes the `@AssertTrue` method property `creditLimitValidForAccountType` to `creditLimit` in `ProblemDetail.errors[]` (as specified in `contracts.md` §2).
* `TP-AS-03` `[ASSUMED]`: Task estimates use hours (`1h`–`3h`) rather than story points; all tasks are atomic and require no `XL` splitting.
