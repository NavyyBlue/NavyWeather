# Proposal

## Why

The app is complete, but two promises are still open. The architecture documents say the layer and module boundaries are enforced by tests, and today only code review enforces them: nothing fails if `domain` imports Ktor. The challenge also asks for deliverables that are missing or only linked: the full library justification table in the README, and a report of how AI was used. This phase closes both, so the project can be submitted.

## What Changes

- `architecture-tests`, a new JVM-only test module with Konsist rules for:
  - Module boundaries: no feature depends on another feature, and no core module depends on a feature or on `shared`.
  - Layer boundaries inside each feature: what `domain`, `data`, `presentation` and `navigation` may use.
  - Conventions the documents already state: use cases expose one `invoke`, repository implementations and DTOs stay internal to their module, and every screen has an immutable state, sealed intents and effects, and a reducer without coroutines or dependencies.
- The rules run as part of `./gradlew allTests` and `./gradlew jvmTest`, and run again whenever the source of any module changes.
- README as the submission document: the complete justification table (area, libraries, purpose, reason versus alternatives), the module diagram, how to build and test, and a table that maps each challenge requirement to where it is met.
- `docs/ai-usage.md`, the AI usage report: tools and why each was chosen, how AI took part in each phase, what was accepted, corrected or decided by the author, how the output was validated, and its effect on speed and quality.
- ADR 0019, the architecture, tech stack and phase documents, and the README roadmap.

No production behavior changes. The current code already follows every proposed rule; if a rule finds a violation during implementation, the code is fixed, not the rule.

Out of scope:
- Continuous integration (GitHub Actions). Tests keep running locally; a pipeline with a macOS runner deserves its own change.
- Style and formatting tools (ktlint, detekt) and coverage reports.
- New app features.

## Capabilities

### New Capabilities
- `architecture-rules`: the module, layer and convention rules that the build verifies, and how a violation is reported.

### Modified Capabilities
- `build-system`: the test commands also run the architecture rules, on the JVM only.

## Impact

- New module `:architecture-tests`, registered in `settings.gradle.kts`. It has no production code and nothing depends on it.
- First use of Konsist, already pinned in the catalog (0.18.1). It is a test-only dependency and is not shipped.
- New docs: `docs/adr/0019`, `docs/ai-usage.md` and `docs/phases/phase-5-quality-documentation.md`. Updated: `README.md`, `docs/architecture.md`, `docs/tech-stack.md`, `docs/adr/README.md`.
