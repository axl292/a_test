# Documentation

## Docstring Conventions

No Javadoc exists yet. Use the Java default: Javadoc on public types and methods whose behavior is not obvious from the name.

```java
/**
 * Computes the credit utilization percentage for a consumer.
 *
 * @return the percentage rounded to one decimal, or null when there is no credit limit
 */
```

## Comment Guidelines

- Comment only what the code cannot say: a non-obvious rule, a constraint, a reason.
- Reference the requirement id (for example `P2-FR-04`) next to a rule that implements it.
- Do not leave commented-out code.

## README Conventions

- `README.md` keeps prerequisites, installation, usage, testing and the OKF guardrail check current.
- When behavior or the API changes, update `okf-test` first, then this repository's docs if they mention it.
- API documentation (OpenAPI) arrives in Phase 8 and must match `okf-test` `contracts/`.
