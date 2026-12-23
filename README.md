# Widgetz — Android Personalization App

A native Android personalization app that lets users restyle their phone in a few taps — themes, widgets, icons, wallpapers, navigation bar, custom home screen launcher, and liquid-glass visual effects — while remaining simple for first-time users and deep for power users.

> **Project Status:** **Phase 1 `COMPLETED` | Phases 2 & 3 (`v0.3.0-alpha.1`) Implemented, Compiled & Unit-Tested (`NEEDS TESTING` on real devices).**
> 20 Gradle modules compile cleanly, `20/20` unit tests pass, Android Lint reports `0` errors. Original specification: [`widgets.pdf`](widgets.pdf) (Version 1.0, December 2026).

---

## Key Documentation (Start Here)

If you are a developer or AI coding agent joining this repository, read [`AGENTS.md`](AGENTS.md) and [`SESSION_HANDOFF.md`](SESSION_HANDOFF.md) first.

| Document | Purpose |
|---|---|
| [`AGENTS.md`](AGENTS.md) | Permanent instructions, conventions, and workflows for AI agents |
| [`SESSION_HANDOFF.md`](SESSION_HANDOFF.md) | Latest session state, completed work, blockers, and next step |
| [`PROJECT_AUDIT.md`](PROJECT_AUDIT.md) | Initial repository audit, toolchain check, risks, and open questions |
| [`PROJECT_CONTEXT.md`](PROJECT_CONTEXT.md) | Product vision, target users, design rules, and Android platform limits |
| [`REQUIREMENTS.md`](REQUIREMENTS.md) | Full feature requirements, acceptance criteria, and permissions matrix |
| [`DEVELOPMENT_STATUS.md`](DEVELOPMENT_STATUS.md) | Live status board across phases and modules |
| [`DEVELOPMENT_PLAN.md`](DEVELOPMENT_PLAN.md) | Phased build roadmap (Phases 0–3) and exit criteria |
| [`TASK_TRACKER.md`](TASK_TRACKER.md) | Granular task backlog, priorities, dependencies, and status |
| [`TECHNICAL_ARCHITECTURE.md`](TECHNICAL_ARCHITECTURE.md) | Planned modular MVVM architecture and data flow |
| [`DATABASE_SCHEMA.md`](DATABASE_SCHEMA.md) | Planned Room, DataStore, and Firestore schemas |
| [`API_DOCUMENTATION.md`](API_DOCUMENTATION.md) | Planned external & server-side API contracts |
| [`DECISION_LOG.md`](DECISION_LOG.md) | Architecture Decision Records (ADRs) |
| [`TESTING_DOCUMENTATION.md`](TESTING_DOCUMENTATION.md) | Testing strategy, quality targets, and test execution log |
| [`DEPLOYMENT_GUIDE.md`](DEPLOYMENT_GUIDE.md) | Build, signing, Play Store release, and rollback guide |
| [`CHANGELOG.md`](CHANGELOG.md) | Chronological log of project changes |
| [`widgets.pdf`](widgets.pdf) | Immutable original v1.0 specification document |

---

## Main Features

- **Phase 1 (MVP — `COMPLETED`):** Onboarding (≤ 3 steps), Discover/Themes, 6 core widgets + Widget Studio, 6 icon packs + custom icon maker + shortcut apply, wallpapers + one-tap theme checklist, favourites, permission manager, one-tap "Restore my original look".
- **Phase 2 (`NEEDS TESTING`):** Custom home screen launcher, API-tiered liquid glass engine, Music/Quick controls/Steps/Contacts widgets, optional Accessibility-based Nav Bar Studio (`full` flavor), live/parallax/auto-changing wallpapers, Gemini AI theme generation (proxy template), offline JSON export/import backup.
- **Phase 3 (`NEEDS TESTING`):** Status Pill, edge lighting & charging overlays, launcher smart folders & page transitions, community showcase & moderation preview, Widgetz Plus billing preview (`FR-704` `PARTIALLY COMPLETED`), AI safety filters, quotas & wallpaper apply.

See [`REQUIREMENTS.md`](REQUIREMENTS.md) for the complete list and priorities.

## Technology Stack

- **App:** Kotlin `2.1.0`, Jetpack Compose, Material 3, MVVM, 20 feature-based Gradle modules (`standard` Play Protect safe default & `full` flavors — `DEC-009`)
- **Widgets:** Jetpack Glance + `WorkManager`
- **Local Data:** Room `2.7.0` (`widgetz_db` v2) + Jetpack DataStore (`widgetz_prefs`, `widgetz_phase2_prefs`, `widgetz_phase3_prefs`)
- **Backend / Weather:** Open-Meteo (zero-cost weather) + optional Cloudflare Workers proxy template (`backend/gemini-proxy/worker.js`) for Gemini / reports / Play Billing verification
- **Android Targets:** `minSdk = 29` (Android 10), `targetSdk = 36` (Android 16), test on API 37

## Installation & Environment Setup

Required local tools:
- JDK 21 (OpenJDK 21 verified)
- Android SDK with platform `android-36` (`compileSdk = 36`, `targetSdk = 36`, `minSdk = 29`) and build-tools `35.0.0+`
- Android Studio (latest stable) recommended for Compose previews, Layout Inspector, and device deployment

## Running & Testing

Commands using the bundled Gradle `8.11.1` wrapper:
- Build Play Protect safe debug APK (recommended): `./gradlew :app:assembleStandardDebug` *(outputs `app/build/outputs/apk/standard/debug/app-standard-debug.apk`)*
- Build full debug APK (optional Accessibility/NotificationListener): `./gradlew :app:assembleFullDebug` *(outputs `app/build/outputs/apk/full/debug/app-full-debug.apk`)*
- Run unit tests: `./gradlew testDebugUnitTest`
- Run lint checks: `./gradlew :app:lintStandardDebug`
- Run instrumented UI tests (device/emulator required): `./gradlew connectedStandardDebugAndroidTest`

See [`TESTING_DOCUMENTATION.md`](TESTING_DOCUMENTATION.md) for quality targets, latest results, and multi-brand testing requirements.

## Deployment

See [`DEPLOYMENT_GUIDE.md`](DEPLOYMENT_GUIDE.md) for planned signing, Play Store compliance (target API 36+, Accessibility declaration, account deletion policy), and rollback procedures.
