# Changelog

All notable changes to this project are documented in this file.

## [Unreleased]

### Added

- Consumer endpoints: create, list and get by id under `/api/v1/consumers` (P1-FR-01, P1-FR-02, P1-FR-03).
- Tradeline endpoints: create, list and get by id under `/api/v1/consumers/{consumerId}/tradelines` (P1-FR-04, P1-FR-05, P1-FR-06).
- RFC 9457 `application/problem+json` error responses for validation failures (`400`), unknown resources (`404`) and unexpected errors (`500`).
- In-memory, insertion-ordered consumer and tradeline stores (Phase 1).
- README API and error documentation.

### Fixed

- `GlobalExceptionHandler` now extends `ResponseEntityExceptionHandler` so Spring MVC client errors (`405`, `415`, unknown path `404`) return RFC 9457 `ProblemDetail` (`type: about:blank`) instead of `500`.
- `creditLimit` (for `CREDIT_CARD`) and `openedDate` rules are now enforced only in `TradelineService` via the injected `Clock`, before the consumer lookup.
- Consumer `dateOfBirth` past-date validation moved from `CreateConsumerRequest` to `ConsumerService` via the injected `Clock`.
