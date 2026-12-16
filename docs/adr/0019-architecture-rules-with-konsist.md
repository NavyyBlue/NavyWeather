# ADR-0019: Architecture rules with Konsist in a JVM-only module

- **Status:** Accepted
- **Date:** 2026-12-16
- **Phase:** 5 — Quality and documentation (`phase-5-quality-documentation`)

## Context

[ADR-0002](0002-clean-architecture-layers-as-packages.md) keeps the layers of a feature as packages, so the compiler does not stop `domain` from importing `data`. It accepted that risk on the condition that tests would enforce the boundaries. The rules must cover common, Android and iOS source sets, apply to new features without being edited, and run with the commands developers already use.

## Decision

Write the rules as tests with **Konsist** in `:architecture-tests`, a multiplatform module with only the `jvm()` target and only test sources. `domain` is checked against an allow list; `data` and `presentation` against deny lists.

Two safeguards keep the rules from passing without checking anything:

- Every rule fails when it matches no code. Konsist passes an empty selection.
- The source and build files of every module are inputs of the test task. The module does not depend on them, so Gradle would otherwise reuse the last result after a change elsewhere.

## Alternatives considered

| Option | Why it was not chosen |
|---|---|
| Per-layer submodules | The compiler would enforce the layers, at the build cost explained in ADR-0002. |
| ArchUnit | Reads JVM bytecode, so it does not see iOS source sets, and loses Kotlin concepts such as `internal` and `sealed`. |
| A Gradle check of the dependency graph | Covers modules but not layers. |
| Custom detekt or lint rules | Meant for problems inside one file; relations between layers need much more code. |
| The rules inside `shared` | Mixes rules about the project with tests of the composition root, and compiles every feature before running. |

## Consequences

- Positive: an architecture violation fails `./gradlew jvmTest` and `./gradlew allTests`, naming the file and the ADR behind the rule.
- Positive: a new feature is covered as soon as its folder exists, and must have every layer.
- Positive: a library added in the future is rejected in `domain` by default.
- Negative: Konsist reads source, not resolved types. Names written in full are searched in the text, but a forbidden type reached through a type alias or an inferred type is not seen.
- Negative: Konsist bundles a Kotlin compiler, so a Kotlin upgrade may need a Konsist upgrade. It is isolated in one test module and not shipped.
