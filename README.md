# Widgetz — Android Personalization App

A native Android personalization app that lets users restyle their phone in a few taps — themes, widgets, icons, wallpapers, navigation bar, custom home screen launcher, and liquid-glass visual effects — while remaining simple for first-time users and deep for power users.

> **Project Status:** **Phase 1 — Implemented, Compiled & Unit-Tested (`NEEDS TESTING` on real devices).**
> All 15 Phase 1 modules compile cleanly (`app-debug.apk`), `8/8` JVM unit tests pass, and Android Lint reports `0` errors. Real-device testing across 5 OEM brands is pending. Original specification: [`widgets.pdf`](widgets.pdf) (Version 1.0, December 2026).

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

## Main Features (Planned)

- **Phase 1 (MVP):** Onboarding (≤ 3 steps), Discover/Themes, 6 core widgets + Widget Studio, 6 icon packs + custom icon maker + shortcut apply, wallpapers + one-tap theme checklist, favourites, permission manager, one-tap "Restore my original look".
- **Phase 2:** Custom home screen launcher, API-tiered liquid glass engine, Music/Quick controls/Steps/Contacts widgets, optional Accessibility-based Nav Bar Studio, live/parallax/auto-changing wallpapers, Gemini AI theme generation, optional sign-in & cloud backup.
- **Phase 3:** Island-style pill & edge lighting overlays, launcher smart folders & page transitions, community gallery & creator store with moderation, Google Play Billing, AI wallpapers/icons.

See [`REQUIREMENTS.md`](REQUIREMENTS.md) for the complete list and priorities.

## Planned Technology Stack

- **App:** Kotlin, Jetpack Compose, MVVM, feature-based Gradle modules
- **Widgets:** Jetpack Glance + `WorkManager`
- **Local Data:** Room + Jetpack DataStore
- **Backend:** Firebase (optional Auth, Firestore, Storage, Remote Config, Crashlytics) + server-side proxy for Gemini / Play Billing verification
- **Payments:** Google Play Billing (server-side checks)
- **Android Targets:** `minSdk = 29` (Android 10), `targetSdk >= 36` (Android 16), test on API 37

## Installation & Environment Setup

Required local tools for Phase 1 development:
- JDK 21 (OpenJDK 21 verified)
- Android SDK with platform `android-36` (`compileSdk = 36`, `targetSdk = 36`, `minSdk = 29`) and build-tools `35.0.0+`
- Android Studio (latest stable) recommended for Compose previews, Layout Inspector, and device deployment

## Running & Testing

Verified commands using the bundled Gradle `8.11.1` wrapper:
- Build debug APK: `./gradlew :app:assembleDebug` *(outputs `app/build/outputs/apk/debug/app-debug.apk`)*
- Run unit tests: `./gradlew testDebugUnitTest`
- Run lint checks: `./gradlew :app:lintDebug`
- Run instrumented UI tests (device/emulator required): `./gradlew connectedDebugAndroidTest`

See [`TESTING_DOCUMENTATION.md`](TESTING_DOCUMENTATION.md) for quality targets, latest results, and multi-brand testing requirements.

## Deployment

See [`DEPLOYMENT_GUIDE.md`](DEPLOYMENT_GUIDE.md) for planned signing, Play Store compliance (target API 36+, Accessibility declaration, account deletion policy), and rollback procedures.
