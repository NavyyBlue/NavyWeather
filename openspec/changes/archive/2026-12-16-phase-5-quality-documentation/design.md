# Design

## Context

The layers of a feature are packages in one module ([ADR-0002](../../../../docs/adr/0002-clean-architecture-layers-as-packages.md)), so the compiler does not stop `domain` from importing `data`. That ADR accepted the risk on the condition that architecture tests would cover it in this phase. See proposal.md for the motivation and the specs for the requirements.

Before writing this design, Konsist 0.18.1 was tried on the current code:
- It parses every production source set (common, Android, iOS, JVM) of every module with Kotlin 2.4.21.
- The domain rule passes today, and fails after adding a Ktor import to a use case.
- **A rule whose filter matches nothing passes.** Konsist does not report it.
- **Gradle skips the rules when only another module changes.** The test task has no dependency on that source, so it is up to date and the violation is not seen. Declaring the sources as task inputs fixes it.

The last two would make the rules look green without protecting anything, so the design handles both.

## Goals / Non-Goals

**Goals:**
- Every boundary described in `docs/architecture.md` is either enforced by a test or by the compiler.
- A new feature is covered without touching the rules.
- A reviewer can check every requirement of the challenge starting from the README.

**Non-Goals:**
- Continuous integration, style checks and coverage.
- Rules for matters of taste (file length, naming of private members).

## Decisions

| ADR | Decision |
|---|---|
| [0019](../../../../docs/adr/0019-architecture-rules-with-konsist.md) | Architecture rules with Konsist in a dedicated JVM-only module |

### `:architecture-tests`

- A Kotlin Multiplatform module with only the `jvm()` target and only `jvmTest` sources. This gives it the `jvmTest` and `allTests` tasks every other module has, so the existing commands include it with no extra wiring. It does not use `navyweather.kmp.library`, because that adds the Android and iOS targets it does not need.
- The test task declares every module's `src/**/*.kt` and `build.gradle.kts` as inputs, with relative paths.
- Alternatives:
  - Rules inside `shared`: mixes rules about the whole project with tests of the composition root, and compiles every feature before running.
  - A Gradle check on the dependency graph only: covers modules but not layers.
  - ArchUnit: reads JVM bytecode, so it cannot see iOS source sets and loses Kotlin concepts such as `internal` and `sealed`.

### Rules

| Test class | Rules |
|---|---|
| `ModuleBoundariesTest` | Feature → feature and core → feature/`shared`, by imports and by `project(...)` or `projects...` dependencies in build files |
| `LayerBoundariesTest` | Every feature has every layer and no code outside them; `domain` by allow list; `data` and `presentation` by deny list; `navigation` uses only `presentation` and the route contracts |
| `ConventionsTest` | Use cases with one public `invoke`; everything in `data` internal; repositories implement a domain interface |
| `MviContractTest` | States are data classes with only `val`; intents and effects are sealed; reducers are objects without coroutine imports or `var` |

- **`domain` uses an allow list**, so an unknown library fails by default. Allowed: `kotlin.*`, `kotlinx.coroutines.*`, `kotlinx.datetime.*`, `core.common.*`, the domain package of the same feature, and from `core:datastore` only `UserPreferencesRepository` and `TemperatureUnit`. Those two are a contract and an enum; the DataStore implementation stays out.
- `data` and `presentation` use deny lists, because they legitimately depend on many libraries.
- `di` is exempt: wiring the layers together is its job.
- Every rule goes through a helper that first asserts its scope is not empty, with a message naming the rule.
- Layers are matched by package pattern (`..feature.<name>.domain..`), never by feature name.

### Documentation

- **README**: the justification table moves in complete, because the challenge asks for it there. `docs/tech-stack.md` keeps the longer reasoning (cross-cutting libraries, pre-release policy, toolchain) and links to the README table, so the table exists only once.
- **Challenge checklist** in the README: each requirement and deliverable with a link to the code or document that meets it. The bonus integration flow is saving a place as a favorite: use case → Room → `Flow` → Material 3 list.
- **`docs/ai-usage.md`** answers the three points of the challenge: use per phase, tools with their justification, and effect on speed and quality.
  - Facts come from this repository: pull requests, specs, ADRs, phase documents and their "bugs found" sections.
  - It separates what the AI proposed from what the author decided or corrected.
  - It contains no time-saving figure unless the author provides it, and then it is labeled as the author's estimate.
  - The author reviews it before merge, because it speaks in their name.

## Risks / Trade-offs

- [Konsist reads source, not resolved types: a fully qualified reference without an import is not seen] → the rules also search the text of layer files for the forbidden package names, ignoring imports already reported. A dependency on a feature is caught in the build file either way.
- [Konsist is pre-1.0 and bundles its own Kotlin compiler, so a Kotlin upgrade can break parsing] → it is test-only and isolated in one module; the version is pinned.
- [Rules can become an obstacle] → each failure message states the rule and links to the ADR behind it. Changing a rule requires changing the spec.

## Open Questions

- None.
