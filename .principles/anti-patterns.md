# Anti-Patterns

## Code Anti-Patterns

### Field injection

```java
// BAD
@Autowired private ConsumerRepository repository;

// GOOD
private final ConsumerRepository repository;
ConsumerService(ConsumerRepository repository) { this.repository = repository; }
```

### Money as floating point

```java
// BAD
double balance = 500.0;

// GOOD
BigDecimal balance = new BigDecimal("500.00");
```

### Reading the clock directly

```java
// BAD
LocalDate today = LocalDate.now();

// GOOD
LocalDate today = LocalDate.now(clock);
```

### Controllers reaching into storage

Controllers call services only; they never import a repository.

### Persistence entities in the API

Expose DTO records, not entities.

## Process Anti-Patterns

- Changing behavior without changing the contract in `okf-test` first.
- Skipping or weakening `scripts/okf-guardrail-check.sh`, or committing with `--no-verify`.
- Logging personal data (names, dates of birth, account numbers); log ids only.
- Committing secrets, tokens or full account numbers, even in tests.
- Adding dependencies from public registries instead of the Nexus mirror.
- Using Lombok.
