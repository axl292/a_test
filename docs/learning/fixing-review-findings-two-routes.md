# Two ways to fix code-review findings with the AI SDLC workflows

A guide for people new to the AI SDLC golden workflows.

* **Part 1** describes each approach in general: what you do, step by step.
* **Part 2** compares them in detail: where they are the same, where they differ, and when to choose which.
* **Part 3** is the record of the experiment we ran on the `a_test` repo (story CPS-1), so you can see exactly what happened and what the numbers were.

Nothing in Parts 1 and 2 depends on this particular repo.

---

# Part 1: The two approaches in general

## Shared background

### Golden workflows and gates

A **golden workflow** is a fixed, named sequence of steps that an orchestrator agent runs for you. Each step is done by a specialist agent (a test writer, an implementer, a reviewer and so on). Between some steps there is a **human gate**: the workflow stops and waits for you to approve or reject. Agents never approve a gate on their own, and a rejection sends work back or stops the run.

Progress is kept in a state file (`docs/<story-key>/sdlc-state.yaml`), so a run can pause and resume. A telemetry run is opened at the start and closed at the end.

### The situation both approaches start from

You ran `task-build` for a story. The code is written and tests pass. The workflow is paused at `pr_gate`, which asks: "is this ready for a pull request?"

Before answering you asked a separate `code-reviewer` agent to look at the code. It returned **CHANGES REQUESTED** with a list of findings (one major, several minor, some about tests). Now you must fix them before the gate can sensibly be approved.

### Before you start either approach

1. **Get a clean baseline.** Commit the current state, so each approach starts from the same place and its diff is easy to read.
2. **Isolate each attempt.** If you want to try both, use one git worktree and branch per approach. They edit the same files, so they cannot share a working tree.
3. **Write the scope down.** List the exact findings, and say what must not change (for example, "the API contract stays the same").

---

## Approach A: reject the gate, then re-run `task-build`

### Idea

Send the whole change back through the build line, but only for these fixes.

### What you do, in order

1. **Reject `pr_gate`.** Give the review findings as the feedback. Record the rejection in the state file and close the old telemetry run as rejected.
2. **Start a new `task-build` run, scoped.** The request names only the findings to fix and says what must not change.
3. **Test design review.** An agent checks that the planned tests cover the findings.
4. **Write tests first.** New or changed tests are written and run. The ones that describe the fix should fail (red).
5. **Implement.** Production code is changed until the tests pass (green).
6. **Docs.** README and changelog are updated.
7. **Verify.** `mvn verify` (or the project's equivalent) and the guardrail check.
8. **Stop at `pr_gate` again.** You decide, ideally after a fresh independent code review.

### Human involvement

One gate (`pr_gate`) plus the explicit rejection at the start.

---

## Approach B: use the `bug-fix` workflow

### Idea

Treat the findings as defects: prove the root cause, then fix it.

### What you do, in order

1. **Describe the defects.** The request lists the findings and what must not change.
2. **Diagnose.** A read-only agent works out the root cause of each finding and proposes a fix, the tests to write first, and the risks.
3. **Root-cause gate (human).** You read the diagnosis and approve it, or reject it with feedback. This is where you settle behaviour questions before any code changes.
4. **Write a regression test.** It should fail for the diagnosed reason.
5. **Fix.** Change the code so the regression test passes.
6. **Validate.** Run the full tests and checks.
7. **Review.** The workflow's own review step.
8. **Stop at `pr_gate`.** You decide, ideally after an independent code review.

### Human involvement

Two gates: `root_cause_gate` and `pr_gate`.

---

# Part 2: Detailed comparison

## Similarities

* **Same starting point.** Both begin from a committed baseline with review findings in hand.
* **Test-first discipline.** Both write tests before changing production code, then run the full suite after.
* **Gated.** Both end at `pr_gate`, and neither agent approves it. Neither pushes code or opens a PR on its own.
* **Specialist agents.** Both delegate steps to agents and keep state in `sdlc-state.yaml` plus telemetry.
* **Respect for the contract.** Both are told to stop and propose a bundle change if a fix would alter a contract, rather than changing it silently.
* **Same result quality when well scoped.** With the same scope, both can reach behaviourally identical code. Differences show up in diff size, process, and documentation, not in behaviour.
* **Same blind spots.** Neither updates design documents (such as `contracts.md`) that describe the old implementation, so a separate review is needed to catch that.

## Differences

| Aspect | Approach A: reject and re-run `task-build` | Approach B: `bug-fix` |
|---|---|---|
| Mental model | Rebuild the change, scoped | Diagnose and repair a defect |
| Designed for | A build that needs rework | A reproducible defect |
| First step | Reject the gate and record the feedback | Diagnose the root cause |
| Human gates | 1 (`pr_gate`), plus the rejection | 2 (`root_cause_gate`, `pr_gate`) |
| Early risk check | None; risks surface in review | Root-cause gate surfaces risks before code |
| Test-first meaning | Tests may describe new design | A failing regression test is central |
| Fit for refactors | Good: tests describe the new shape | Poor: nothing is broken, so nothing fails first |
| Fit for a real defect | Works, with more ceremony | Good |
| Test-design review | Yes | No (replaced by diagnosis) |
| Docs step | Yes (README, changelog) | Not part of the workflow |
| Rule on existing tests | Free to edit tests that pinned old design | "Never edit the regression test" strains when old tests pinned the design |
| Overhead | Repeats steps unrelated to the fix | Adds a diagnosis step and a second gate |
| Batching several findings | Natural, one scoped request | One request and one gate, but suits a single defect best |
| Audit trail | New run, rejection recorded by hand | Separate run, may need a ticketless state folder |
| Typical duration | Shorter when work is mostly mechanical | Longer, largely because of the extra gate |

## When to choose which

* **Reproducible defect (a request fails, a value is wrong):** `bug-fix`.
* **Review feedback that is mostly cleanup, refactoring or test gaps:** reject and re-run a scoped `task-build`.
* **A mix:** split it. Use `bug-fix` for the defect and a scoped `task-build` for the rest.
* **You want a human to approve the diagnosis before code changes:** `bug-fix`.
* **You want the least ceremony for a handful of small, agreed fixes:** Approach A.

## Practical tips for both

1. **Scope the prompt tightly.** Name the findings and say what must not change.
2. **Decide edge-case behaviour up front.** If a refactor could change which error comes first, state the rule before starting.
3. **Gates are real decisions.** Read the question and answer it.
4. **Always get an independent review of the result.** A separate `code-reviewer` pass finds things the workflow does not, such as stale documentation.
5. **Expect refactors to resist "red first".** If the code already behaves correctly, write characterization tests and say so.
6. **Run the real thing.** Unit tests passing is not the same as the API meeting its requirements. Exercise the running service as well.
7. **Update the design documents.** Neither approach did this by itself, and both reviews flagged it.

---

# Part 3: What we actually did (CPS-1 experiment)

## Setup

* **Repo:** `a_test` (`credit-profile-service`, Java 17, Spring Boot, Maven). The knowledge bundle is `okf-test`.
* **Story:** CPS-1, Phase 1: create consumers, add tradelines, list them, with in-memory storage and validation.
* **Route to the starting point:** `story-design`, then `story-task-plan`, then `task-build`, each ending at a human gate. `task-build` paused at `pr_gate`.
* **Baseline:** commit `deaa51c`.
* **Isolation:** one git worktree and branch per approach.
  * Approach A: branch `fix/cps-1-review-a`
  * Approach B: branch `fix/cps-1-review-b`
* **Both ran at the same time**, each by its own orchestrator agent.
* **Scope:** both fixed the same four findings and neither changed the API contract or the bundle.

## The findings from the first review

| # | Severity | Finding |
|---|---|---|
| 1 | Major | `GlobalExceptionHandler` catch-all turned Spring MVC client errors (405, 415, unknown path, missing body) into 500. |
| 2 | Minor | The tradeline `creditLimit` and `openedDate` rules were enforced twice (DTO annotations and service), on two different clocks. |
| 3 | Minor | Consumer `dateOfBirth` used `@Past`, which reads the system clock, not the injected `Clock`. |
| 9 | Minor (test) | The wrong-consumer 404 test mocked the service, so it never compared the two response bodies. |

The first review also listed other minor items (scale handling, unused getters, string-built `Location`, DTO layering, no concurrency tests). Those were out of scope for both routes.

## What Approach A did (branch `fix/cps-1-review-a`, commit `8d40430`)

1. Recorded `pr_gate` as REJECTED with the feedback "code review CHANGES REQUESTED: findings 1, 2, 3, 9". Closed the old telemetry run as `human_rejected` and opened a new one.
2. Ran a scoped `task-build`:
   * test design review: approved with no gaps;
   * write tests: red first, with the expected failures recorded in `docs/CPS-1/test-run-red.md`;
   * implement: green;
   * docs: README and changelog updated.
3. Stopped at `pr_gate`.

Fixes:
* **Finding 1:** `GlobalExceptionHandler` extends `ResponseEntityExceptionHandler`. 405, 415 and unknown-path 404 return RFC 9457 problem bodies with `type: about:blank`. 500 remains only for unexpected errors.
* **Finding 2:** DTO `@AssertTrue` and `@PastOrPresent` removed. `TradelineService` is the single source of truth, using the injected `Clock`, with the same field names, messages and 400 status.
* **Finding 3:** `@Past` removed from `CreateConsumerRequest`. `ConsumerService` rejects a date of birth that is not before today, with `dateOfBirth` and "must be a past date".
* **Finding 9:** new `TradelineOwnershipIntegrationTests` uses the real service and in-memory repositories and asserts the two 404 bodies are identical.
* The service checks run before the consumer lookup, so 400 still comes before 404.

## What Approach B did (branch `fix/cps-1-review-b`, commit `85c5ece`)

1. Ran `bug-fix` once for all four findings as a batch. It chose a batch because the workflow has a single request input and a single gate, and the fixes overlap in the same files.
2. **Diagnose:**
   * Only finding 1 is a real runtime fault. The baseline `mvn verify` was already green.
   * It proposed overriding the not-valid and not-readable handlers instead of annotating them, to avoid an ambiguous-mapping error.
   * It flagged a risk in finding 2: an invalid body for an unknown consumer would change from 400 to 404.
3. **Root-cause gate:** approved by the user, with the decision to validate the body first, then check the consumer, so 400 still comes before 404.
4. **Regression tests:** seven failed for the diagnosed reasons (405, 415 and unknown path as 500, and the DTO catching the date rules instead of the service). The finding 9 test passed from the start by design.
5. **Fix, validate, review:** each completed on the first attempt with no loop-backs.
6. Stopped at `pr_gate`.

The fixes are the same four as Approach A. The differences are in how they were reached, described under "How well each workflow fitted" below.

## Results

| | Approach A | Approach B |
|---|---|---|
| Commit | `8d40430` | `85c5ece` |
| `mvn -B verify` | pass, 67 tests (was 57) | pass, 67 tests (was 57) |
| Files changed vs baseline | 19 (+532/-84) | 15 (+587/-58) |
| Production files | 5 | 5 |
| New test classes | 1 | 3 |
| Wall-clock | about 8.5 min | about 18 min, includes waiting at the root-cause gate |
| Human gates | 1, plus the rejection | 2 |
| Retries or loop-backs | 0 | 0 |
| Contract or bundle changes | none | none |
| Pushed | yes, branch on origin | yes, branch on origin |

## Live verification of both branches

Unit tests passing is not enough, so each branch was started and checked against the running API.

* **curl script** (`cps1-api-check.sh`, 33 checks), covering FR-01 to FR-07, the acceptance criteria, the PII rule (only `accountNumberLast4`), the identical 404 for wrong consumer and unknown id, and the review fixes.
* **Bruno collection** (committed under `a_test/bruno/`, 28 requests, 53 tests), covering the same ground and runnable by hand in VS Code.

| | Approach A | Approach B |
|---|---|---|
| curl script | 33 passed, 0 failed | 33 passed, 0 failed |
| Bruno CLI | 28 requests, 53/53 tests | 28 requests, 53/53 tests |

The first curl run on Approach A showed one failure that was a bug in the test script itself, not in the API. It was fixed and re-run.

**Conclusion:** the two branches behave identically against the requirements.

## Independent code review of each result

| | Approach A | Approach B |
|---|---|---|
| Verdict | Approved with conditions | Changes requested |
| All four findings fixed | yes | yes |
| Stale docs (`contracts.md`, task-plan, build-log, test notes still describe `@Past`, `@PastOrPresent`, `@AssertTrue`) | yes (minor) | yes (rated major) |
| Unused `/domain-validation-credit-limit` probe left in tests | yes | yes |
| Only the first service-level rule is reported per request | yes | yes |
| Controller tests mock the service | yes, weaker HTTP-level coverage | yes, but covered by real-service end-to-end tests |
| 405 test asserts the `Allow` header | no | yes |
| Redundant double `about:blank` check in the handler | no | yes |
| Extra state file committed on the branch | no | yes (`docs/not-specified-7cad…/sdlc-state.yaml`) |

The difference in verdict comes mostly from how the reviewer weighed the same documentation drift. Behaviourally the two results are equivalent.

## How well each workflow fitted

* **`bug-fix` fitted finding 1 well.** The diagnosis and gate were worth the time, and the gate surfaced the 400-before-404 risk before any code changed.
* **`bug-fix` fitted findings 2, 3 and 9 poorly.** The code already behaved correctly, so there was no honest failing test. They became clock-based tests plus one characterization test that passes from the start. Tests that pinned the old design had to be edited, which strains the rule that the regression test is never modified.
* **Approach A handled all four findings in one flow** with less ceremony, but re-ran steps unrelated to the fix, such as docs.

## Tooling problems we hit

* **Pre-commit hook in linked worktrees.** `.githooks/pre-commit` calls `okf-guardrail-check.sh`, which reads the bundle's branch. Inside a hook git sets `GIT_DIR` to the worktree, so the script reads the wrong repository and aborts. Both routes committed with `--no-verify` after the standalone check passed. Fix: unset `GIT_DIR` in the script or use `git -C <dir>`.
* **Subagents cannot write state.** The orchestrator patched `sdlc-state.yaml` by hand after each step.
* **Telemetry client value.** `--client copilot` is not accepted, so runs were started without it.
* **Premium-model steps** (`implement`, `fix`) are flagged review required.
* **Bruno extension install.** The usual install command failed in this environment. The extension was downloaded from the marketplace as a gzipped file, unpacked, and installed from the file.
* **Switching branches in one folder.** A branch checked out in a worktree cannot be checked out elsewhere, so the worktrees were removed (the branches stay) to switch branches in the main folder.

## Open follow-ups (both branches)

* Update `docs/CPS-1/contracts.md`, the task plan, `build-log`, `test-design-review` and `test-run-red` to describe service-level rules instead of `@Past`, `@PastOrPresent` and `@AssertTrue`.
* Remove the unused `/domain-validation-credit-limit` probe in `GlobalExceptionHandlerTests`.
* Decide whether to collect service-level errors into one `errors[]` instead of reporting only the first.
* Approach A only: add end-to-end tests that run the real service for future date of birth, under-18, missing `creditLimit` and future `openedDate`, and assert the `Allow` header in the 405 test.
* Approach B only: remove the redundant `about:blank` check, and decide whether to keep the extra state file on the branch.
* Fix the pre-commit hook so it works in linked worktrees.
