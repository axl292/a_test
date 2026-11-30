---
type: System Architecture
title: "System Architecture — CPS-1 Phase 1 (Consumers and Tradelines)"
description: "C4 context and component diagrams, AC sequence diagrams, PII/repository-seam data-flow diagram, and blast-radius analysis for CPS-1."
generated: { by: system-architect, at: 2026-11-30T18:38:00Z }
status: draft
sources:
  - { title: "RTM — CPS-1 Phase 1", path: "rtm.md" }
  - { title: "Credit Profile API (v1)", path: "../../okf-test/contracts/credit-profile-api.md" }
  - { title: "Consumer", path: "../../okf-test/domain/consumer.md" }
  - { title: "Tradeline", path: "../../okf-test/domain/tradeline.md" }
  - { title: "Phase 1 - Seed", path: "../../okf-test/requirements/phase-1-seed.md" }
  - { title: "Phase 3 - Persistence", path: "../../okf-test/requirements/phase-3-persistence.md" }
  - { title: "API Design", path: "../../okf-test/guardrails/api-design.md" }
  - { title: "Security and PII", path: "../../okf-test/guardrails/security-and-pii.md" }
  - { title: "Technology Stack", path: "../../okf-test/guardrails/technology-stack.md" }
  - { title: "Coding Standards", path: "../../okf-test/guardrails/coding-standards.md" }
  - { title: "a_test Architecture", path: "../../.principles/architecture.md" }
---

# System Architecture — CPS-1 Phase 1

This architecture package defines the Phase 1 design for `credit-profile-service` (`com.example.creditprofile`), a single-module Java 17 / Spring Boot 4.2 REST service. It traces directly to [the CPS-1 RTM](rtm.md) and the `okf-test` source-of-truth bundle.

## 1. Architectural Decisions & Assumptions

* **Feature-first layering (`web -> service -> repository`)**: Packages are organized by domain feature (`consumer`, `tradeline`) under `com.example.creditprofile`, each split into `web`, `service`, `domain`, and `repository` sub-packages. Controllers never touch repositories directly; constructor injection is used everywhere.
* **Repository interface seam**: `ConsumerRepository` and `TradelineRepository` are plain Java interfaces in `*.repository` backed by `InMemoryConsumerRepository` and `InMemoryTradelineRepository` in Phase 1. Phase 3 replaces/swaps the implementations with Spring Data JPA + Flyway + PostgreSQL without modifying `web` or `service`.
* **Centralized RFC 9457 error handling**: One `@RestControllerAdvice` maps validation failures (`400`) and domain not-found exceptions (`404`) to `application/problem+json` (`ProblemDetail`) without echoing submitted values.
* **Deterministic time**: An injected `java.time.Clock` bean provides current date/time for age validation (18+ years), `openedDate` checks, and `createdAt` UTC timestamps.
* **`[ASSUMED]` Shared error/config package placement**: `GlobalExceptionHandler` (`@RestControllerAdvice`), domain exceptions (`ConsumerNotFoundException`, `TradelineNotFoundException`), and `ClockConfig` are placed in a shared `common` (or `shared`) package under `com.example.creditprofile` (`[ASSUMED]` — exact sub-package name not prescribed by the bundle).
* **`[ASSUMED]` Thread-safe in-memory storage**: `InMemoryConsumerRepository` and `InMemoryTradelineRepository` use `ConcurrentHashMap` / synchronized insertion-ordered structures to support concurrent requests safely (`[ASSUMED]` — aligns with `AS-02` insertion ordering).

---

## 2. Blast Radius

The repository currently contains only `CreditProfileApplication.java`, `CreditProfileApplicationTests.java`, and `pom.xml` (with `spring-boot-starter-webmvc`, `spring-boot-starter-validation`, `spring-boot-starter-actuator`). No production feature code exists yet.

### Trust Boundaries & Data Classifications

| Boundary / Asset | Classification | Controls |
|---|---|---|
| HTTP Ingress (`/api/v1/**`) | Untrusted external input | Jakarta Bean Validation on DTO records; no auth in Phase 1 (`CR-001`) |
| `Consumer` (`firstName`, `lastName`, `dateOfBirth`) | **PII** (`NFR-004`, `SEC`) | Never logged (IDs only); never echoed in `ProblemDetail` errors |
| `Tradeline.accountNumberLast4` | **Restricted / Account Identifier** (`NFR-003`) | Strictly 4 digits (`^\d{4}$`); full account number rejected and never stored |
| Error Egress (`@RestControllerAdvice`) | Untrusted-facing RFC 9457 JSON | Field name + message only in `errors[]`; submitted values never echoed (`NFR-005`) |
| Repository Seam (`*.repository`) | Internal persistence boundary | In-memory in Phase 1; Phase 3 swaps to PostgreSQL/JPA behind same interfaces |

### Blast Radius Table

| Layer | File(s) / Module(s) | Change Type | Risk | Phase 3 Impact |
|---|---|---|---|---|
| Bootstrap | `src/main/java/com/example/creditprofile/CreditProfileApplication.java` | UNCHANGED | Low | Unchanged |
| Build / Dependencies | `pom.xml` | UNCHANGED | Low | Phase 3 adds `spring-boot-starter-data-jpa`, `flyway-core`, PostgreSQL/H2 drivers |
| Config `[ASSUMED]` | `com.example.creditprofile.common.config.ClockConfig` | NEW | Low | Unchanged |
| Error Handling (Web) | `com.example.creditprofile.common.web.GlobalExceptionHandler` (`@RestControllerAdvice`) `[ASSUMED]` | NEW | Medium | Unchanged (same `ProblemDetail` mapping) |
| Exceptions (Domain/Service) | `ConsumerNotFoundException`, `TradelineNotFoundException` | NEW | Low | Unchanged |
| Consumer Web | `consumer.web.ConsumerController`, `CreateConsumerRequest`, `ConsumerResponse` | NEW | Low | Unchanged (`P3-FR-05`: API contract unchanged) |
| Consumer Service | `consumer.service.ConsumerService` | NEW | Medium | Unchanged (depends only on `ConsumerRepository` interface) |
| Consumer Domain | `consumer.domain.Consumer` | NEW | Low | Phase 3 decides JPA entity vs domain record mapping (`ADR`) |
| Consumer Repository | `consumer.repository.ConsumerRepository` (interface), `InMemoryConsumerRepository` | NEW | Low | Interface unchanged; `InMemoryConsumerRepository` retired/replaced by JPA adapter |
| Tradeline Web | `tradeline.web.TradelineController`, `CreateTradelineRequest`, `TradelineResponse` | NEW | Low | Unchanged (`P3-FR-05`: API contract unchanged) |
| Tradeline Service | `tradeline.service.TradelineService` | NEW | Medium | Unchanged (depends on `TradelineRepository` & `ConsumerRepository` interfaces) |
| Tradeline Domain | `tradeline.domain.Tradeline`, `AccountType` | NEW | Low | Phase 3 adds FK relationship to Consumer in JPA entity/Flyway |
| Tradeline Repository | `tradeline.repository.TradelineRepository` (interface), `InMemoryTradelineRepository` | NEW | Low | Interface unchanged; `InMemoryTradelineRepository` retired/replaced by JPA adapter |
| Tests | `CreditProfileApplicationTests.java` (UNCHANGED); new unit & `@WebMvcTest` suites | NEW / UNCHANGED | Low | Existing tests must pass unchanged (`P3-FR-05`); Phase 3 adds Testcontainers |

---

## 3. C4 Context Diagram

```mermaid
graph TD
  Analyst["Consumer-Data Analyst<br/>[Person]<br/>Creates consumers, adds tradelines,<br/>queries profiles via REST"]
  CPS["Credit Profile Service<br/>[Software System: Java 17 / Spring Boot 4.2]<br/>Exposes /api/v1 REST API with Bean Validation<br/>and RFC 9457 ProblemDetail errors"]
  MemStore[("In-Memory Store<br/>[Container: JVM Heap]<br/>Phase 1 storage behind repository interfaces;<br/>Phase 3 swaps to PostgreSQL + Flyway")]

  Analyst -->|"HTTPS / JSON<br/>(/api/v1/consumers/**)"| CPS
  CPS -->|"Reads & writes<br/>(via Repository Seam)"| MemStore
```

---

## 4. C4 Container & Component Diagram

All Phase 1 components reside inside the single-module Spring Boot 4.2 application (`com.example.creditprofile`). Arrows enforce `web -> service -> repository`; controllers never call repositories.

```mermaid
graph TD
  Client["REST Client<br/>(Consumer-Data Analyst)"]

  subgraph App["Credit Profile Service [Spring Boot 4.2 / Java 17]"]
    Boot["CreditProfileApplication<br/>[UNCHANGED]"]
    Clock["ClockConfig (java.time.Clock)<br/>[NEW] [ASSUMED]"]
    Advice["GlobalExceptionHandler (@RestControllerAdvice)<br/>[NEW] [ASSUMED]<br/>RFC 9457 ProblemDetail, no PII echo"]

    subgraph ConsumerPkg["consumer feature package"]
      CWeb["consumer.web<br/>ConsumerController, CreateConsumerRequest, ConsumerResponse<br/>[NEW]"]
      CSvc["consumer.service<br/>ConsumerService<br/>[NEW]"]
      CDom["consumer.domain<br/>Consumer (record)<br/>[NEW]"]
      CRepoIf["consumer.repository<br/>ConsumerRepository (interface)<br/>[NEW]"]
      CRepoImpl["consumer.repository<br/>InMemoryConsumerRepository<br/>[NEW]"]
    end

    subgraph TradelinePkg["tradeline feature package"]
      TWeb["tradeline.web<br/>TradelineController, CreateTradelineRequest, TradelineResponse<br/>[NEW]"]
      TSvc["tradeline.service<br/>TradelineService<br/>[NEW]"]
      TDom["tradeline.domain<br/>Tradeline (record), AccountType (enum)<br/>[NEW]"]
      TRepoIf["tradeline.repository<br/>TradelineRepository (interface)<br/>[NEW]"]
      TRepoImpl["tradeline.repository<br/>InMemoryTradelineRepository<br/>[NEW]"]
    end
  end

  Client -->|"POST/GET /api/v1/consumers"| CWeb
  Client -->|"POST/GET /api/v1/consumers/{id}/tradelines"| TWeb

  CWeb --> CSvc
  CWeb -.->|"Validation / NotFound"| Advice
  CSvc --> CRepoIf
  CSvc --> CDom
  CSvc --> Clock
  CRepoImpl -.->|"implements"| CRepoIf

  TWeb --> TSvc
  TWeb -.->|"Validation / NotFound"| Advice
  TSvc --> TRepoIf
  TSvc --> CRepoIf
  TSvc --> TDom
  TSvc --> Clock
  TRepoImpl -.->|"implements"| TRepoIf
```

---

## 5. Sequence Diagrams

### AC-to-Sequence Diagram Mapping

| AC | Flow | Diagram |
|---|---|---|
| AC-1 | Valid `POST /api/v1/consumers` -> `201` + `Location` | Sequence 1 (Happy Path) |
| AC-2 | Future `dateOfBirth` on `POST /api/v1/consumers` -> `400` `ProblemDetail` | Sequence 1 (Error Path) |
| AC-3 | Unknown `consumerId` on `POST /api/v1/consumers/{consumerId}/tradelines` -> `404`, nothing stored | Sequence 2 (Error Path 404) |
| AC-4 | Negative `balance` on `POST /api/v1/consumers/{consumerId}/tradelines` -> `400` `ProblemDetail` | Sequence 2 (Error Path 400) |
| AC-5 | `GET /api/v1/consumers/{consumerId}/tradelines` returns only that consumer's tradelines | Sequence 3 (List Path) |
| AC-6 | `GET /api/v1/consumers/{consumerId}/tradelines/{tradelineId}` under wrong consumer -> `404` | Sequence 3 (Wrong Consumer 404) |

*(Note: `FR-002` `GET /api/v1/consumers/{consumerId}` and `FR-003` `GET /api/v1/consumers` have no dedicated ACs in SEED (`OI-9`); they follow the standard `ConsumerController -> ConsumerService -> ConsumerRepository` path.)*

### Sequence 1 — POST Consumer (AC-1 Happy Path & AC-2 Validation Error)

```mermaid
sequenceDiagram
  autonumber
  actor Client as Consumer-Data Analyst
  participant Ctrl as ConsumerController
  participant Advice as GlobalExceptionHandler
  participant Svc as ConsumerService
  participant Clk as Clock
  participant Repo as ConsumerRepository

  Client->>Ctrl: POST /api/v1/consumers (CreateConsumerRequest)

  alt AC-2: Invalid input (e.g. future dateOfBirth or age < 18)
    Ctrl-->>Advice: MethodArgumentNotValidException / validation error
    Advice-->>Client: 400 application/problem+json (errors: [{field: "dateOfBirth", message: "..."}], no value echoed)
  else AC-1: Valid input
    Ctrl->>Svc: createConsumer(request)
    Svc->>Clk: instant() / today(UTC)
    Svc->>Svc: Verify age >= 18; generate UUID id & createdAt
    Svc->>Repo: save(Consumer)
    Repo-->>Svc: saved Consumer
    Svc-->>Ctrl: ConsumerResponse
    Ctrl-->>Client: 201 Created, Location: /api/v1/consumers/{id}, body: Consumer
  end
```

### Sequence 2 — POST Tradeline (201 Happy Path, AC-3 404 Unknown Consumer, AC-4 400 Validation Error)

```mermaid
sequenceDiagram
  autonumber
  actor Client as Consumer-Data Analyst
  participant Ctrl as TradelineController
  participant Advice as GlobalExceptionHandler
  participant Svc as TradelineService
  participant CRepo as ConsumerRepository
  participant TRepo as TradelineRepository

  Client->>Ctrl: POST /api/v1/consumers/{consumerId}/tradelines (CreateTradelineRequest)

  alt AC-4: Invalid body (e.g. negative balance, bad last4, CREDIT_CARD missing creditLimit)
    Ctrl-->>Advice: MethodArgumentNotValidException / validation error
    Advice-->>Client: 400 application/problem+json (errors: [{field, message}], no value echoed)
  else Valid DTO
    Ctrl->>Svc: createTradeline(consumerId, request)
    Svc->>CRepo: findById(consumerId)
    alt AC-3: Consumer does not exist
      CRepo-->>Svc: Optional.empty()
      Note over Svc,TRepo: TradelineRepository.save() is NEVER called; nothing is stored
      Svc-->>Advice: throw ConsumerNotFoundException(consumerId)
      Advice-->>Client: 404 application/problem+json
    else Consumer exists
      CRepo-->>Svc: Optional.of(Consumer)
      Svc->>Svc: Generate UUID id, createdAt (Clock), bind consumerId from path
      Svc->>TRepo: save(Tradeline)
      TRepo-->>Svc: saved Tradeline
      Svc-->>Ctrl: TradelineResponse
      Ctrl-->>Client: 201 Created, Location: /api/v1/consumers/{consumerId}/tradelines/{tradelineId}, body: Tradeline
    end
  end
```

### Sequence 3 — GET Tradelines & GET Tradeline Under Wrong Consumer (AC-5 & AC-6)

```mermaid
sequenceDiagram
  autonumber
  actor Client as Consumer-Data Analyst
  participant Ctrl as TradelineController
  participant Advice as GlobalExceptionHandler
  participant Svc as TradelineService
  participant CRepo as ConsumerRepository
  participant TRepo as TradelineRepository

  rect rgb(240, 248, 255)
    Note over Client,TRepo: AC-5: List Tradelines for Consumer
    Client->>Ctrl: GET /api/v1/consumers/{consumerId}/tradelines
    Ctrl->>Svc: listTradelines(consumerId)
    Svc->>CRepo: findById(consumerId)
    alt Unknown consumer
      CRepo-->>Svc: Optional.empty()
      Svc-->>Advice: throw ConsumerNotFoundException(consumerId)
      Advice-->>Client: 404 application/problem+json
    else Consumer exists
      CRepo-->>Svc: Optional.of(Consumer)
      Svc->>TRepo: findByConsumerId(consumerId)
      TRepo-->>Svc: List<Tradeline> (scoped to consumerId only)
      Svc-->>Ctrl: List<TradelineResponse>
      Ctrl-->>Client: 200 OK (JSON array)
    end
  end

  rect rgb(255, 245, 245)
    Note over Client,TRepo: AC-6: GET Tradeline under Wrong Consumer (Consumer B requests Consumer A's tradelineId)
    Client->>Ctrl: GET /api/v1/consumers/{consumerB}/tradelines/{tradelineA}
    Ctrl->>Svc: getTradeline(consumerB, tradelineA)
    Svc->>TRepo: findByConsumerIdAndId(consumerB, tradelineA)
    TRepo-->>Svc: Optional.empty()
    Svc-->>Advice: throw TradelineNotFoundException(consumerB, tradelineA)
    Advice-->>Client: 404 application/problem+json (identical shape to not-found; existence not revealed)
  end
```

---

## 6. Data Flow Diagram

Shows trust boundaries, PII handling (`firstName`, `lastName`, `dateOfBirth`, `accountNumberLast4`), zero PII logging/echoing, RFC 9457 error flow, and the repository interface seam for Phase 3 JPA replacement.

```mermaid
flowchart LR
  subgraph Untrusted["Trust Boundary: External Client"]
    Analyst["Consumer-Data Analyst<br/>(JSON over HTTP)"]
  end

  subgraph WebLayer["Trust Boundary: Web Layer (DTOs & Validation)"]
    Controllers["ConsumerController / TradelineController<br/>DTO Records + Jakarta Bean Validation<br/>(rejects full acct#, future DOB, negative balance)"]
    Advice["GlobalExceptionHandler (@RestControllerAdvice)<br/>RFC 9457 ProblemDetail<br/>Never echoes submitted PII values"]
  end

  subgraph ServiceLayer["Application Core (Service & Domain)"]
    Services["ConsumerService / TradelineService<br/>Business rules (18+ via Clock, CREDIT_CARD limit)<br/>Server UUID & UTC createdAt<br/>Logs IDs only — never PII"]
  end

  subgraph RepoSeam["Repository Interface Seam"]
    Interfaces["ConsumerRepository / TradelineRepository<br/>(Java Interfaces)"]
    InMem["Phase 1: InMemoryConsumerRepository /<br/>InMemoryTradelineRepository<br/>Stores accountNumberLast4 only; no SSN"]
    Phase3["Phase 3 (Future): Spring Data JPA +<br/>Flyway + PostgreSQL<br/>(swaps behind interfaces; web/service untouched)"]
  end

  Analyst -->|"CreateConsumerRequest / CreateTradelineRequest<br/>(PII: names, DOB, accountNumberLast4)"| Controllers
  Controllers -->|"Validated DTOs"| Services
  Controllers -.->|"Validation failure"| Advice
  Services -.->|"ConsumerNotFound / TradelineNotFound"| Advice
  Advice -->|"400 / 404 application/problem+json<br/>(field + message only)"| Analyst
  Services -->|"Domain records<br/>(IDs, PII, accountNumberLast4 only)"| Interfaces
  Interfaces -->|"Phase 1 active"| InMem
  Interfaces -.->|"Phase 3 swap"| Phase3
  Services -->|"ConsumerResponse / TradelineResponse"| Controllers
  Controllers -->|"200 / 201 JSON + Location"| Analyst
```
