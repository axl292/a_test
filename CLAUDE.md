# Claude Code Instructions

## Required Reading

Before making any changes, read **[AGENTS.md](AGENTS.md)** for:
- Project guidelines and development principles
- Links to detailed guides in `.principles/`
- The mandatory OKF guardrail check against `Equifax/okf-test`

Run `scripts/okf-guardrail-check.sh` before and after every change.

---

## Project Overview

`credit-profile-service` is a Spring Boot 4.2 / Java 17 service that will hold consumer credit profiles (consumers and tradelines) and grow into scoring, disputes and alerts. Requirements, API contracts and guardrails live in the `Equifax/okf-test` OKF bundle.

## Quick Reference

| Task | Command |
|------|---------|
| Build and test | `mvn -B verify` |
| Run tests | `mvn -B test` |
| Run application | `mvn -B spring-boot:run` |
| OKF guardrail check | `scripts/okf-guardrail-check.sh` |

## Key Directories

```
src/main/java/com/example/creditprofile/    # Source code
src/test/java/com/example/creditprofile/    # Test files
scripts/                                     # OKF guardrail gate
.principles/                                 # Detailed project guides
```

## External Dependencies

`git` and `gh` (fetching the okf-test bundle), `mvn` with a JDK 17.
