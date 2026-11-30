# Business Features

Capabilities come from `okf-test` `requirements/`. No feature is implemented yet; the implementing module column names the planned package under `com.example.creditprofile`.

## Feature list

| Feature | Description | Phase |
|---------|-------------|-------|
| Consumer and tradeline management | Create and list consumers and their tradelines | 1 |
| Status, utilization and score | Tradeline status rules and a deterministic score | 2 |
| Persistence | Relational storage with migrations | 3 |
| Disputes | Dispute state machine, 30-day SLA, audit trail | 4 |
| Security and compliance | Authentication, roles, PII masking, rate limiting | 5 |
| Alerts and events | Domain events and alert rules | 6 |
| Scale and resilience | Pagination, caching, idempotency, resilient calls | 7 |
| Delivery and operations | OpenAPI, container image, CI, observability | 8 |

## Per-feature mapping

| Feature | Entry points | Planned module |
|---------|--------------|----------------|
| Consumer and tradeline management | `POST/GET /api/v1/consumers`, `/api/v1/consumers/{id}/tradelines` | `consumer`, `tradeline` |
| Status, utilization and score | `PATCH .../status`, `GET .../score` | `tradeline`, `scoring` |
| Disputes | `/api/v1/consumers/{id}/tradelines/{tid}/disputes` | `dispute` |
| Alerts and events | `GET /api/v1/consumers/{id}/alerts` | `alert` |

## Feature-to-module summary

| Module | Features |
|--------|----------|
| `consumer` | Consumer and tradeline management |
| `tradeline` | Consumer and tradeline management, status |
| `scoring` | Utilization and score |
| `dispute` | Disputes |
| `alert` | Alerts and events |
