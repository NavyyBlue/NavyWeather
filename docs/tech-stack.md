# Tech stack

Every library is pinned to an exact version in [`gradle/libs.versions.toml`](../gradle/libs.versions.toml), using the latest stable release at the time it was added, with one deliberate exception explained below (Material 3).

## Library justification

The main table (network, local database, UI and navigation, dependency injection and tests) is in the [README](../README.md#library-justification). This document covers the rest of the stack.

## Cross-cutting libraries

| Library | Use | Why |
|---|---|---|
| kotlinx-coroutines | Concurrency in every layer | The Kotlin standard, and the base of Ktor, Room, Flow and MVI. |
| kotlinx-datetime | Forecast dates and times | `java.time` does not exist on iOS. |
| Kermit | Logging | Logcat on Android and OSLog on iOS behind one API. |
| Google Sans Flex | Typeface for every text role | One variable font (SIL OFL 1.1) bundled in `core:designsystem`, so Android and iOS look the same; the typeface Material 3 Expressive is designed with. See [ADR-0018](adr/0018-google-sans-flex-typeface.md). |

## Why a pre-release for Material 3

Recorded in [ADR-0006](adr/0006-material-3-expressive-pre-release.md).

Material 3 Expressive (spring-based motion, `LoadingIndicator`, flexible app bars, button groups, an extended shape scale) **only ships in pre-release builds**. The latest stable Material 3 for Compose Multiplatform predates Expressive and is older than the rest of the Compose 1.12 stack.

| Risk | Mitigation |
|---|---|
| Alpha APIs can change | The exact version is pinned, so nothing changes until the catalog does. The theme and the shared states live in `core:designsystem`; the screens also use Expressive components directly (flexible app bars, toggle buttons), so an API change can reach the three features. |
| Some APIs are experimental | Every use carries an explicit `@OptIn`, visible in code review. |
| Version drift with Compose | `material3 1.12.0-alpha03` is the line aligned with Compose Multiplatform 1.12, and MaterialKolor 5.0.1 is built against it. |

It also requires `compileSdk 37` (`targetSdk` stays at 36). When Expressive reaches a stable release, moving to it is a version change in the catalog.

## Toolchain

| Tool | Version | Note |
|---|---|---|
| Gradle | 9.9.2 | Through the wrapper. |
| JDK for the Gradle daemon | 25 (LTS) | Pinned in `gradle/gradle-daemon-jvm.properties` ([ADR-0007](adr/0007-gradle-daemon-on-jdk-25.md)). Only the build runs on it; app bytecode targets are set by AGP and Kotlin. |
| Kotlin | 2.4.21 | |
| Android Gradle Plugin | 9.5.3 | Multiplatform library plugin for shared modules. |
| Compose Multiplatform | 1.12.2 | |
| Android SDK | compile 37, target 36, min 26 | |
