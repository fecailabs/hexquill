# Contributing to hexquill

Thanks for helping extend hexquill, a suite of original Burp Suite extensions.

## Layout

This is a Gradle multi-project build. Each extension is a module (for example `charwarp`) with:

- a `core` package holding pure, unit-tested vulnerability logic, and
- a thin `scan`/UI layer bound to the Montoya API.

## Build and test

```bash
./gradlew build
./gradlew :<module>:test
```

## Guidelines

- Keep platform-independent logic in `core` and cover it with JUnit tests.
- Target the current Montoya API and avoid deprecated interfaces.
- One extension per module; keep modules independent.
- Write clear, imperative commit messages.

## Adding a new extension

1. Create a module directory and add it to `settings.gradle.kts`.
2. Implement the `core` logic with tests first.
3. Add the `BurpExtension` entry point and register the scan check or UI.
4. Open a pull request describing the attack class and the detection approach.

## Scope and responsible use

These extensions are for authorised security testing only. Contributions that exist solely to attack systems you do not own will not be accepted.
