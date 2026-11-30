# API Contracts

The authoritative contract is `okf-test` `contracts/credit-profile-api.md`. **No contract is implemented in this repository yet**, so there are no code or test references, and the examples below are copied from the OKF contract, not from running code.

## Contract Inventory

| Contract | Type | Owner module | Consumers | Stability |
|----------|------|--------------|-----------|-----------|
| Credit Profile API v1, Phase 1 | REST | `consumer`, `tradeline` (planned) | Analyst tools | Stable in `okf-test`, not implemented |

## Interface Specifications

| Method | Path | Success | Errors |
|--------|------|---------|--------|
| POST | `/api/v1/consumers` | `201` + `Location` | `400` |
| GET | `/api/v1/consumers` | `200` | |
| GET | `/api/v1/consumers/{consumerId}` | `200` | `404` |
| POST | `/api/v1/consumers/{consumerId}/tradelines` | `201` + `Location` | `400`, `404` |
| GET | `/api/v1/consumers/{consumerId}/tradelines` | `200` | `404` |
| GET | `/api/v1/consumers/{consumerId}/tradelines/{tradelineId}` | `200` | `404` |

- Error shape: RFC 9457 `application/problem+json` with an `errors` array of `field` and `message`.
- Ids are server-generated UUIDs. Side effects: none beyond storing the resource.
- Retry and idempotency: not defined until Phase 7 (`Idempotency-Key`).
- Field constraints are in `okf-test` `contracts/credit-profile-api.md`.

## I/O Examples

Create consumer, request:

```json
{ "firstName": "Ada", "lastName": "Lovelace", "dateOfBirth": "1985-12-10" }
```

Validation error, response `400`:

```json
{
  "type": "about:blank",
  "title": "Bad Request",
  "status": 400,
  "detail": "Validation failed",
  "errors": [ { "field": "dateOfBirth", "message": "must be a past date" } ]
}
```

Dependency failure examples are not applicable until the Phase 7 bureau client exists.

## Contract Testing

Missing test coverage: no contract tests exist yet. Phase 8 requires a contract test that fails when the generated OpenAPI drifts from `okf-test`.

## Change Management

- Non-breaking: new optional fields, new endpoints.
- Breaking: removing or renaming fields, changing status codes, tightening validation.
- Any change is made in `okf-test` first, logged in its `log.md`, then implemented here.
