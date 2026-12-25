# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project

Call Blocker: a small Android app (Kotlin, single `app` module, package `com.tk.callblocker`, minSdk 29 / target 36, as Google Play requires for new apps) that rejects incoming calls from numbers not in the user's contacts. Unit tests live in `app/src/test` (JUnit 5, MockK, Turbine, coroutines-test); CI is only a CodeQL workflow (`.github/workflows/codeql.yml`). The coding rules for this repo are the `rule-*` skills in `.claude/skills/`, installed with `npx @thallyssonklein/rules install kotlin-mobile` and loaded by description.

## Commands

Run from the repo root (`local.properties` holds the Android SDK path). After any change, always load the `rule-verify-after-edit` skill and run in this order:

- `./gradlew ktlintFormat` — format
- `./gradlew detekt lintDebug` — static analysis
- `./gradlew testDebugUnitTest` — unit tests
- `./gradlew build` — full build; also runs ktlint, detekt, lint, tests and `koverVerify` (80% line/branch/instruction)
- `./gradlew installDebug` — install on a connected device/emulator
- `./gradlew koverHtmlReportDebug` — coverage report in `app/build/reports/kover/htmlDebug`
- `./gradlew bundleRelease` — signed AAB for Google Play in `app/build/outputs/bundle/release`. It is signed only when the gitignored `keystore.properties` (keys `storeFile`, `storePassword`, `keyAlias`, `keyPassword`) points at the upload key; without it the release build is unsigned

Dependency and plugin versions live only in `gradle/libs.versions.toml`.

## Architecture

Layers (package `com.tk.callblocker`), dependencies pointing inward: `ui` -> `domain` <- `data`.

- `domain`: plain Kotlin, no `android.*`. Interfaces (`BlockingSettings`, `BlockedCallLog`, `ContactsChecker`, `ContactsPermission`, `CallScreeningRole`, `BackgroundRestriction`), `CallScreener` (decides allow/block: blocking disabled, missing number, number in contacts, missing contacts permission or a failed/slow lookup all allow the call; only a number outside the contacts is blocked) and `RecordBlockedCallUseCase`.
- `data`: `KeyValueBlockingSettings` and `KeyValueBlockedCallLog` (JSON array via `BlockedCallJsonCodec`, newest first, capped at 200 entries, guarded by a `Mutex`) on top of the `KeyValueStore` interface. `data/platform` holds the Android adapters (`SharedPreferences`, `ContentResolver` + `ContactsContract.PhoneLookup`, `RoleManager`, `ActivityManager`, permission check); they are excluded from Kover and need `androidTest` coverage.
- `ui/main` and `ui/logs`: ViewBinding Activities, `ViewModel`s exposing `StateFlow<UiState>` (and a one-shot `events` flow on the main screen), `BlockedCallAdapter` (`ListAdapter`).
- `CallBlockerService` is the `CallScreeningService` (`BIND_SCREENING_SERVICE`). It launches on the application scope, asks `CallScreener` for a decision, responds and then records blocked calls. Outgoing calls are allowed without a lookup. It only works once the app holds `RoleManager.ROLE_CALL_SCREENING`, which `MainActivity` requests along with `READ_CONTACTS`.
- `di/AppContainer` is the manual composition root, created lazily by `CallBlockerApplication` and reached with `Context.appContainer()`. Dispatchers are injected through `DispatcherProvider`.
- Logging uses Timber with a `[ClassName]` prefix; never log phone numbers. A `DebugTree` is planted only in debug builds. There are no metrics.
- Nothing may leave the device: there is no INTERNET permission, and backup and device transfer are off (`allowBackup="false"` plus `res/xml/data_extraction_rules.xml`). The store listing, the Data safety form and `docs/privacy-policy.html` promise this.
- User-facing strings live in `res/values/strings.xml` (English, also the fallback for every untranslated language) and `res/values-pt/strings.xml` (Portuguese); add every new string to both. Dimensions and colors live in `dimens.xml` / `colors.xml`.
