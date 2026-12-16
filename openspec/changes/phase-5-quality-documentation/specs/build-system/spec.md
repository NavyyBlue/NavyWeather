# Spec Delta

## MODIFIED Requirements

### Requirement: Shared tests run on the JVM and on the iOS simulator
Tests written once in shared test sources SHALL run on a JVM host without an emulator and on the iOS simulator; the JVM target SHALL exist only to run tests and SHALL NOT be shipped. The same commands SHALL also run the architecture rules, once, on the JVM, and SHALL check them again whenever the source or build file of any module changes.

#### Scenario: Run all tests
- **WHEN** a developer runs `./gradlew allTests` on a Mac with an iOS simulator available
- **THEN** every shared test runs on the JVM and on the iOS simulator, the architecture rules run on the JVM, and the build fails if any of them fails

#### Scenario: Fast feedback
- **WHEN** a developer runs `./gradlew jvmTest`
- **THEN** shared tests and architecture rules run on the JVM only, without starting an emulator or simulator

#### Scenario: Violation in another module
- **WHEN** the architecture rules have passed and then only a feature's source changes, breaking a rule
- **THEN** the next test run checks the rules again and fails, instead of reusing the previous result
