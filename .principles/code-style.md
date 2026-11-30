# Code Style

No formatter or linter plugin is configured in `pom.xml`. Follow the conventions below and the `okf-test` coding standards (`guardrails/coding-standards.md`).

## Formatting

| Setting | Value |
|---------|-------|
| Language level | Java 17 |
| Indentation | 4 spaces |
| Encoding | UTF-8 |
| Line length | 120 characters |

## Linting Commands

```bash
mvn -B verify                  # compile, test, package
scripts/okf-guardrail-check.sh # OKF guardrail rules
```

## Naming Conventions

| Element | Convention | Example |
|---------|------------|---------|
| Class, record, interface | PascalCase | `CreditProfileApplication` |
| Method, field, variable | camelCase | `accountNumberLast4` |
| Constant | UPPER_SNAKE_CASE | `MAX_PAGE_SIZE` |
| Package | lowercase, feature-first | `com.example.creditprofile.consumer` |
| Test class | `<Class>Tests` or `<Class>Test` | `CreditProfileApplicationTests` |

## Import Order

No wildcard imports. Group imports as: `java.*`, `jakarta.*`, `org.*`, `com.*`, then static imports.

## Error Handling

- Throw specific exceptions such as `ConsumerNotFoundException` and map them in one `@RestControllerAdvice`.
- Errors are RFC 9457 problem details; never include submitted values in messages.
- Money uses `BigDecimal`; dates use `java.time` with an injected `Clock`.
