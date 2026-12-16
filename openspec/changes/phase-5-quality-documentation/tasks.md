# Tasks

## 1. Architecture test module

- [ ] 1.1 Create `:architecture-tests` (KMP, `jvm()` only, Konsist) with every module's sources and build files as test inputs, and register it in `settings.gradle.kts`; verify `./gradlew jvmTest` and `./gradlew allTests` both run it, and that it runs again after editing only a feature file (specs/build-system)
- [ ] 1.2 Add the helper that fails a rule with an empty scope; verify with a test that a filter matching nothing fails with the rule's name (specs/architecture-rules)

## 2. Rules

- [ ] 2.1 Add `ModuleBoundariesTest` (imports and build files); verify it passes on the current code (specs/architecture-rules)
- [ ] 2.2 Add `LayerBoundariesTest` (domain allow list, data, presentation and navigation rules, fully qualified references); verify it passes on the current code (specs/architecture-rules)
- [ ] 2.3 Add `ConventionsTest` and `MviContractTest`; verify they pass on the current code (specs/architecture-rules)
- [ ] 2.4 Break each rule once on purpose, confirm it fails naming the offending file or declaration, revert, and record the results in the phase document (specs/architecture-rules)

## 3. Decisions and documentation

- [ ] 3.1 Write ADR 0019 (architecture rules with Konsist in a JVM-only module) and add it to `docs/adr/README.md`
- [ ] 3.2 Update `docs/architecture.md` (module list, rules table, remove the Phase 5 marker) and `docs/tech-stack.md` (link to the README table)
- [ ] 3.3 Complete the README: full justification table, challenge checklist with links, and architecture test command; verify every relative link in the README and `docs/` resolves
- [ ] 3.4 Write `docs/ai-usage.md` from the repository's history, and have the author review it and provide or decline the productivity estimate
- [ ] 3.5 Write `docs/phases/phase-5-quality-documentation.md` and update the README roadmap

## 4. Integration check

- [ ] 4.1 Run `./gradlew allTests` (JVM and iOS simulator), build the Android debug and release apps and the iOS app, and verify `openspec validate --changes --strict` passes
- [ ] 4.2 From a fresh clone, follow the README instructions to build and test; verify nothing is missing
