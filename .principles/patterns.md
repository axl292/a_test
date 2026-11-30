# Patterns

## Project Structure

```
src/main/java/com/example/creditprofile/
  CreditProfileApplication.java      # Spring Boot entry point
src/test/java/com/example/creditprofile/
  CreditProfileApplicationTests.java # Context-load test
```

The repository currently holds only the skeleton. The target layout comes from `okf-test` (`guardrails/technology-stack.md`):

```
com.example.creditprofile.consumer    # one package per feature: consumer, tradeline, scoring, dispute, alert
  web/        controllers and request/response DTO records
  service/    business rules
  repository/ repository interfaces and implementations
```

## Code Patterns

No code patterns are established yet. Planned patterns, from the OKF guardrails:

- DTO records for requests and responses, never persistence entities.
- Constructor injection with `final` fields.
- Repository interface first (in-memory in Phase 1), so storage can be swapped in Phase 3.
- One `@RestControllerAdvice` mapping exceptions to RFC 9457 problem details.
- Inject a `Clock` wherever the current time is needed.

## Architectural Layering

| Layer | May depend on |
|-------|---------------|
| `web` | `service` |
| `service` | `repository` |
| `repository` | nothing in this service |

Controllers never import repositories; `scripts/okf-guardrail-check.sh` enforces this.

## When to Create New Patterns

Introduce a pattern only when a requirement in `okf-test` needs it and at least two places will use it. Record it here with a file reference.
