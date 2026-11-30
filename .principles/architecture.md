# Architecture

## Overview

`credit-profile-service` is a single-module Spring Boot 4.2 web application. Today it contains only the application entry point; the target design is defined by `okf-test` (`service/`, `guardrails/technology-stack.md`).

## Entry Points

| Type | Entry point | Location |
|------|-------------|----------|
| Application | `CreditProfileApplication.main` | `src/main/java/com/example/creditprofile/CreditProfileApplication.java` |
| HTTP (operational) | `/actuator` | Spring Boot Actuator |
| HTTP (business API) | `/api/v1/**` | Not implemented yet; see `api-contracts.md` |

## Module Structure

```
com.example.creditprofile
  CreditProfileApplication
  (planned) consumer, tradeline, scoring, dispute, alert
```

## Module Dependencies

No internal module dependencies exist yet. Planned rule: `web` to `service` to `repository`.

## Key Data Flows

None implemented yet. The first flow (Phase 1) is: HTTP request, controller validates the DTO, service applies rules, repository stores, controller returns `201` with `Location`.

## Key Abstractions

Planned: repository interfaces per feature, DTO records, a problem-detail exception handler, an injected `Clock`.

## Extension Points

New features are added as feature packages under `com.example.creditprofile`, following the phase order in `okf-test` `requirements/roadmap.md`.
