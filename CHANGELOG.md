# CHANGELOG.md

> Chronological record of all meaningful changes to `Widgetz`.

---

## [Unreleased — Phase 3 Wiring Fixes (`TASK-307`)] — 2026-12-23

### Fixed
- **Studio Overlays UI (`FR-403`):** Rendered the previously imported-but-unused `Phase3OverlaysSection` inside `StudioSettingsScreen` so Status Pill, Notification Edge Lighting, and Charging Animation controls are accessible. Updated stale `"Help, limits & Phase 2 notes"` row label to `"Help, limits & privacy notes"`.
- **Launcher Smart Folders & Transitions (`FR-503`):** Collected `Phase3Preferences` in `WidgetzLauncherActivity`, grouped apps with `SmartFolderCategorizer` into tappable `LauncherFolderTile` entries (with scrollable 3-column folder dialog & TalkBack counts), and added `LauncherPageTransition` (`slide`/`depth`/`scale`, respecting `reducedMotion`) to `HorizontalPager`.
- **Backup Payload v2 (`FR-503`, `FR-702`):** Extracted `BackupPayloadCodec` with safe clamping/defaults, bumped exported `schemaVersion` from `1` to `2` (writing `launcherTransitionKey` & `launcherSmartFolders`), restored `glassPresetKey` (via new `Phase2PreferencesStore.setGlassPresetKey`) and Phase 3 launcher settings on import, and passed `phase3Store` from `StudioSettingsScreen`.

### Added
- Unit tests: `BackupPayloadCodecTest` (3 tests) in `:core:data` and `LauncherPageTransitionTest` (4 tests) in `:feature:launcher`.

### Docs
- Synced stale Phase 0/1 references in `PROJECT_CONTEXT.md`, `TECHNICAL_ARCHITECTURE.md`, `DATABASE_SCHEMA.md`, `API_DOCUMENTATION.md`, `DEPLOYMENT_GUIDE.md`, `README.md`, `TESTING_DOCUMENTATION.md`, `DEVELOPMENT_STATUS.md`, `DEVELOPMENT_PLAN.md`, `TASK_TRACKER.md`, and `SESSION_HANDOFF.md`.

### Verification
- Local VM Gradle run hit Maven Central `HTTP/2 429` resolving `com.google.devtools.ksp:2.1.0-1.0.29`.
- GitHub Actions `Android CI` run **`51329798727`** on `069b0d0` **PASSED** (`2m20s`): `testDebugUnitTest` (`35s`, incl. `:core:data` & `:feature:launcher` new tests), `:app:assembleStandardDebug :app:assembleFullDebug` (`13s`), and `:app:lintStandardDebug` (`51s`). Both debug APK artifacts uploaded.

---

## [v0.3.1-alpha.1 — Play Protect Safe Fix] — 2026-12-23

### Fixed
- **Google Play Protect Enhanced Fraud Protection install block:** Added `standard` (default, Play Protect safe) and `full` (optional ADB/Play-review) Gradle product flavors (`DEC-009`).
- `app/src/standard/AndroidManifest.xml` strips `BIND_ACCESSIBILITY_SERVICE` and `BIND_NOTIFICATION_LISTENER_SERVICE` via `tools:node="remove"`.
- Verified merged `standardDebug` manifest contains **zero** restricted fraud-trigger services or permissions.
- Updated `.github/workflows/android-ci.yml` to build & attach both `standard` and `full` debug APKs on `v*` tags.
- Bumped version to `versionCode = 4`, `versionName = "0.3.1-alpha.1"`.
- Published via CI run `51328526875` (`Widgetz-v0.3.1-alpha.1-standard-debug.apk`, SHA-256 `d009a92a9ab90a34af0e30515ae89ee76d3a2ee7b4c803121da82b6d0d346556`).

---

## [Phase 3 — Ecosystem, Overlays & Monetization (`v0.3.0-alpha.1`)] — 2026-12-23

### Added
- **Optional Overlays (`:feature:navbar`, `FR-403`):** Original **Status Pill** (Music/Timer/Charging — zero Apple trademarks), **Notification Edge Lighting** (Aurora/Neon/Aqua/Solar animated glow), and **Charging Animation** — strictly OFF by default and respects reduced motion.
- **Launcher Extras (`:feature:launcher`, `FR-503`):** `SmartFolderCategorizer` (offline rule-based app grouping), page transition preference (`slide`/`depth`/`scale`), and backup payload v2 fields.
- **AI Safety, Quotas & Output Tools (`:feature:ai`, `FR-602`):** `PromptSafetyFilter`, `AiQuotaPolicy` (5/day local reset), matching icon style swatches, procedural AI wallpaper apply button, and abuse report dialog.
- **Community Showcase & Billing (`:feature:community`, `FR-703`, `FR-704`):** Offline community showcase, tag filters, submission moderation queue (`pending_moderation`), report flagging, `BillingRepository` contract, and Widgetz Plus preview UI (zero ads on home/apply flows).
- **Backend Proxy Template (`backend/gemini-proxy/worker.js`):** Added server-side safety filter, `/v1/reports`, and `/v1/billing/verify` stubs.
- **Unit tests:** Added `SmartFolderCategorizerTest` (1), `AiSafetyAndQuotaTest` (2), `CommunityCatalogTest` (1) — **20/20 total passed**.
- **Version:** Bumped to `versionCode = 3`, `versionName = "0.3.0-alpha.1"`.

### Verification
- `./gradlew testDebugUnitTest :app:assembleDebug :app:lintDebug` → `BUILD SUCCESSFUL` (`20/20` tests passed, `0` lint errors, `54` version-update warnings, `64 MB` debug APK).
- GitHub Actions CI (`51324461239`) passed and published pre-release **`v0.3.0-alpha.1`** (`Widgetz-v0.3.0-alpha.1-debug.apk`, SHA-256 `c34f850409965d4a07eda957345a75063f8e88805aa690c0098de9b8d570d4da`).
- Real-device QA & external service activation (Play Billing, live cloud moderation/Gemini proxy): **Pending (`NEEDS TESTING`)**.

---

## [Phase 2 — Power Features (`v0.2.0-alpha.1`)] — 2026-12-23
- `712ea9a` / `ab12614` — Liquid Glass Engine, Room v1→v2 migration, Custom Launcher, 4 secondary Glance widgets, Nav Bar Studio (optional AccessibilityService), Live Parallax Wallpaper + Auto-Rotate, AI Theme Studio, Offline JSON Backup, CI release `v0.2.0-alpha.1` (`51322468264`).

## [Phase 1 — Core MVP (`v0.1.0-alpha.1`)] — 2026-12-23
- `1177c31` / `4f3d87d` / `3d63ffc` — Full 15-module Phase 1 MVP, zero-cost decisions, CI release `v0.1.0-alpha.1` (`51317453063`). User confirmed tested on 2026-12-23.

## [Phase 0 — Documentation Baseline] — 2026-12-23
- `067bf35` — Initial repository audit and 16 permanent documentation files.

## [Initial Upload] — 2026-12-23
- `522f5ab` — Uploaded [`widgets.pdf`](widgets.pdf) (*Version 1.0, December 2026*).
