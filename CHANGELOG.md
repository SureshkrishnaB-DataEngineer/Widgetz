# CHANGELOG.md

> Chronological record of all meaningful changes to `Widgetz`.
> Format follows [Keep a Changelog](https://keepachangelog.com/) principles grouped by date and development phase.

---

## [Phase 2 — Power Features (`v0.2.0-alpha.1`)] — 2026-12-23

### Added
- **Liquid Glass Engine (`:core:glass`, `FR-402`):** API-tiered rendering (`setBackdropRenderEffect` reflection hook for API 37.2+, AGSL refraction shader + `RenderEffect` blur for API 33+, simple blur for API 31–32, battery-saver & Reduce transparency fallbacks), `Low` / `Balanced` / `High` presets.
- **Room v1 → v2 non-destructive migration (`MIGRATION_1_2`):** Added `launcher_items`, `habit_entries`, `navbar_presets` + `Phase2PreferencesStore`.
- **Custom Launcher (`:feature:launcher`, `FR-501`, `FR-502`, `FR-204`):** Optional `ROLE_HOME` launcher with `4×5`–`6×8` grid, multi-page pager, dock, folders, A–Z searchable drawer, swipe-up & double-tap gestures, hide apps, lock layout, notification dots, and `appfilter.xml` icon pack parser.
- **Optional Notification Listener (`NotificationAccessBridge`):** Shared in-memory bridge powering Music widget & launcher notification dots (never persists notification message text).
- **4 Secondary Glance Widgets (`FR-108`–`FR-111`):** Quick Controls (torch, Wi-Fi/BT/sound panels), Music (play/pause/skip), Steps/Habits (Room v2 streak counter), Search & Contacts (system intents, zero `READ_CONTACTS`).
- **Nav Bar Studio (`:feature:navbar`, `FR-401`):** Master switch OFF by default, style list with mini previews, sliders, preview bar, instant off, disclosure + consent dialog, zero-data `AccessibilityService` (`canRetrieveWindowContent="false"`).
- **Live Parallax Wallpaper & Auto-Rotate (`FR-303`, `FR-304`):** `WidgetzLiveWallpaperService` (sensor-reactive, pauses when hidden) + `AutoWallpaperWorker` (`WorkManager`).
- **Zero-Secret AI Theme Studio (`:feature:ai`, `FR-601`):** On-device photo palette extractor, deterministic keyword style generator, optional HTTPS proxy hook + free Cloudflare Workers template (`backend/gemini-proxy/worker.js`).
- **Offline Backup & Compliance (`FR-702`):** SAF JSON export/import (`LocalBackupManager`), `CloudBackupRepository` contract, and `docs/account-deletion.html` placeholder page.
- **Unit tests:** Added `GlassTierResolverTest` (4), `IconPackFilterParserTest` (2), `AiThemeEngineTest` (2) — **16/16 total passed**.
- **Version:** Bumped to `versionCode = 2`, `versionName = "0.2.0-alpha.1"`.

### Fixed
- Added `kotlinx-serialization-json` dependency to `:feature:wallpapers`; fixed nullable `SensorManager` call in `Phase2Wallpapers.kt`; switched Glance `actionStartActivity` import to `androidx.glance.appwidget.action.actionStartActivity` in `Phase2GlanceWidgets.kt`.

### Verification
- `./gradlew testDebugUnitTest :app:assembleDebug :app:lintDebug` → `BUILD SUCCESSFUL` (`16/16` tests passed, `0` lint errors, `54` version-update warnings, `64 MB` debug APK).
- GitHub Actions CI (`51322468264`) passed and published pre-release **`v0.2.0-alpha.1`** (`Widgetz-v0.2.0-alpha.1-debug.apk`, SHA-256 `a8a05a5417b00b20f513b4fde53f7dca2ae38a35462cffe9a3b21c8be66f5fda`).
- Real-device QA (`TASK-211`): **Pending (`NEEDS TESTING`)**.

---

## [Phase 1 — Core MVP (`v0.1.0-alpha.1`)] — 2026-12-23

### Added
- `1177c31` — Full 15-module Phase 1 MVP (`FR-001`–`FR-005`, `FR-101`–`FR-107`, `FR-201`–`FR-203`, `FR-301`–`FR-302`, `FR-701`), zero-cost decisions (`DEC-002`–`DEC-006`), and GitHub Actions CI.
- `4f3d87d` / `3d63ffc` — Automated pre-release workflow and `v0.1.0-alpha.1` APK (`SHA-256: 638f79cc8e0b2cbf9a08c02d6d65ce2f88afd500de8c5438e71e59aed99821de`).
- User confirmed Phase 1 testing complete on 2026-12-23.

## [Phase 0 — Documentation Baseline] — 2026-12-23
- `067bf35` — Initial repository audit and 16 permanent documentation files.

## [Initial Upload] — 2026-12-23
- `522f5ab` — Uploaded [`widgets.pdf`](widgets.pdf) (*Version 1.0, December 2026*).
