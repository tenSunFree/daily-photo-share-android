# daily-photo-share-android

[![Status](https://img.shields.io/badge/Status-Under%20Development-orange)](#roadmap)
[![Android CI](https://github.com/tenSunFree/daily-photo-share-android/actions/workflows/ci.yml/badge.svg)](https://github.com/tenSunFree/daily-photo-share-android/actions/workflows/ci.yml)
[![Kotlin](https://img.shields.io/badge/Kotlin-2.2.10-7F52FF?logo=kotlin&logoColor=white)](https://kotlinlang.org)
[![Compose](https://img.shields.io/badge/Jetpack%20Compose-BOM%202026.02.01-4285F4?logo=jetpackcompose&logoColor=white)](https://developer.android.com/jetpack/compose)
[![Material 3](https://img.shields.io/badge/UI-Material%203-6750A4?logo=materialdesign&logoColor=white)](https://m3.material.io)
[![AGP](https://img.shields.io/badge/AGP-9.2.1-3DDC84?logo=android&logoColor=white)](https://developer.android.com/build)
[![Gradle](https://img.shields.io/badge/Gradle-9.4.1-02303A?logo=gradle&logoColor=white)](https://gradle.org)
[![minSdk](https://img.shields.io/badge/minSdk-29-3DDC84?logo=android&logoColor=white)](#environment)
[![targetSdk](https://img.shields.io/badge/targetSdk-37-3DDC84?logo=android&logoColor=white)](#environment)
[![Architecture](https://img.shields.io/badge/Architecture-Clean%20%2B%20MVI%20%2B%20Multi--module-4CAF50)](#architecture-decisions)
[![DI](https://img.shields.io/badge/DI-Hilt%202.60.1-1565C0)](#tech-stack)
[![Data](https://img.shields.io/badge/Data-Room%202.8.5%20%2B%20Paging%203-009688)](#tech-stack)
[![Camera](https://img.shields.io/badge/Camera-CameraX%201.6.2-34A853?logo=android&logoColor=white)](#tech-stack)
[![Testing](https://img.shields.io/badge/Testing-Unit%20%2B%20Instrumented-FF9800)](#testing)
[![CodeRabbit Reviews](https://img.shields.io/coderabbit/prs/github/tenSunFree/daily-photo-share-android?labelColor=171717&color=FF570A&label=CodeRabbit+Reviews)](https://coderabbit.ai)
[![Code style](https://img.shields.io/badge/Code%20style-Kotlin%20official-7F52FF?logo=kotlin&logoColor=white)](https://kotlinlang.org/docs/coding-conventions.html)

---

## Introduction

Production-style Android photo workflow app with CameraX capture, automatic date-based MediaStore organization, full device gallery browsing, cross-source multi-selection, and LINE sharing.

The target stack is Kotlin, Jetpack Compose, MVI / UDF, Clean Architecture, Paging 3, Room, Jetpack Glance widgets, multi-module, automated testing, CI/CD, and observability.

This project is for learning and technical practice.

> **Project status:** under development. See [Roadmap](#roadmap) for what is implemented and what is planned.

---

## Concepts

- **Today screen** — the app's daily workspace: it shows the photos captured *by this app* on the calendar date of the device, the time of the last capture, and the most recent share. "Today" is a screen name, not a reference to the project timeline.
- **DailyShare album** — photos captured by this app, stored under `Pictures/DailyShare/<yyyy-MM-dd>/`.
- **Device gallery** — every image on the device that the app has permission to read (camera, screenshots, downloads, chat apps, and so on), including but not limited to the DailyShare album.
- **Hand-off** — the moment the app successfully launches another app's share flow (LINE or the system share sheet). It is the only share event the app can observe, so it is what the share history records.

---

## Preview

Screenshots are added once the capture → organize → share flow is implemented.

---

## Roadmap

### Implemented

- [x] Multi-module foundation: `:app`, `:core:model` (pure Kotlin/JVM), `:core:designsystem` (Android library)
- [x] Design System foundation: spacing / size tokens, `DailyTheme` (Material 3, dynamic color on Android 12+), reusable `DailyButton`
- [x] Domain foundation: DailyShare path and filename rules (cross-midnight safe), ordered `PhotoSelection`, core domain models, covered by JVM unit tests
- [x] Hilt dependency injection bootstrap with KSP
- [x] Edge-to-edge single-activity setup
- [x] Gradle Kotlin DSL with a version catalog, configuration cache, and build cache
- [x] Gradle daemon JVM toolchain pinned to JDK 21 via `gradle/gradle-daemon-jvm.properties`
- [x] Local unit test and instrumented test scaffolding (JUnit 4, AndroidX Test, Espresso, Compose UI test)
- [x] Android-focused `.gitignore` (Gradle, Kotlin, IDE, keystores, local config)
- [x] Navigation shell: single activity, type-safe routes, bottom navigation (Today | Camera | Gallery); Camera is an action that opens a full-screen camera without the bottom bar
- [x] Today screen as an MVI / UDF vertical slice (Intent, immutable UiState, Effect, reducer, ViewModel), covered by reducer, ViewModel and use case unit tests
- [x] Gallery screen: MediaStore-backed photo grid with Paging 3 and Coil thumbnails; full / partial (Android 14+) / denied permission states, re-selection of partially shared photos, and a route to app settings after repeated denial
- [x] Shared test utilities module (`:core:testing`)
- [x] Cross-source multi-selection in the gallery: long press to start, tap to toggle, numbered share-order badges, selection bar, picker mode when opened from the Today screen, and the ordered selection kept across configuration changes and process recreation
- [x] Share the selection to LINE or the system share sheet, in selection order: photos are checked for readability first, unreadable ones are skipped and removed from the selection, and the system share sheet is offered when LINE is not installed
- [x] Share history in Room (`:core:database`): every successful hand-off is stored as `HANDED_OFF`, and the Today screen's "last shared" now comes from real data, updates without a manual refresh, and shows the date when the share was not made today
- [x] Camera capture with CameraX (`:feature:camera`): Compose preview, shutter, camera permission states (including a route to app settings), and photos written straight into MediaStore under `Pictures/DailyShare/<yyyy-MM-dd>/` using the device's local date at the moment of capture, so a photo taken after midnight lands in the new day's folder; new photos appear in the gallery without a manual refresh
- [x] Today screen backed by real MediaStore data: photo count, the four newest photos as thumbnails, and the last capture time for the current date's DailyShare folder; updates when photos are added or deleted, switches to the new day while the screen stays open, needs no photo permission, and shows an error with a retry action when loading fails
- [x] GitHub Actions CI on every pull request and push to `main`: kotlin-stdlib version guard, unit tests, debug build, test reports uploaded on failure

### Planned

- [ ] Album mode, date section headers, and full-screen photo preview
- [ ] Jetpack Glance home screen widgets
- [ ] System Photo Picker as an alternative when photo access is denied
- [ ] Keyset (cursor-based) MediaStore pagination, replacing offset paging
- [ ] Kotlin 2.4 upgrade (AGP, KSP and Compose compiler together), which also unblocks Coil 3.5+
- [ ] Remaining modules (`:core:data`, further feature modules), added together with the features that need them
- [ ] Automated testing beyond the current scope (Compose UI, instrumented, MediaStore cursor reading)
- [ ] Static analysis in CI (Android Lint, ktlint, detekt) and test coverage
- [ ] Release pipeline (signed builds, Play Console)
- [ ] Observability (crash reporting and analytics)

---

## Features

> This section describes the intended scope. The [Roadmap](#roadmap) is the single source of truth for implementation status.

### Camera Capture

- Capture photos in-app with CameraX
- Save captured photos directly into MediaStore
- Runtime camera permission handling with clear states: can ask, and "open settings" once the system no longer shows the prompt
- Back camera by default, with the front camera as a fallback on devices that have no back camera

### Date-Based Organization

- Photos are saved to `Pictures/DailyShare/<yyyy-MM-dd>/` through MediaStore, using the local date at the moment the shutter is pressed
- Files stay visible to the system gallery and other apps without extra copies
- Photos belong to the user: they stay on the device even if the app is uninstalled

### Gallery Browsing

- Browse the full device gallery, not only photos captured by this app
- Paginated loading with Paging 3 for large libraries
- Consistent loading, empty, and error states
- Photo permission states: full, partial (Android 14+), and denied, with the system Photo Picker as a fallback

### Multi-Selection and Sharing

- Select multiple photos across different sources in a single session, with a stable share order
- Share the selection to LINE through the Android share flow, with the system share sheet as a fallback
- Share results are recorded as "handed off", never as "delivered"
- Each hand-off is stored in a local Room database, and the Today screen shows the most recent one

### Home Screen Widgets

- Jetpack Glance widgets for quick access to the daily photo workflow

### Architecture

- Multi-module project structure; modules are added together with the features that need them
- Clean Architecture with separation of data, domain, and presentation layers
- MVI / unidirectional data flow with immutable UI state

### Testing

- Unit tests for domain logic
- Unit tests for reducers, ViewModels, and repositories
- Instrumented tests for Room DAOs
- Compose UI tests for key screens
- Instrumented tests for MediaStore and camera-related flows

### Git Workflow and CI/CD

- Feature branch workflow with protected `main` branch
- GitHub Actions for build, unit tests, and lint on every Pull Request
- Release signing with keystore and credentials restored from GitHub Secrets, keeping sensitive files out of the repository

### Observability

- Crash reporting and performance monitoring
- Analytics for key user interactions

---

## Tech Stack

### In use

- Kotlin  
  Primary language (Kotlin `2.2.10`, official code style)
- Jetpack Compose + Material 3  
  Declarative UI toolkit (Compose BOM `2026.02.01`, dynamic color on Android 12+, edge-to-edge layout)
- AndroidX Activity Compose / Lifecycle Runtime KTX / Core KTX  
  Activity integration, lifecycle-aware components, and Kotlin extensions
- Hilt + KSP  
  Dependency injection (Hilt `2.60.1`, KSP `2.3.9`)
- Navigation Compose (type-safe routes) + kotlinx.serialization  
  Single-activity navigation (Navigation Compose `2.10.1`)
- Lifecycle ViewModel + `SavedStateHandle` + `androidx.hilt` ViewModel integration  
  State holders with `StateFlow`, lifecycle-aware collection, state kept across process recreation
- Kotlin Coroutines / Flow  
  Asynchronous data streams in the domain layer
- Paging 3  
  Paginated MediaStore queries (Paging `3.5.1`; `paging-common` in `:core:domain`, `paging-compose` in `:feature:gallery`)
- Coil 3  
  Thumbnail loading for local `content://` URIs in the gallery and on the Today screen (Coil `3.4.0`)
- CameraX  
  Camera preview and photo capture (CameraX `1.6.2`: `camera-core`, `camera-camera2`, `camera-lifecycle` and `camera-compose` with `CameraXViewfinder`), used inside `:feature:camera`
- Room  
  Local share history (Room `2.8.5`, KSP compiler), implemented in `:core:database`; the schema is exported to `core/database/schemas`
- Android share Intents  
  `ACTION_SEND` / `ACTION_SEND_MULTIPLE` with `ClipData` and read-URI grants, built in `:core:share`
- MediaStore + runtime permissions  
  Full / partial (Android 14+) / denied photo access, implemented in `:core:media`
- Android Gradle Plugin + Gradle Kotlin DSL  
  Build system (AGP `9.2.1`, Gradle `9.4.1`, version catalog, configuration cache, build cache)
- Multi-module Gradle build  
  AGP 9 built-in Kotlin for Android modules, `kotlin-jvm` for the pure JVM `:core:model`, `:core:domain` and `:core:testing`
- JUnit 4 / kotlinx-coroutines-test / AndroidX Test / Espresso / Compose UI Test  
  Testing dependencies for local and instrumented tests
- GitHub Actions  
  CI on pull requests and `main`: kotlin-stdlib guard, unit tests, debug build

### Planned

- DataStore  
  Preferences
- Jetpack Glance  
  Home screen widgets

---

## Environment

- compileSdk / targetSdk: `37`
- minSdk: `29` (Android 10+, see [Architecture Decisions](#architecture-decisions))
- Kotlin: `2.2.10`
- Android Gradle Plugin: `9.2.1`
- Gradle: `9.4.1` (via the Gradle wrapper)
- Gradle daemon JDK: `21` (resolved automatically by the Foojay toolchain resolver)
- Java source / target compatibility: `17`

---

## Local Development

### Open in Android Studio

1. Clone the repository
2. Open the project root in Android Studio
3. Wait for Gradle sync to finish (the wrapper downloads Gradle and the JDK toolchains on first run)
4. Select the `app` run configuration and run it on an emulator or a physical device

Partial photo access (Android 14+) is best tested on an API 34+ emulator. Sharing to LINE needs a device (or a Play Store emulator image) with LINE installed; without LINE the app offers the system share sheet.

The camera needs a device or an emulator with a camera (the Pixel emulator's virtual scene works). After taking a photo, look for it under `Pictures/DailyShare/<today>/` in the Files or Photos app, or open the Gallery tab.

To look at the stored share history, run the app and open **View → Tool Windows → App Inspection → Database Inspector**, then browse `daily-share.db` → `share_records`.

### Command line

```bash
./gradlew assembleDebug             # build a debug APK
./gradlew test                      # run all local unit tests
./gradlew :core:model:test          # run pure-JVM domain tests only (fast)
./gradlew connectedAndroidTest      # run instrumented tests (device or emulator required)
./gradlew :core:database:connectedDebugAndroidTest   # run the Room DAO tests only (device or emulator required)

# check which kotlin-stdlib version the app resolves (must stay below 2.4, see Architecture Decisions)
./gradlew :app:dependencyInsight --dependency org.jetbrains.kotlin:kotlin-stdlib --configuration debugCompileClasspath
```

On Windows, use `gradlew.bat` instead of `./gradlew` (PowerShell: `./gradlew` also works).

CI runs the same `test` and `assembleDebug` tasks, so a green local run of `./gradlew test assembleDebug` is expected to pass CI. Instrumented tests (such as the Room DAO tests) are not part of CI yet.

### Local configuration and secrets

The following files are intentionally excluded from version control by `.gitignore`:

- `local.properties` — local SDK path
- `keystore.properties`, `*.jks`, `*.keystore` — release signing material
- `google-services.json` — Firebase configuration (restore it locally or from CI secrets when Firebase is added)
- `.env` — local environment values
- `.idea/`, `.gradle/`, `.kotlin/`, `build/` — IDE and build outputs

The Gradle wrapper JAR (`gradle/wrapper/gradle-wrapper.jar`) is kept in the repository on purpose. The exported Room schemas in `core/database/schemas/` are kept on purpose too: they are the migration history.

---

## Project Structure

> Modules are added together with the features that need them, so the tree grows with the feature set.

```text
daily-photo-share-android
├─ .github
│  └─ workflows
│     └─ ci.yml                          # Android CI: stdlib guard, unit tests, debug build
├─ app                                   # Application, Activity, navigation shell, Hilt wiring
├─ core
│  ├─ model                              # Pure Kotlin/JVM: domain models and rules (no Android)
│  ├─ domain                             # Pure Kotlin/JVM: repository interfaces and use cases
│  ├─ media                              # Android library: MediaStore (gallery paging, Today summary), photo permissions
│  ├─ database                           # Android library: Room share history (schemas/ holds the exported JSON)
│  ├─ share                              # Android library: share Intent builder (LINE, system chooser)
│  ├─ designsystem                       # Android library: tokens, theme, icons, components
│  └─ testing                            # Pure Kotlin/JVM: shared test utilities
├─ feature
│  ├─ camera                             # Camera screen: CameraX preview and capture, camera permission, MVI contract, ViewModel
│  ├─ today                              # Today screen: MVI contract, reducer, ViewModel, UI
│  └─ gallery                            # Gallery screen: permissions, photo grid, multi-selection, sharing
├─ gradle
│  ├─ libs.versions.toml                 # Version catalog
│  ├─ gradle-daemon-jvm.properties       # Daemon JDK toolchain (JDK 21)
│  └─ wrapper
├─ build.gradle.kts
├─ settings.gradle.kts
├─ gradle.properties
└─ README.md
```

Module dependency direction:

```text
:app ──► :feature:today ────┬──► :core:domain ──► :core:model
 │                           └──► :core:designsystem
 ├──► :feature:camera ──────┬──► :core:domain
 │                           ├──► :core:model
 │                           └──► :core:designsystem
 ├──► :feature:gallery ─────┬──► :core:domain
 │                           ├──► :core:designsystem
 │                           └──► :core:share ──► :core:model
 ├──► :core:media ──────────────► :core:domain   (implements and binds the repository interfaces)
 └──► :core:database ───────────► :core:domain   (Room; implements and binds ShareHistoryRepository)

Test scope: :feature:today, :feature:gallery, :feature:camera, :core:media ──► :core:testing
```

`:core:model`, `:core:domain` and `:core:testing` are plain JVM modules; `:core:share` is a small Android library with no Hilt and no Compose. Feature modules never depend on `:core:media` or `:core:database`; `:app` depends on both so their Hilt bindings are part of the app's dependency graph. Only `:feature:gallery` uses `:core:share`. Only `:feature:camera` uses CameraX. `:core:designsystem` does not depend on the domain modules.

---

## Architecture Decisions

- **minSdk 29 (Android 10+).** Photos are written to `Pictures/DailyShare/<date>/` through MediaStore `RELATIVE_PATH` (API 29). Supporting Android 7-9 would require a separate legacy storage path, which is not worth maintaining for this project.
- **Media identity is a content URI string (`MediaUri`).** Temporary URIs from the system Photo Picker have no MediaStore `_ID`, but must still be selectable and shareable.
- **`PhotoSelection` is an immutable ordered list.** List order is the share order and the on-screen badge number, so every operation is a pure function of the previous state (easy to reducer-test).
- **The domain layer stays Android-framework-free.** `:core:model` and `:core:domain` use only `java.time`, Kotlin types, coroutines and `paging-common`, so their tests run on the plain JVM. `paging-common` has no Android framework dependency; exposing `PagingData` in domain interfaces is a deliberate, pragmatic dependency on Jetpack Paging.
- **Modules are created on demand.** No empty placeholder modules; each module appears with its first real implementation.
- **No shared MVI framework up front.** Intent / State / Effect / Reducer are implemented directly in each feature; common abstractions are extracted only after several features show real duplication.
- **Retrofit / OkHttp are deferred.** The app is offline-first; a remote layer is added only when cloud features are.
- **Share status is `HANDED_OFF`, never "success".** The app can only prove it handed the images to another app, not that the message was sent or received.
- **`:core:domain` has no DI annotations.** Use cases are plain classes constructed in Hilt modules in `:app` (`TodayModule`, `GalleryModule`, `CameraModule`, `ShareHistoryModule`; `TimeModule` provides the shared `Clock`); the repositories they need are bound by the modules that implement them, such as `:core:media` and `:core:database`. The domain layer does not know which DI framework is used.
- **Screens are split into Route and Screen.** `XRoute` connects the ViewModel (collect state, forward intents, turn effects into navigation or system actions); `XScreen` is stateless (UiState in, Intent out).
- **Today observes only while it is visible.** `TodayRoute` starts the observation when the screen is started and stops it when the screen leaves the foreground, so no `ContentObserver` stays registered behind the camera or in the background. While visible, it compares the calendar date every 30 seconds and restarts the observation only when the date has changed; MediaStore is not queried on each check. The Gallery screen re-checks photo permission on every resume.
- **"Today's photos" means today's DailyShare folder.** The Today query matches `RELATIVE_PATH` against the same `DailyShareMediaNaming.relativePathFor(date)` that capture writes to, so capturing and counting can never disagree about which day a photo belongs to. One query provides both the total and the newest four rows.
- **Today asks for no photo permission.** An app can read the photos it created itself without one. After a reinstall, earlier photos no longer belong to the app and stay hidden until photo access is granted.
- **A failed query is an error, never "0 photos".** The Today data source throws, the repository logs the cause and rethrows, and the reducer keeps the last loaded summary next to an error message and a retry action.
- **Icons go through the design system.** Features use `DailyIcons` and never import an icon library directly, so the icon source can change in one module.
- **Platform implementations bind themselves.** `:core:media` owns the MediaStore and permission implementations and binds them to the `:core:domain` repository interfaces. Implementations and the Hilt module are `internal`, so no other module can depend on them directly. `:core:database` follows the same rule for Room.
- **Permission-state resolution is pure logic.** Full / partial / denied classification lives in `MediaPermissionResolver`, which takes the API level as a parameter, so every Android 10-14+ branch is covered by plain JVM tests.
- **Cursor reading and model mapping are separated.** The gallery and Today data sources share one `Cursor` reader (`MediaStoreCursorReader`), which reads the values and builds the content URI; `MediaStoreMapper` receives plain values and is fully JVM-testable.
- **Offset keys are direction-aware.** A paging key is the page start for refresh and append, and the page end for prepend. Pages are then always adjacent, so refreshing from any scroll position produces neither gaps nor duplicate grid keys.
- **MediaStore observation is tied to collection.** A `ContentObserver` is registered only while a flow is collected and unregistered when collection ends. In the gallery, changes invalidate the current source through `InvalidatingPagingSourceFactory`; on the Today screen, bursts of changes are conflated and the summary is queried again.
- **The photo query restarts only when the readable set may have changed.** A permission change, or any check while access is partial, bumps `accessRevision`; Full → Full keeps the running query, so returning to the screen does not reload the grid.
- **Coroutine cancellation is never converted into a paging error.** `CancellationException` is rethrown; genuine query failures become `LoadResult.Error`.
- **Selection mode is derived, not stored.** `GalleryUiState.isSelectionMode` is true when the gallery was opened as a picker or at least one photo is selected, so "selecting" and "has a selection" can never disagree. Clearing the selection leaves selection mode in the normal gallery but not in picker mode.
- **The selection survives process recreation.** Selected content URI strings are written to `SavedStateHandle` on every change and rebuilt into a `PhotoSelection` when the ViewModel is recreated. Picker mode is not saved; it comes back from the navigation argument.
- **Photo identity is independent of paging position.** The selection holds `MediaUri` values, not grid indices, so item recycling, pagination and query refreshes change neither which photos are selected nor their order.
- **Losing photo access clears the selection.** When permission becomes denied the selected photos are unreadable, so they are dropped instead of failing later at share time.
- **Sharing is decided in the domain layer and launched from the Route.** `PrepareShareUseCase` decides which photos can be shared and in what order; `GalleryRoute` only starts the Intent. The ViewModel never touches `Intent` or `Context`, so the whole flow is covered by JVM tests.
- **LINE is detected by trying, not by querying.** Starting the LINE Intent and catching `ActivityNotFoundException` needs no package-visibility `<queries>` entry, and also covers LINE being installed but disabled. The user is then offered the system share sheet.
- **Photos are checked for readability before sharing.** A photo can disappear between selecting and sharing (deleted, or removed from partial access). Unreadable photos are dropped, reported with a toast, and removed from the selection instead of failing inside the receiving app. The checker treats any `RuntimeException` as unreadable, so a failing provider can never leave the share buttons disabled.
- **The selection is kept after sharing.** The app can only confirm the hand-off, not delivery, so it does not clear the selection on the user's behalf.
- **A hand-off is recorded only after the share flow has launched.** `GalleryRoute` reports `ShareHandedOff` right after `startActivity` returns without `ActivityNotFoundException`, and the ViewModel records it. A failed LINE launch writes nothing; choosing the system share sheet afterwards records one `SYSTEM_SHEET` hand-off. A record means the Android share flow was launched; it does not prove the recipient app sent or delivered the photos, and closing the share sheet without choosing an app still counts.
- **Share history is a domain contract with a Room implementation.** `ShareHistoryRepository` lives in `:core:domain`; `:core:database` implements and binds it, so the domain layer never sees Room. Recording takes an injected `Clock`, so tests can fix the time.
- **The share history write is best-effort.** The photos have already been handed off when the record is written, so a failing write is swallowed (cancellation is rethrown) instead of crashing the app. It will be reported once observability exists.
- **The Today summary is merged in the domain layer.** `GetTodaySummaryUseCase` combines `TodaySummaryRepository` with `ShareHistoryRepository.observeLatest()`, so the ViewModel still talks to a single use case, and a new hand-off reaches the Today screen through the Room `Flow` without a manual refresh. The photo data source never reports a share.
- **The database stores primitives; mappers translate.** Times are epoch milliseconds and enums are stored by name, so no `TypeConverter` is needed and the schema stays stable while domain types evolve. The mappers are plain functions covered by JVM unit tests, and the DAO ordering (newest by time, then by id) is covered by an instrumented test.
- **The Room schema is exported and migrations are explicit.** `exportSchema = true` writes the JSON to `core/database/schemas`, which is committed. There is no `fallbackToDestructiveMigration()`: a version bump without a `Migration` fails loudly instead of silently erasing the history.
- **A share from an earlier day shows its date.** `formatShareTime` shows `HH:mm` for a share made today and `M/d HH:mm` otherwise, so an old share never reads as one made today. It takes the zone as a parameter, so the day boundary is covered by JVM tests.
- **Camera is an action, not a tab.** The Camera destination opens full-screen with the bottom bar hidden, so the bottom bar never shows it as selected. Its destination lives in `:feature:camera` together with the screen.
- **The capture target is decided in the domain layer.** `PrepareCaptureUseCase` turns the current time into a file name, a folder and a capture time using the existing `DailyShareMediaNaming`, so there is a single set of naming rules and the cross-midnight case is covered by a JVM test with an injected `Clock`.
- **CameraX writes straight into MediaStore.** `ImageCapture` takes the MediaStore `ContentValues` (`RELATIVE_PATH`, `DATE_TAKEN`), so no intermediate file is created and no storage permission is needed for photos the app creates itself. Only `CAMERA` is requested, and it is declared in the feature's own manifest with `camera.any` as not required, so devices without a camera can still install the app.
- **Camera permission has no "permanently denied" state.** Android does not expose one, so the permission is `Granted`, `Requestable`, or `NeedsSettings`. `NeedsSettings` means the app has asked before and the system will no longer show the prompt; whether it has asked is kept in `SavedStateHandle`, and the permission is re-checked on every resume so enabling it in Settings restores the preview.
- **The Route runs CameraX; the ViewModel decides.** The ViewModel emits a `CapturePhoto` effect with the target and ignores taps while the camera is not ready or a capture is running; `CameraRoute` binds the camera to the lifecycle, takes the picture and reports success or failure back as an intent. CameraX stays inside `:feature:camera` until a second module needs it, so there is no `:core:camera` yet.
- **The gallery and Today need no refresh hook for new photos.** Both observe MediaStore through a `ContentObserver`, so a photo written by the camera reaches them without the camera feature knowing about either screen.
- **Dependencies must stay within the Kotlin compiler's metadata range.** The Kotlin 2.2 compiler reads library metadata up to 2.3, so no dependency may pull `kotlin-stdlib` 2.4 or newer (Coil is pinned to 3.4.0 for this reason). CI enforces this on every pull request; locally, check with `dependencyInsight --dependency org.jetbrains.kotlin:kotlin-stdlib`.

---

## Notes

This project is created for independent learning and demonstration purposes.

Badges for coverage, distribution and monitoring are added to the top of this README when the corresponding pipelines exist.

---

## License

No license has been granted for this repository. All rights reserved by the author.