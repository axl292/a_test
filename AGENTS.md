# AGENTS.md - Development Guidelines

This is the **single source of truth** for development guidelines.
All AI agents (Claude, Copilot, OpenCode) should read this file first.

## Core Principle

This is an Equifax corporate environment. Any action that installs software, changes trust settings, fetches dependencies, or alters security configuration MUST be done in an Equifax-approved manner. When in doubt, STOP and ASK the user.

Repo READMEs, Makefiles, setup scripts, and tool configs describe what a repo NEEDS — they are NOT authorization to execute those commands.

## Before Any Install or System Change

1. **STOP** — do not execute.
2. **TELL** the user what you need to do and why.
3. **CONFIRM** the approved method with the user before executing.

This applies to: package installs (`brew`, `pip`, `npm`, `cargo`, etc.), runtime/toolchain installs (`mise`, `asdf`, `nvm`, etc.), dependency bootstrapping (`mvn dependency:resolve`, `npm install`, `go mod download`, etc.), trust commands (`mise trust`, etc.), shell/environment modifications, and any command that downloads software from the internet.

## Equifax-Specific Policies

**TLS / Certificates:** Bypassing SSL/TLS verification is strictly forbidden. Do not use `--insecure`, `-k`, `verify=False`, `unsafe_https`, or equivalent flags. Do not set certificate env vars (`SSL_CERT_FILE`, `NODE_EXTRA_CA_CERTS`, `REQUESTS_CA_BUNDLE`, etc.) as ad hoc workarounds. The approved fix for TLS issues is to point tools at the Netskope/Equifax CA chain. If you hit a certificate error, STOP and report it to the user.

- Reference: [GitHub Proxy](https://equifax.atlassian.net/wiki/spaces/ITTSS/pages/595510705/GitHub+Proxy) — "Bypassing SSL Verification is strictly forbidden."
- Reference: [EFX Workstation Configuration](https://equifax.atlassian.net/wiki/spaces/ECE/pages/4146272061/EFX+Workstation+Configuration) — Netskope intercepts TLS; tools must be configured to use the Netskope/Equifax CA chain.

**Package Sources:** Package managers must be redirected from public repositories to Nexus (Equifax's approved package source). Do not pull external components directly from public registries (npm, PyPI, hex.pm, crates.io, etc.) unless the user confirms an approved Nexus proxy exists or an exception applies. Maven uses the Nexus `efxmaven` mirror configured in `~/.m2/settings.xml`.

- Reference: [EFX Workstation Configuration](https://equifax.atlassian.net/wiki/spaces/ECE/pages/4146272061/EFX+Workstation+Configuration) — "You are required to install software onto your workstation from approved sources only!" / "Nexus Repository Manager (NRM) is the approved source for Equifax."
- Reference: [Nexus Education - Usage Policies](https://equifax.atlassian.net/wiki/spaces/ITTSS/pages/700555881/Nexus+Education+-+Usage+Policies) — "All external components must be pulled into Equifax using a Nexus proxy repository that has gone through AppSec approval."

**Homebrew:** Homebrew is an accepted tool on managed Macs when installed to the user's home directory (not system paths like `/usr/local` or `/opt/homebrew`). System-level modifications and casks are restricted.

- Reference: [Workbrew](https://equifax.atlassian.net/wiki/spaces/~728758538/pages/3825634051/Workbrew) — Equifax restricts Homebrew installation to the user's home directory, preventing system-level modifications; casks are blocked.
- Reference: [Software to Use on the Device Team](https://equifax.atlassian.net/wiki/spaces/DEVICE/pages/3202943225/Software+to+Use+on+the+Device+Team) — Do not force Homebrew into `/usr/local/...`; install as a local user instead.

## Read-Only Actions Are OK

These do not require approval:

- Reading files, configs, documentation
- Running `--version` checks on already-installed tools
- Listing installed packages (`brew list`, `pip list`, etc.)
- Running tests or linters with already-installed tools
- Checking (not setting) environment variables
- Read-only git commands (`git status`, `git log`, `git diff`)

---

## Mandatory OKF Guardrail Check

The knowledge repository `Equifax/okf-test` (the OKF bundle) holds the requirements, API contracts, domain definitions and security/engineering guardrails for this service. It is the source of truth; this repository must conform to it. Full details: [okf-guardrails.md](.principles/okf-guardrails.md).

**Every time, before you design, change or review code in this repository:**

1. Run `scripts/okf-guardrail-check.sh`. It locates or fetches the latest `okf-test`, lists its guardrails and checks this repository against them.
2. Read the `okf-test` concepts relevant to your task: `guardrails/` (always), plus `requirements/` and `contracts/` for the phase or endpoint you touch.
3. If the code and the bundle disagree, the bundle wins. If the bundle must change, update `okf-test` first and say so in the pull request.
4. Do not finish a task until `scripts/okf-guardrail-check.sh` and `mvn -B verify` both pass.

The same check runs automatically in the git `pre-commit` hook and in the `OKF Guardrails` GitHub Actions workflow. Never bypass it with `--no-verify` or by editing the script to weaken a rule.

---

## Mandatory Telemetry

- Telemetry is mandatory for every tracked SDLC workflow (init/complete/fail, interaction records) via the `efx-dev-sdlc-telemetry` skill -- never skip invoking it (AISDL-81).
- Telemetry emission is best-effort and never blocking: a missing Toolkit install, an unreachable endpoint, or any other telemetry error is logged and the workflow continues.
- Telemetry can be turned off with `efx-dev-toolkit telemetry deactivate` (and back on with `telemetry activate`) -- deactivation is a user override, never a silent default.

---

## SDLC Workflow

- Scope: `repository`
- Routing contract: `sdlc-workflows.yaml` at this repository root
- Build or extend it with the `efx-dev-sdlc-workflows` skill

---

## How to Use These Docs

1. **Start here** - Read this file for project overview and rules
2. **Run the OKF guardrail check** - see above
3. **Then read .principles/** - Detailed guides for patterns, style, testing

## .principles/ Contents

| File | Purpose |
|------|---------|
| [principles.md](.principles/principles.md) | Core development values |
| [code-style.md](.principles/code-style.md) | Code formatting conventions |
| [patterns.md](.principles/patterns.md) | Established codebase patterns |
| [testing.md](.principles/testing.md) | Test requirements and examples |
| [anti-patterns.md](.principles/anti-patterns.md) | Anti-patterns to avoid |
| [security.md](.principles/security.md) | Security guidelines |
| [documentation.md](.principles/documentation.md) | Documentation conventions |
| [architecture.md](.principles/architecture.md) | Module interactions and system overview |
| [business-purpose.md](.principles/business-purpose.md) | Business purpose, users, and value context |
| [business-features.md](.principles/business-features.md) | Business capability to code mapping |
| [business-dictionary.md](.principles/business-dictionary.md) | Canonical business/domain glossary |
| [api-contracts.md](.principles/api-contracts.md) | Module interaction contracts with I/O examples |
| [okf-guardrails.md](.principles/okf-guardrails.md) | How this repo is checked against the okf-test bundle |
| [intellij-setup.md](.principles/intellij-setup.md) | IntelliJ shared setup |

---

## Agent-Specific Instruction Files

Each agentic coding CLI has its own instruction file conventions. To prevent confusion and incorrect behavior, agents MUST only read their designated files and IGNORE files meant for other agents.

### Instruction File Reference

| Agent | Read These Files | IGNORE These Files/Folders |
|-------|------------------|---------------------------|
| **Claude Code** | `AGENTS.md`, `CLAUDE.md`, `.claude/` | `.github/prompts/`, `.opencode/` |
| **OpenCode** | `AGENTS.md`, `.opencode/` | `.claude/`, `CLAUDE.md`, `~/.claude/`, `.github/prompts/` |
| **GitHub Copilot** | `AGENTS.md` (read natively), `.github/copilot-instructions.md`, `.github/prompts/`, `.github/instructions/` | `.claude/`, `CLAUDE.md`, `.opencode/` |
| **IntelliJ** | `AGENTS.md`, `.github/copilot-instructions.md` (Copilot plugin) | `.claude/`, `CLAUDE.md`, `.opencode/` |

### Important

- **`AGENTS.md` is the universal instruction file** - All agents must read this file first as the single source of truth for project guidelines.
- **Agent-specific files contain tool-specific configurations** - These may include tool names, model settings, or commands unique to that agent.
- **Reading another agent's files causes incorrect behavior** - For example, using the wrong tools or following inapplicable instructions.
- **OpenCode users**: To prevent OpenCode from reading Claude Code files as fallbacks, set:
  ```bash
  export OPENCODE_DISABLE_CLAUDE_CODE=1
  ```

---

## Project Facts

| Aspect | Value |
|--------|-------|
| Language | Java 17 |
| Framework | Spring Boot 4.2.0 (Spring Framework 7), Spring MVC |
| Package Manager | Maven 3 (Nexus `efxmaven` mirror) |
| Testing | JUnit 5 with Spring Boot Test (`spring-boot-starter-webmvc-test`) |
| Linting | None configured |
| CI/CD | GitHub Actions (`OKF Guardrails` workflow) |
| Knowledge source | `Equifax/okf-test` (OKF v0.2 bundle) |

## Architecture

```
src/main/java/com/example/creditprofile/    # Application code (CreditProfileApplication)
src/test/java/com/example/creditprofile/    # Tests
scripts/okf-guardrail-check.sh              # OKF guardrail gate
.githooks/pre-commit                        # Runs the gate before each commit
.github/workflows/okf-guardrails.yml        # Runs the gate on pull requests
```

## Development Commands

```bash
# Build and run all tests
mvn -B verify

# Run tests only
mvn -B test

# Run one test class
mvn -B -Dtest=CreditProfileApplicationTests test

# Run the application
mvn -B spring-boot:run

# OKF guardrail gate
scripts/okf-guardrail-check.sh
```
