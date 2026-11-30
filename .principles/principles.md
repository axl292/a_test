# Principles

## Values

- **Simplicity**: the smallest design that satisfies the requirement.
- **Readability**: code reads like the domain; names come from the glossary in `okf-test`.
- **Testability**: every requirement id has a test; time is injected, not read from the system.
- **Consistency**: one way to handle errors, validation and layering across the service.
- **Enterprise-Ready**: code meets Equifax compliance and security standards; PII is protected by default.
- **Contract First**: the OKF bundle defines the contract and requirements; the code conforms to them.
- **Security First**: guardrails are checked automatically on every commit and pull request.

## Guidelines

- Change the contract in `okf-test` before changing behavior in code.
- Design for testability from the start and prefer constructor injection.
- Keep business rules out of the transport layer.
- Add only the dependencies a requirement needs.
- Treat every personal data field as sensitive until proven otherwise.
- Run the OKF guardrail check and the full build before declaring work done.
