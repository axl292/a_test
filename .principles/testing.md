# Testing

## Running Tests

```bash
mvn -B verify                                   # all tests
mvn -B test                                     # unit and slice tests
mvn -B -Dtest=CreditProfileApplicationTests test # one test class
mvn -B -Dtest=CreditProfileApplicationTests#contextLoads test # one test method
```

## Test Organization

```
src/test/java/com/example/creditprofile/   # mirrors the main package structure
```

## Naming Conventions

- Test classes end in `Tests` (for example `CreditProfileApplicationTests`).
- Test methods describe behavior, and name the requirement id where one applies, for example `P1_FR_01_createsConsumerAndReturnsLocation`.

## Fixtures and Mocking

- Controllers: `@WebMvcTest` with `spring-boot-starter-webmvc-test`.
- Services and rules: plain JUnit 5 with constructor-injected fakes.
- Time: pass a fixed `Clock`; never call `LocalDate.now()` in code under test.
- Test data is obviously fake; never real consumer data.

## Test Requirements

- Every requirement id in `okf-test` has at least one test.
- `mvn -B verify` must pass before a pull request is opened.
- Target line coverage is 85 percent from Phase 7; never lower it.
