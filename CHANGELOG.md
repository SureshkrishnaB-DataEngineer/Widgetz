# CHANGELOG.md

> Chronological record of all meaningful changes to `Widgetz`.
> Format follows [Keep a Changelog](https://keepachangelog.com/) principles grouped by date and development phase.

---

## [Phase 1 — Core MVP Implementation] — 2026-12-23

### Added
- **Zero-cost architecture decisions (`DEC-002`–`DEC-006`):** `Widgetz` / `com.widgetz.app`, Open-Meteo free weather API, 100% original procedural/vector offline assets, Firebase deferred to Phase 2, manual `AppContainer` DI, Gradle `8.11.1`, AGP `8.9.1`, Kotlin `2.1.0`, `minSdk = 29`, `targetSdk = 36`.
- **Build & CI:** `.gitignore`, Gradle wrapper `8.11.1`, `gradle/libs.versions.toml`, `proguard-rules.pro`, `.github/workflows/android-ci.yml` (unit tests, debug APK, lint).
- **8 Core Modules:** `:core:model`, `:core:designsystem` (Liquid Glass tokens, Light/Dark/AMOLED/System/Material You, Reduce transparency, 8 dp grid, shared states), `:core:database` (Room v1, 9 tables, original seed catalog), `:core:datastore`, `:core:network` (Open-Meteo client), `:core:permissions`, `:core:restore` (snapshots + procedural wallpaper renderer), `:core:data` (repositories, `AppContainer`, `UndoRedoStack`, `WidgetzMath`).
- **6 Feature Modules + `:app`:**
  - `:feature:onboarding` (`FR-001`: 3-step flow, Skip always visible, zero sign-in/permissions)
  - `:feature:home` (`FR-003`: Discover hero card, search, filter chips, 2-column grid, long-press save)
  - `:feature:widgets` (`FR-101`–`FR-107`: Widget Studio editor + 6 Jetpack Glance widgets including native `TextClock`, `WorkManager` refresh, Photo Picker, Open-Meteo cache, notes/to-dos/countdown)
  - `:feature:icons` (`FR-201`–`FR-203`: 6 icon packs, search, per-app Custom Icon Maker, shortcut apply disclosure)
  - `:feature:wallpapers` (`FR-301`–`FR-302`: static procedural wallpapers, favourites, Home/Lock/Both apply, one-tap theme checklist)
  - `:feature:studio` (`FR-004`, `FR-005`, `FR-701`: Restore my original look, appearance modes, live Permission Manager, Help & honest Phase 2 roadmap cards)
  - `:app`: Edge-to-edge shell, floating 5-tab glass bar, original launcher icon, Play Store safe `<queries>` (no `QUERY_ALL_PACKAGES`, no `AccessibilityService`).
- **Unit Tests:** `CoreModelsTest` (4), `WmoCodeMappingTest` (1), `WidgetzDataHelpersTest` (3) — **8/8 passed**.

### Fixed
- Exposed `room-runtime`/`room-ktx` (`:core:database`) and `okhttp` (`:core:network`) as `api` deps; added `kotlinx-serialization-json` to `:feature:widgets`; explicit `Unit` return in `RestoreManager.applyBitmapWallpaper`; migrated deprecated `Icons.Rounded.StickyNote2` to `AutoMirrored`.

### Verification
- `./gradlew testDebugUnitTest :app:assembleDebug :app:lintDebug` → `BUILD SUCCESSFUL` (`8/8` tests passed, `0` lint errors, `app-debug.apk` built).
- GitHub Actions CI (`51311193055`, `51317453063`) passed and published pre-release **`v0.1.0-alpha.1`** (`Widgetz-v0.1.0-alpha.1-debug.apk`, SHA-256 `638f79cc8e0b2cbf9a08c02d6d65ce2f88afd500de8c5438e71e59aed99821de`).
- Real-device testing across 5 OEM brands: **Pending (`NEEDS TESTING`)**.

---

## [Phase 0 — Documentation Baseline] — 2026-12-23

### Added
- `067bf35` — Completed initial repository audit and created 16 permanent documentation files.

## [Initial Upload] — 2026-12-23

### Added
- `522f5ab` — Uploaded [`widgets.pdf`](widgets.pdf) (*Android Personalization App — Product, feature and UI specification, Version 1.0, December 2026*).
