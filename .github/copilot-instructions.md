# Copilot Instructions

Read `AGENTS.md` first; it is the single source of truth for this repository.

Before designing, changing or reviewing code, run `scripts/okf-guardrail-check.sh` and read the relevant concepts in the `Equifax/okf-test` OKF bundle (`guardrails/` always, plus the matching `requirements/` and `contracts/`). If the code and the bundle disagree, the bundle wins. Do not finish until the check and `mvn -B verify` pass, and never bypass the check.
