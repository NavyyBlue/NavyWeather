# 🌦️ NavyWeather

A weather app for **Android and iOS** built with **Kotlin Multiplatform** and **Compose Multiplatform**.

The project is a technical challenge on KMP architecture: the goal is not only a working app, but a codebase where every architectural and technical decision is justified, specified and tested.

---

## What the app does

| Feature | Description |
|---|---|
| **Favorite places** | Home screen with the places you saved and their current temperature |
| **City search** | Find any city by name, in your language |
| **Weather forecast** | Current conditions and the next 7 days, available offline |

Weather data comes from [Open-Meteo](https://open-meteo.com/) (free, no API key), so the project builds and runs without any secrets.

## Architecture at a glance

```mermaid
graph TD
    androidApp --> shared
    iosApp --> shared
    shared --> features["feature:* (search, forecast, favorites)"]
    features --> core["core:* (common, mvi, network, database, datastore, weather, designsystem, navigation)"]
```

- **Feature-based multi-module**: one module per feature; a feature never depends on another feature.
- **Clean Architecture**: `domain`, `data` and `presentation` layers inside each feature, with boundaries [enforced by tests](docs/architecture.md#enforced-rules).
- **MVI** presentation: immutable state, sealed intents, a pure reducer and one-shot effects.
- **Offline-first** data: the local database is the single source of truth; the network only refreshes it.

The module structure, layers, MVI contract and the rules that enforce them are described in [docs/architecture.md](docs/architecture.md), and every architectural decision has its own record in [docs/adr](docs/adr/README.md).

## Library justification

| Area | Selected libraries | What it is for | Why it was chosen over the alternatives |
|---|---|---|---|
| **Network (REST)** | **Ktor Client 3** (core, content negotiation, logging; **OkHttp** engine on Android, **Darwin** on iOS) + **kotlinx.serialization** | Coroutine-based HTTP client with the same code in `commonMain`. Each platform uses its native engine; Darwin uses `NSURLSession` and respects iOS network settings. kotlinx.serialization turns JSON into DTOs. | **Retrofit** is not multiplatform: it would mean two clients behind an interface, which is what KMP avoids. **Apollo** only fits GraphQL (Open-Meteo is REST). **Ktorfit** adds Retrofit-style annotations but brings KSP and one more dependency for a few endpoints. kotlinx.serialization does not use reflection, so it works on Kotlin/Native, unlike Gson or Moshi. Ktor's `MockEngine` tests data sources without a network. See [ADR-0008](docs/adr/0008-ktor-client-with-native-engines.md). |
| **Local database** | **Room KMP** + **bundled SQLite** + **KSP**, plus **DataStore Preferences** | Room stores the offline forecast cache and favorites, with DAOs that return reactive `Flow`s. Bundled SQLite ships the same SQLite version on both platforms. DataStore keeps key-value preferences such as the temperature unit. | **SQLDelight** is the strongest alternative: longer KMP history and very type-safe SQL-first approach. Room was chosen because it is stable on KMP, maintained by Google, its API is already known to Android developers, and KSP validates queries at compile time. Bundled SQLite avoids differences with the system SQLite on iOS. **Realm Kotlin** is deprecated. A table for two or three preferences would be overkill, hence DataStore. See [ADR-0009](docs/adr/0009-room-kmp-with-bundled-sqlite.md), [ADR-0010](docs/adr/0010-datastore-for-preferences.md). |
| **UI, Material and navigation** | **Compose Multiplatform** + **Material 3 Expressive** + **MaterialKolor** + **Navigation Compose** (type-safe `@Serializable` routes) + **Compose Resources** + **lifecycle-viewmodel-compose** | One declarative UI for Android and iOS, with a shared design system. Navigation is type-safe: route arguments are checked at compile time. Compose Resources shares strings and images. MaterialKolor generates the full color scheme from one brand seed color. | **Native UI** (Compose + SwiftUI) feels more native on iOS but doubles the UI code, and the challenge asks to reuse UI. Compose Multiplatform is stable for iOS. **Navigation Compose** is the official, stable option; **Voyager** and **Decompose** bring their own lifecycle model and learning curve; **Navigation 3** is promising but its multiplatform support is still recent. **Material Theme Builder** would export static colors; MaterialKolor computes them from the seed, so a brand change is one line. See [ADR-0006](docs/adr/0006-material-3-expressive-pre-release.md), [ADR-0013](docs/adr/0013-brand-color-scheme-from-one-seed.md). |
| **Dependency injection** | **Koin 4** (core, compose, compose-viewmodel) | Creates and scopes HTTP clients, DAOs, repositories, use cases and ViewModels. Each feature exposes one module; `shared` assembles them. | No code generation, so no extra KSP time, which is noticeable in KMP. The most mature option in KMP, with direct ViewModel support in Compose. Its weak spot (graph errors at runtime) is covered by a `verify()` test of the whole graph. **kotlin-inject** and **Metro** check the graph at compile time but add code generation and complexity. **Kodein** has a smaller community. See [ADR-0011](docs/adr/0011-koin-for-dependency-injection.md). |
| **Tests** | **kotlin.test**, **kotlinx-coroutines-test**, **Turbine**, **Mokkery**, **Compose UI Test**, **Ktor MockEngine**, in-memory Room, **Konsist** | Assertions written once and run on the JVM and iOS; virtual time for coroutines; step-by-step `Flow` assertions; mocks; UI tests from common code; architecture rules as tests. | **MockK** and **Mockito** rely on JVM reflection and do not run on Kotlin/Native; **Mokkery** is a compiler plugin that works on every target. Fakes are preferred for repositories (less brittle); Mokkery is used where a single stub is enough. **Turbine** avoids manual `delay`/`collect` and flaky tests. Reducers are pure functions tested with plain assertions. **Konsist** gives the layer guarantees that per-layer submodules would have given. See [ADR-0005](docs/adr/0005-jvm-target-as-test-host.md), [ADR-0019](docs/adr/0019-architecture-rules-with-konsist.md). |

Every version is pinned in the [version catalog](gradle/libs.versions.toml). Supporting libraries, the pre-release policy for Material 3 and the toolchain are in [docs/tech-stack.md](docs/tech-stack.md).

## How this project is built

The project is **spec-driven**, using [OpenSpec](https://github.com/Fission-AI/OpenSpec):

1. Each phase starts as an **OpenSpec change** (`openspec/changes/`): proposal, spec deltas with `GIVEN / WHEN / THEN` scenarios, design and tasks.
2. The change is implemented in its own **pull request**, with tests running on the JVM and the iOS simulator.
3. Once verified, the change is archived and its requirements become part of the living specs in `openspec/specs/`.
4. Architectural decisions are recorded as **ADRs** in [`docs/adr/`](docs/adr/README.md), and each phase is documented in `docs/phases/`.

The workflow itself is described in [Phase 0](docs/phases/phase-0-spec-tooling.md).

## Getting started

Requirements: JDK 25, the Android SDK (platform 37) with `sdk.dir` in `local.properties`, and Xcode with an iOS simulator for iOS tests.

Run every shared test on the JVM and the iOS simulator, plus the architecture rules:
```bash
./gradlew allTests
```

Run them on the JVM only, without a simulator (fastest):
```bash
./gradlew jvmTest
```

Run only the architecture rules:
```bash
./gradlew :architecture-tests:jvmTest
```

Install and open the Android app on a connected device or emulator:
```bash
./gradlew :androidApp:installDebug
```

Run the iOS app: open `iosApp/iosApp.xcodeproj` in Xcode, pick the `NavyWeather` scheme and a simulator, and press Run. The build phase compiles the shared Kotlin code through Gradle.

## Roadmap

| Phase | Scope | Status |
|---|---|---|
| 0. [Spec tooling](docs/phases/phase-0-spec-tooling.md) | OpenSpec setup, AI agent commands, ADR process | Done |
| 1. [Build foundation](docs/phases/phase-1-build-foundation.md) | Gradle setup, version catalog, convention plugins, base core modules, architecture docs | Done |
| 2. [Core infrastructure](docs/phases/phase-2-core-infrastructure.md) | Network, local database, preferences, shared weather data source, design system | Done |
| 3. [Favorite places and app shell](docs/phases/phase-3-favorites-app-shell.md) | Favorites feature end to end, Android and iOS apps, navigation and DI wiring | Done |
| 4. [Search and forecast](docs/phases/phase-4-search-forecast.md) | City search and the offline-first weather forecast | Done |
| 5. [Quality and documentation](docs/phases/phase-5-quality-documentation.md) | Architecture tests, final documentation and AI usage report | Done |

## Challenge checklist

| Requirement | Where it is met |
|---|---|
| Feature-based multi-module | [`feature/`](feature) and [`core/`](core); [module topology](docs/architecture.md#module-topology) |
| Clean Architecture, with packages or submodules justified | [Layers as packages](docs/architecture.md#clean-architecture-packages-not-submodules), [ADR-0002](docs/adr/0002-clean-architecture-layers-as-packages.md), enforced by [`architecture-tests`](architecture-tests) |
| Repository, use cases, MVVM or MVI | [Patterns](docs/architecture.md#patterns); MVI in [`core/mvi`](core/mvi) and [ADR-0003](docs/adr/0003-in-house-mvi-contract.md) |
| REST network | [`core/network`](core/network), [`core/weather`](core/weather), and geocoding in [`feature/search`](feature/search) |
| Local persistence and offline support | [`core/database`](core/database), [`core/datastore`](core/datastore), [ADR-0012](docs/adr/0012-offline-first-single-source-of-truth.md) |
| Shared Material UI and navigation | [`core/designsystem`](core/designsystem), [`core/navigation`](core/navigation), [`shared`](shared) |
| Dependency injection | One Koin module per feature, assembled in [`shared`](shared) and verified by a test |
| Unit, async and UI tests | `commonTest` in every module with logic, run on the JVM and the iOS simulator |
| AI across the project | [docs/ai-usage.md](docs/ai-usage.md) |
| **Deliverable 1:** repository that builds for Android and iOS | This repository; see [Getting started](#getting-started) |
| **Deliverable 2:** version catalog | [`gradle/libs.versions.toml`](gradle/libs.versions.toml) |
| **Deliverable 3:** README with table, topology and test instructions | [Library justification](#library-justification), [Architecture at a glance](#architecture-at-a-glance), [Getting started](#getting-started) |
| **Deliverable 4 (bonus):** integration flow through every layer | Saving a place: `ToggleFavoriteUseCase` writes it to Room, a `Flow` brings it back, and the Material 3 favorites list shows it. Covered end to end by [`AppNavigationTest`](shared/src/jvmTest/kotlin/com/navyblue/navyweather/shared/AppNavigationTest.kt) |
