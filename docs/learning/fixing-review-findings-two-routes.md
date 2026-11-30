# Fixing code-review findings: reject-and-rebuild vs bug-fix

A side-by-side experiment on CPS-1 (Phase 1). After `task-build` finished and a `code-reviewer` pass returned CHANGES REQUESTED, the same four findings were fixed two ways, each in its own git worktree from the same baseline commit (`deaa51c`).

## The four findings

| # | Severity | Finding |
|---|---|---|
| 1 | Major | `GlobalExceptionHandler` catch-all turned Spring MVC client errors (405, 415, unknown path, missing body) into 500. |
| 2 | Minor | The tradeline `creditLimit` and `openedDate` rules were enforced twice (DTO annotations and service), on two different clocks. |
| 3 | Minor | Consumer `dateOfBirth` used `@Past`, which reads the system clock, not the injected `Clock`. |
| 9 | Minor (test) | The wrong-consumer 404 test mocked the service, so it never compared the two response bodies. |

## The two routes

**Route A: reject the gate, re-run `task-build`** (branch `fix/cps-1-review-a`)
1. Record `pr_gate` as REJECTED with the findings as feedback. Close the old telemetry run as `human_rejected`.
2. Start a new, scoped `task-build`: test design review, write tests (red), implement (green), docs, `pr_gate`.
3. Re-run `code-reviewer` on the new diff before deciding the gate.

**Route B: `bug-fix` workflow** (branch `fix/cps-1-review-b`)
1. `diagnose` (read-only debugger agent), then `root_cause_gate` (human).
2. `regression_test`, `fix`, `validate`, `review`, then `pr_gate` (human).
3. All four findings went in as one batch: one request, one root-cause gate, overlapping files.

## Results

| | Route A | Route B |
|---|---|---|
| Commit | `8d40430` | `85c5ece` |
| `mvn -B verify` | pass, 67 tests (was 57) | pass, 67 tests (was 57) |
| Files changed | 19 (+532/-84) | 15 (+587/-58) |
| Wall-clock | about 8.5 min | about 18 min (includes waiting for the gate) |
| Human gates | 1 (`pr_gate`), plus the reject | 2 (`root_cause_gate`, `pr_gate`) |
| Independent review | `code-reviewer`: approved with conditions | workflow `review` step approved; no separate pass yet |
| Contract / bundle changes | none | none |
| Pushed or PR | no | no |

Both routes ended with the same shape: `GlobalExceptionHandler` extends `ResponseEntityExceptionHandler`, the two rules live only in the services on the injected `Clock`, and a real-service test compares the 404 bodies.

## What each route is good at

**Route A** reuses the whole build workflow, so you get a test-design review, red-first tests and a docs step with no extra setup. It is faster to run when several findings need design changes, and the audit trail lines up with the original build. The cost is that it re-runs steps unrelated to the fixes, and the "reject" has to be recorded by hand in state and telemetry.

**Route B** is built for one defect with a diagnosis. Its root-cause gate is useful: it caught an ordering risk in finding 2 (an invalid body for an unknown consumer would change from 400 to 404) before any code was written. It fits finding 1 well. It fits findings 2, 3 and 9 poorly, because the code already behaved correctly, so there is no honest failing test. Those became clock-based tests and one characterization test that passes from the start.

## Rule of thumb

- A real runtime defect with a reproducible failure: use `bug-fix`.
- Review feedback that mixes design cleanups and test gaps: reject the gate and re-run a scoped `task-build`.
- A mix of both: split it. Use `bug-fix` for the defect, and a scoped `task-build` for the rest.

## Lessons

1. **Scope the prompt tightly.** "Findings 1, 2, 3 and 9 only, contracts unchanged" kept both routes from drifting.
2. **Name the contract rule up front.** Both routes needed a decision on 400-before-404 ordering. Writing it into the prompt avoids a gate round-trip.
3. **A gate is not a rubber stamp.** Neither orchestrator approved its own gate. Route B's gate surfaced a real behaviour risk.
4. **Test-first is awkward for refactors.** `bug-fix` says never modify the regression test, but tests that pinned the old design (DTO-level validation) had to be rewritten. Expect that friction.
5. **Behaviour changes hide in refactors.** Moving rules from the DTO to the service means only one service-level rule is reported per request, and bean-validation errors come back first. The contract does not require aggregation, but note it.
6. **Review the result independently.** The `code-reviewer` pass on Route A found doc drift and weak HTTP-level coverage that the workflow's own checks did not flag.

## Tooling friction found

- **Pre-commit hook in linked worktrees.** `.githooks/pre-commit` calls `okf-guardrail-check.sh`, which reads the bundle's branch. Inside a hook git sets `GIT_DIR` to the worktree, so the script reads the wrong repository and aborts. Both routes used `--no-verify` after the standalone check passed. Fix: unset `GIT_DIR` in the script or call `git -C <dir>` explicitly.
- **Subagents cannot write state.** The orchestrator patched `sdlc-state.yaml` by hand after each step.
- **Telemetry client value.** `--client copilot` is not accepted; the run was started without it.
- **Premium-model steps** (`implement`, `fix`) are flagged review required.

## Open follow-ups from the Route A review

- Update `docs/CPS-1/contracts.md`, `task-plan` and `build-log` to describe service-level rules instead of `@Past`, `@PastOrPresent` and `@AssertTrue`.
- Remove the unused `/domain-validation-credit-limit` probe in `GlobalExceptionHandlerTests`.
- Decide whether to aggregate service-level errors into one `errors[]`.
- Add end-to-end tests that run the real service for future date of birth, under-18, missing `creditLimit` and future `openedDate`.
- Assert the `Allow` header in the 405 test.

Route B should be checked against the same list; it has had the workflow's own review but no separate `code-reviewer` pass.
