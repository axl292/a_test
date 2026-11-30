# credit-profile-service

Spring Boot service for consumer credit profiles (consumers and tradelines), grown phase by phase into scoring, disputes, alerts and monitoring. It is the implementation target of the `Equifax/okf-test` knowledge bundle, which holds the requirements, API contracts and guardrails.

## Prerequisites

- JDK 17 (a full JDK, not only a JRE)
- Maven 3.8+ using the Equifax Nexus `efxmaven` mirror in `~/.m2/settings.xml`
- `git`, plus access to `Equifax/okf-test` for the guardrail check

## Installation

```bash
git clone https://github.com/axl292/a_test
cd a_test
git config core.hooksPath .githooks
```

## Usage

```bash
mvn -B spring-boot:run
```

The Actuator health endpoint is exposed under `/actuator`.

## API

Base path `/api/v1`, JSON only. Ids are server-generated UUIDs, dates are `YYYY-MM-DD`, timestamps are UTC ISO 8601. Data is held in memory in Phase 1 and is lost on restart. The contract is `contracts/credit-profile-api.md` in `Equifax/okf-test`.

| Method | Path | Success | Errors |
|---|---|---|---|
| POST | `/consumers` | `201` + `Location`, Consumer | `400` |
| GET | `/consumers` | `200`, array of Consumer | |
| GET | `/consumers/{consumerId}` | `200`, Consumer | `404` |
| POST | `/consumers/{consumerId}/tradelines` | `201` + `Location`, Tradeline | `400`, `404` |
| GET | `/consumers/{consumerId}/tradelines` | `200`, array of Tradeline | `404` |
| GET | `/consumers/{consumerId}/tradelines/{tradelineId}` | `200`, Tradeline | `404` |

Create a consumer (`firstName` and `lastName` 1 to 50 characters, `dateOfBirth` in the past and at least 18 years ago):

```bash
curl -i -X POST localhost:8080/api/v1/consumers -H 'Content-Type: application/json' \
  -d '{"firstName":"Ada","lastName":"Lovelace","dateOfBirth":"1985-12-10"}'
```

Create a tradeline (`accountType` is `CREDIT_CARD`, `MORTGAGE`, `AUTO_LOAN`, `STUDENT_LOAN` or `PERSONAL_LOAN`; `creditLimit` is required for `CREDIT_CARD`):

```bash
curl -i -X POST localhost:8080/api/v1/consumers/<consumerId>/tradelines -H 'Content-Type: application/json' \
  -d '{"creditorName":"Example Bank","accountType":"CREDIT_CARD","accountNumberLast4":"4821","balance":500.00,"creditLimit":1000.00,"openedDate":"2020-03-15"}'
```

### Errors

Errors use RFC 9457 `application/problem+json` with `type` `about:blank`. Validation failures return `400` with an `errors` array of `field` and `message` only; submitted values are never echoed.

```json
{
  "type": "about:blank",
  "title": "Bad Request",
  "status": 400,
  "detail": "Validation failed",
  "errors": [{ "field": "dateOfBirth", "message": "must be a past date" }]
}
```

- `400`: validation failure, or a malformed JSON body (`detail` is `Malformed request body`, no `errors`).
- `404`: unknown consumer or tradeline, a tradeline owned by another consumer, a malformed UUID in the path, or an unknown path.
- Other Spring MVC client errors (such as `405` Method Not Allowed and `415` Unsupported Media Type) return their respective status as RFC 9457 `ProblemDetail` with `type` `about:blank`.
- `500`: unexpected error, with a generic `detail`.

An OpenAPI document is not provided yet; it is planned for Phase 8.

## Testing

```bash
mvn -B verify
```

## OKF guardrails

Requirements and guardrails come from `Equifax/okf-test`. Check this repository against them with:

```bash
scripts/okf-guardrail-check.sh
```

The same check runs in the `pre-commit` hook and in the `OKF Guardrails` GitHub Actions workflow. See [okf-guardrails.md](.principles/okf-guardrails.md).

## Contributing

Read [AGENTS.md](AGENTS.md) and the guides in [.principles/](.principles/principles.md). Reference the requirement ids (for example `P1-FR-01`) in every pull request.
