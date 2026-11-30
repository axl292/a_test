# Security

Source of truth: `okf-test` `guardrails/security-and-pii.md`. Checked by `scripts/okf-guardrail-check.sh`.

## Input Validation

- Validate every request body with Jakarta Bean Validation on the DTO record (`@NotBlank`, `@Size`, `@Past`, `@PositiveOrZero`, `@Pattern`).
- Annotate controller parameters with `@Valid`.
- Never build queries by string concatenation; use Spring Data repositories or parameterized queries when persistence arrives in Phase 3.
- Validation errors list field names and messages only; never echo submitted values.

## Secrets Management

- No secrets, tokens or credentials in source, properties files or test fixtures.
- Read secrets from environment variables or the platform secret store.
- Keep `target/`, `.okf-cache/` and local IDE state out of git (see `.gitignore`).

## Personal Data (PII)

- PII is first name, last name, date of birth and any account number.
- Never log PII values; log ids only.
- Store only the last four digits of an account number.
- Do not store government identifiers until the Phase 5 security work is delivered and reviewed.

## Execution Safety

- No `Runtime.exec` or `ProcessBuilder` with request-derived input.
- Never disable TLS verification (no trust-all managers, no hostname-verifier bypass).

## Web Security

- All `/api/**` endpoints require authentication from Phase 5; `/actuator/health` stays public.
- Rate limiting returns `429` with `Retry-After` (Phase 5).
- New dependencies must have no known critical or high vulnerability.
