# analytics-kotlin

Segment analytics library for Kotlin (Android and JVM). Gradle modules: `core` (platform-independent
SDK), `android` (Android plugins and lifecycle), `e2e-cli`, and `samples/*` apps.

## Commands

Run from the repo root with the Gradle wrapper (Java 17; see `.github/workflows/build.yml`):

- Test core: `./gradlew core:test`
- Test android: `./gradlew android:test`
- Test destinations sample: `./gradlew samples:kotlin-android-app-destinations:test`
- Build: `./gradlew assemble`

CI runs those three test modules plus the build. No lint task is configured in CI; none is
documented here.

## Releasing

See `RELEASING.md`. Versions live in `gradle.properties` and `core/Constants.kt`.
