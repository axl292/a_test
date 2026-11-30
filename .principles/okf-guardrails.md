# OKF Guardrails

`Equifax/okf-test` is an Open Knowledge Format bundle that holds this service's requirements, API contracts, domain definitions and guardrails. This repository is checked against it automatically.

## What runs

| Where | What | Trigger |
|-------|------|---------|
| `scripts/okf-guardrail-check.sh` | Locates or fetches the latest `okf-test`, lists its guardrails, checks this repository | Manual, by agents before and after changes |
| `.githooks/pre-commit` | Runs the script | Every `git commit` (enable once with `git config core.hooksPath .githooks`) |
| `.github/workflows/okf-guardrails.yml` | Checks out `Equifax/okf-test` and runs the script | Every pull request and push to `main` |

## Where the bundle is found

1. `OKF_PATH`, if set.
2. A sibling checkout at `../okf-test`, updated with `git pull --ff-only` when possible.
3. A shallow clone of `https://github.com/Equifax/okf-test` into `.okf-cache/` (git-ignored).

If none works the check fails. It is intentionally fail-closed: guardrails must be checked every time.

## Which branch of okf-test is checked

The guardrails are read from the `okf-test` branch `add-workflow-prompts` (until PR #1 merges into `main`). Override with `OKF_REF=<branch>`. A sibling checkout on a different branch fails the check. When the PR is merged, change the default in `scripts/okf-guardrail-check.sh` (`OKF_REF`) and `ref:` in `.github/workflows/okf-guardrails.yml` back to `main`.

## Rules checked (from okf-test guardrails)

| Rule | okf-test source |
|------|-----------------|
| Java 17, Spring Boot 4.x, no Lombok | `guardrails/technology-stack.md`, `coding-standards.md` |
| Constructor injection only (no `@Autowired` fields) | `guardrails/coding-standards.md` |
| Controllers must not import repositories | `guardrails/technology-stack.md` |
| API base path starts with `/api/v1` | `guardrails/api-design.md` |
| No floating point money, no direct clock reads | `guardrails/coding-standards.md`, `testing-and-quality.md` |
| No PII in log statements | `guardrails/security-and-pii.md` |
| No hard-coded secrets, no disabled TLS verification, no `System.out` or `printStackTrace` | `guardrails/security-and-pii.md` |

The script is a basic static gate. It does not replace code review, `security-reviewer`, or reading the bundle.

## For agents

Before designing, changing or reviewing code: run the script, read `guardrails/` in `okf-test`, plus the `requirements/` and `contracts/` concepts for your task. The bundle wins over the code; change the bundle first when a contract must change.

## Required secret in CI

`Equifax/okf-test` is private to the organization, so the workflow reads it with the repository secret `OKF_READ_TOKEN` (a token with read access to `Equifax/okf-test`). Without it the workflow fails.
