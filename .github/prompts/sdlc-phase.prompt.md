---
description: Run an AI SDLC golden workflow for a roadmap phase, driven by the okf-test bundle
agent: agent
---

Run golden workflow `${input:workflow:story-design}` for phase `${input:phase:1}`.

Follow `../okf-test/prompts/run-workflow.md` and `../okf-test/prompts/phase-${input:phase:1}.md` exactly. If `../okf-test` is missing, stop and report. Use the `dev-sdlc-workflow-orchestrator` agent. Stop at every human gate.
