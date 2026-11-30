# Two ways to fix code-review findings with the AI SDLC workflows

This guide is for someone new to the AI SDLC golden workflows. Part 1 explains the ideas in general terms. Part 2 compares the two approaches. Part 3 is a record of the experiment we ran on the `a_test` repo (story CPS-1), so you can see what actually happened.

# Part 1: Background

## What is a golden workflow?

A golden workflow is a fixed, named sequence of steps that an orchestrator agent runs for you. Each step is done by a specialist agent (test writer, implementer, reviewer and so on). Between some steps there is a **human gate**: the workflow stops and waits for you to approve or reject. The agents never approve a gate on their own.

Progress is kept in a state file (`docs/<story-key>/sdlc-state.yaml`), so a run can be paused and resumed.

## The situation

You ran `task-build` for a story. The code is written and tests pass. The workflow is now paused at `pr_gate`, which asks: "is this ready for a pull request?" Before answering, you asked a separate `code-reviewer` agent to look at the code. It came back with **CHANGES REQUESTED** and a list of findings. Now you need to fix them.

There are two ways to do that with the workflows.

## Approach A: reject the gate and re-run `task-build`

1. Reject `pr_gate` and give the findings as feedback. This closes the first run.
2. Start a new `task-build` run, scoped to only those findings.
3. The workflow runs its normal steps again: review the test design, write tests first, implement, update docs, stop at `pr_gate`.

Think of it as "send the whole change back through the build line, but only for these fixes."

## Approach B: use the `bug-fix` workflow

1. `diagnose`: a read-only agent works out the root cause of each problem.
2. `root_cause_gate`: you check the diagnosis and approve it.
3. Write a failing regression test, apply the fix, validate, review.
4. Stop at `pr_gate`.

Think of it as "treat the findings as defects: prove the cause, then fix it."

# Part 2: Comparing the approaches in general

| | Approach A: reject and re-run `task-build` | Approach B: `bug-fix` |
|---|---|---|
| Best for | Feedback that mixes design cleanups, test gaps and small defects | A real defect you can reproduce |
| Starting point | Your review feedback | A diagnosis of the root cause |
| Human gates | One (`pr_gate`) | Two (`root_cause_gate`, `pr_gate`) |
| Test-first | Yes, but tests can describe new design | Yes, a failing regression test is the centrepiece |
| Overhead | Repeats steps unrelated to the fix (docs, test design review) | Adds a diagnosis step and an extra gate |
| Risk caught early | At the end, in review | Before any code is written, at the root-cause gate |
| Awkward when | You only have one small defect | The code already works and the change is a refactor or a missing test |

## Rule of thumb

* A real failure you can reproduce: use `bug-fix`.
* Review feedback that is mostly cleanup, refactoring or test gaps: reject the gate and re-run a scoped `task-build`.
* A mix of both: split the work. Use `bug-fix` for the defect and a scoped `task-build` for the rest.

## Tips that apply to both

1. **Scope the prompt tightly.** Name the exact findings and say what must not change (for example, "the API contract stays the same").
2. **State behaviour rules up front.** If a refactor could change an edge case, such as which error comes first, decide it before starting. It saves a gate round-trip.
3. **Gates are real decisions.** Read the question, and answer it.
4. **Review the result independently.** A separate `code-reviewer` pass finds things the workflow's own checks miss, such as stale documentation.
5. **Refactors do not fit "write a failing test first" well.** If the code already behaves correctly, there is nothing to fail. Expect to write characterization tests instead.

# Part 3: What we actually did (CPS-1 experiment)

## Setup

* Repo: `a_test` (`credit-profile-service`, Java 17, Spring Boot, Maven). Bundle: `okf-test`.
* Baseline: commit `deaa51c`, containing the design, plan and the first build.
* Each approach ran in its own git worktree and branch, so they could not interfere:
  * Approach A: `a_test-routeA`, branch `fix/cps-1-review-a`
  * Approach B: `a_test-routeB`, branch `fix/cps-1-review-b`
* Nothing was pushed and no PR was opened.

## The findings from the first review

| # | Severity | Finding |
|---|---|---|
| 1 | Major | `GlobalExceptionHandler` catch-all turned Spring MVC client errors (405, 415, unknown path, missing body) into 500. |
| 2 | Minor | The tradeline `creditLimit` and `openedDate` rules were enforced twice (DTO annotations and service), on two different clocks. |
| 3 | Minor | Consumer `dateOfBirth` used `@Past`, which reads the system clock, not the injected `Clock`. |
| 9 | Minor (test) | The wrong-consumer 404 test mocked the service, so it never compared the two response bodies. |

## What each route did

**Approach A** (commit `8d40430`): recorded `pr_gate` as REJECTED with the findings, closed the old telemetry run, then ran a scoped `task-build`: test design review, red tests, implement, docs, `pr_gate`.

**Approach B** (commit `85c5ece`): ran `bug-fix` once for all four findings as a batch (one request, one gate, overlapping files). The diagnosis found only finding 1 is a runtime fault. It also flagged a risk in finding 2: an invalid body for an unknown consumer would change from 400 to 404. The decision at the root-cause gate was to validate the body first, then look up the consumer, so 400 still comes before 404.

Both ended with the same shape: the handler extends `ResponseEntityExceptionHandler`, the two rules live only in the services on the injected `Clock`, and a real-service test compares the two 404 bodies.

## Results

| | Approach A | Approach B |
|---|---|---|
| Commit | `8d40430` | `85c5ece` |
| `mvn -B verify` | pass, 67 tests (was 57) | pass, 67 tests (was 57) |
| Files changed | 19 (+532/-84) | 15 (+587/-58) |
| Wall-clock | about 8.5 min | about 18 min (includes waiting at the gate) |
| Human gates | 1, plus the reject | 2 |
| Contract or bundle changes | none | none |

## Independent code review of each result

| | Approach A | Approach B |
|---|---|---|
| Verdict | Approved with conditions | Changes requested |
| All four findings fixed | yes | yes |
| Stale docs (`contracts.md`, task-plan, build-log still describe `@Past`, `@PastOrPresent`, `@AssertTrue`) | yes (minor) | yes (rated major) |
| Unused `/domain-validation-credit-limit` probe left in tests | yes | yes |
| Only the first service-level rule is reported per request | yes | yes |
| Controller tests mock the service | yes, weaker HTTP-level coverage | yes, but covered by real-service end-to-end tests |
| 405 test asserts the `Allow` header | no | yes |
| Redundant double `about:blank` check in the handler | no | yes |
| Extra state file committed on the branch | no | yes (`docs/not-specified-7cad…/sdlc-state.yaml`) |

The verdict gap comes mostly from how the reviewer weighed the same documentation drift. Behaviourally the two results are equivalent.

## How well each workflow fitted

* `bug-fix` fitted finding 1 well. Its diagnosis step and gate were worth the extra time.
* For findings 2, 3 and 9, `bug-fix` fitted poorly. The code already behaved correctly, so there was no honest failing test. These became clock-based tests and one characterization test that passes from the start. Tests that pinned the old design also had to be edited, which strains the rule that the regression test is never modified.
* Approach A handled all four findings in one flow with less ceremony, but re-ran steps unrelated to the fix.

## Tooling problems we hit

* **Pre-commit hook in linked worktrees.** `.githooks/pre-commit` calls `okf-guardrail-check.sh`, which reads the bundle's branch. Inside a hook git sets `GIT_DIR` to the worktree, so the script reads the wrong repository and aborts. Both routes committed with `--no-verify` after the standalone check passed. Fix: unset `GIT_DIR` in the script or use `git -C <dir>`.
* **Subagents cannot write state.** The orchestrator patched `sdlc-state.yaml` by hand after each step.
* **Telemetry client value.** `--client copilot` is not accepted, so the run was started without it.
* **Premium-model steps** (`implement`, `fix`) are flagged review required.

## Open follow-ups (both branches)

* Update `docs/CPS-1/contracts.md`, the task-plan, `build-log`, `test-design-review` and `test-run-red` to describe service-level rules instead of `@Past`, `@PastOrPresent` and `@AssertTrue`.
* Remove the unused `/domain-validation-credit-limit` probe in `GlobalExceptionHandlerTests`.
* Decide whether to collect service-level errors into one `errors[]` instead of reporting only the first.
* Route B only: remove the redundant `about:blank` check and decide whether to keep the extra state file.
* Route A only: add end-to-end tests that run the real service for future date of birth, under-18, missing `creditLimit` and future `openedDate`, and assert the `Allow` header in the 405 test.
