# architecture-rules Specification

## Purpose
Defines the boundaries between modules and layers, and the conventions every feature follows, that the build checks so the architecture does not depend on code review.

## Requirements

### Requirement: Features are independent of each other
The build SHALL fail when a feature module uses code from another feature module or declares a dependency on it. It SHALL also fail when a core module uses or declares a dependency on a feature module or on the composition root.

#### Scenario: Feature uses another feature
- **WHEN** code in the search feature uses a type from the forecast feature
- **THEN** the architecture tests fail and name the offending file

#### Scenario: Dependency declared but not used yet
- **WHEN** the build file of one feature declares a dependency on another feature
- **THEN** the architecture tests fail even if no code uses it

#### Scenario: Core depends on a feature
- **WHEN** a core module uses code from a feature
- **THEN** the architecture tests fail and name the offending file

### Requirement: The domain layer is isolated
The domain layer of a feature SHALL use only the Kotlin standard library, coroutines, date and time types, the shared result and language contracts, the user preferences contract, and its own domain types. Anything else SHALL fail the build, including libraries added in the future.

#### Scenario: Domain uses a framework
- **WHEN** a use case uses the HTTP client, the database or a UI type
- **THEN** the architecture tests fail and name the offending file

#### Scenario: Domain uses another layer
- **WHEN** a domain type uses a type from the data or presentation layer of its feature
- **THEN** the architecture tests fail and name the offending file

#### Scenario: New library
- **WHEN** a library that is not on the allowed list is added to a feature and used in its domain layer
- **THEN** the architecture tests fail without any rule being edited

### Requirement: Data and presentation do not know each other
The data layer SHALL NOT use the presentation layer or UI libraries. The presentation layer SHALL reach business logic only through use cases: it SHALL NOT use the data layer, repositories of its feature, the network client or the database.

#### Scenario: Screen logic skips the use cases
- **WHEN** a ViewModel uses a repository of its feature directly
- **THEN** the architecture tests fail and name the offending file

#### Scenario: Storage model reaches the screen
- **WHEN** a screen uses a database entity or a network response type
- **THEN** the architecture tests fail and name the offending file

### Requirement: Implementation details stay inside their module
Repository implementations and network response types of a feature SHALL NOT be visible to other modules, and each repository implementation SHALL implement a contract declared in the domain layer.

#### Scenario: Public implementation
- **WHEN** a repository implementation is declared visible to other modules
- **THEN** the architecture tests fail and name it

### Requirement: Business actions and screens follow one shape
Each use case SHALL expose exactly one public operation. Each screen's state SHALL be immutable, its intents and effects SHALL be closed sets, and its reducer SHALL be free of coroutines, injected dependencies and mutable state.

#### Scenario: Use case with two operations
- **WHEN** a use case exposes a second public operation
- **THEN** the architecture tests fail and name it

#### Scenario: Mutable screen state
- **WHEN** a screen state declares a property that can be reassigned
- **THEN** the architecture tests fail and name it

#### Scenario: Reducer with side effects
- **WHEN** a reducer starts a coroutine or receives a dependency
- **THEN** the architecture tests fail and name it

### Requirement: Rules cannot pass without checking anything
Every rule SHALL fail when it finds no code to check, so a renamed package or module cannot disable it silently.

#### Scenario: Package renamed
- **WHEN** the domain packages are renamed and a rule no longer matches any file
- **THEN** that rule fails and says that it matched nothing

#### Scenario: New feature
- **WHEN** a new feature module is added with the standard packages
- **THEN** every rule applies to it without editing the rules
