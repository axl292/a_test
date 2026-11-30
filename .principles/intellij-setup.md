# IntelliJ Setup

## What's here

- `.idea/scopes/SDLC_Principles.xml`: shared scope "SDLC Principles" covering `AGENTS.md`, `CLAUDE.md` and `.principles/`.
- `.idea/runConfigurations/SDLC_Instrument.xml` and `SDLC_Diagnostics.xml`: run configurations that launch the instrumentation and diagnostics skills.

## Using the shared scope

Open Search Everywhere (double Shift), choose the scope dropdown and select **SDLC Principles** to search only the agent guidance files.

## Running instrumentation from the IDE

Run `SDLC: Instrument Project` or `SDLC: Run Diagnostics` from the run configuration dropdown. They detect the project shape and launch an available headless agent CLI, or print the prompt to paste into your AI chat.

For anything beyond IDE-specific setup, see [AGENTS.md](../AGENTS.md).
