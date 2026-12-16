# Phase 5 — Quality and documentation

**OpenSpec change:** [`phase-5-quality-documentation`](../../openspec/changes/archive/2026-12-16-phase-5-quality-documentation/) (archived; requirements now in [`openspec/specs/`](../../openspec/specs/))
**Capabilities:** `architecture-rules` (new), `build-system` (changed)
**ADRs:** [0019](../adr/0019-architecture-rules-with-konsist.md)

## Goal

Make the architecture enforce itself, and leave the repository ready to be reviewed from its README.

## What this phase delivers

| Part | Delivered |
|---|---|
| `architecture-tests` | 17 rules with Konsist on module boundaries, layers, conventions and the MVI contract; they run with `jvmTest` and `allTests`, and again whenever any module changes |
| README | Complete library justification table, test commands and challenge checklist |
| [AI usage report](../ai-usage.md) | Tools, use in each phase, author decisions, defects found, effect on speed and quality |
| Docs | ADR 0019, enforced rules in the architecture document, tech stack corrected, this document |

No production code changed: it already followed every rule.

## Key decisions

- **Konsist in its own JVM-only module** ([ADR-0019](../adr/0019-architecture-rules-with-konsist.md)).
- **An allow list for `domain`**: a library nobody considered is rejected by default.
- **A rule that matches nothing fails**, so renaming a package cannot turn it off.
- **Every module's source is an input of the rules**, so Gradle does not reuse an old result.

## Problems found while testing

- **Rules that could not fail.** Konsist passes a rule whose selection is empty, and Gradle skipped the rules when only another module had changed. Both are covered now.
- **Generic parents.** Konsist reports `Reducer<SearchState, SearchIntent>` as the parent's name, so the reducer rule matched nothing. The empty-selection check caught it on the first run.
- **Wildcard imports.** Konsist drops the `.*`, so a screen importing `core.datastore.*` was accepted. Found by breaking the rules on purpose.

## Tests added

157 tests on the JVM and 130 on the iOS simulator across all modules. The 20 new ones run only on the JVM.

| Test | Verifies |
|---|---|
| `ModuleBoundariesTest` | No feature or core module uses a feature or `shared`, in code or in build files |
| `LayerBoundariesTest` | Every feature file is in a known layer and every feature has every layer; what `domain`, `data`, `presentation` and `navigation` may use, including names written without an import |
| `ConventionsTest` | One operation per use case; the data layer is internal; repositories implement a domain contract |
| `MviContractTest` | Every feature has the five MVI pieces; ViewModels are MVI stores; immutable states; sealed intents and effects; pure reducers |
| `ArchitectureRuleTest` | An empty rule fails with its name; a broken rule lists every violation and its ADR |

### Every rule was broken on purpose

36 violations were added one at a time to a temporary copy. Each one failed the expected rule and named the file or declaration; the unmodified code passes.

| Rules | Violations tried |
|---|---|
| Modules | Feature → feature (import, full name, build file), feature → `shared`, core → feature (import, type-safe accessor in the build file) |
| `domain` | Ktor (import, full name), its `data` layer, an unknown library, the DataStore implementation |
| `data` | `presentation`, Compose |
| `presentation` | Repository (import, wildcard), preferences by wildcard, database entity |
| `navigation` and layers | Navigation → `domain`, code in an unknown package, a renamed layer |
| Conventions | Second operation, wrong name, public repository, public mapper, repository without a contract |
| MVI | `var` in the state (constructor, body), mutable list, state that is not a data class, open intents, open effects, reducer with a coroutine, a dependency or a `var`, ViewModel without MVI, missing reducer |

**Known limit:** Konsist reads source, not resolved types, so a forbidden type reached through a type alias or an inferred type is not detected.

## How to build and test

All shared tests and the architecture rules:
```bash
./gradlew allTests
```

Only the architecture rules:
```bash
./gradlew :architecture-tests:jvmTest
```
