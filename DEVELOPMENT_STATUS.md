# DEVELOPMENT_STATUS.md

> Live status snapshot of the entire `Widgetz` project.
> Allowed statuses: `NOT STARTED`, `IN PROGRESS`, `PARTIALLY COMPLETED`, `COMPLETED`, `BLOCKED`, `NEEDS TESTING`, `VERIFIED`.

- **Last updated:** 2026-12-23
- **Active phase:** Phase 1 — Core MVP (P1 First Release)
- **Codebase state:** **15-module Android app implemented, compiled, lint-clean, and unit-tested** (`app-debug.apk` builds cleanly; awaiting real-device testing across 5 OEM brands).
- **Next milestone:** Real-device QA (`TASK-116`: reboot widget survival, apply/undo on 5 phone brands, Compose UI tests) and confirming GitHub Actions CI run (`TASK-102`).

---

## Phase Summary

| Phase | Name | Status | Progress | Notes |
|---|---|---|---|---|
| **Phase 0** | Repository Audit & Permanent Documentation | `COMPLETED` | 100% | Baseline committed & pushed (`067bf35`). |
| **Phase 1** | Core MVP (P1) — Onboarding, Themes, Core Widgets, Icons, Walls, Restore | `NEEDS TESTING` | ~90% | All P1 modules implemented, `./gradlew testDebugUnitTest :app:assembleDebug :app:lintDebug` passed (`8/8` unit tests, `0` lint errors). Pending real-device 5-brand QA. |
| **Phase 2** | Power Features (P2) — Launcher, Glass Engine, Nav Bar, AI Theme, Backup | `NOT STARTED` | 0% | Gated behind Phase 1 real-device completion. |
| **Phase 3** | Ecosystem & Monetization (P3) — Overlays, Community, Store, Billing, More AI | `NOT STARTED` | 0% | Gated behind Phase 2 completion. |

---

## Area-by-Area Status

| Area | Requirements | Status | Notes |
|---|---|---|---|
| Repository & Docs Foundation | Audit, 16 Markdown docs | `COMPLETED` | Updated alongside Phase 1 code. |
| Zero-Cost Setup Decisions | `DEC-002`–`DEC-006` | `COMPLETED` | `Widgetz` / `com.widgetz.app`, Open-Meteo, local procedural art, Firebase deferred to P2. |
| Android Project Scaffold | 15 Gradle modules, `.gitignore`, wrapper `8.11.1` | `COMPLETED` | Builds cleanly on API 36 / minSdk 29. |
| GitHub Actions CI | `.github/workflows/android-ci.yml` | `NEEDS TESTING` | Will run automatically on push to `main`. |
| Design System & Theme Modes | `FR-002`, `FR-005` | `NEEDS TESTING` | Light/Dark/AMOLED/System, Material You opt-in, Reduce transparency, 8 dp grid, ≥ 48 dp targets. |
| Onboarding & Home / Discover | `FR-001`, `FR-003` | `NEEDS TESTING` | 3-step onboarding, Skip always visible, zero launch prompts; Discover hero, search, chips, long-press save. |
| Local Persistence (Room / DataStore) | `DATABASE_SCHEMA.md` v1 | `COMPLETED` | 9 Room tables + offline seed catalog + DataStore prefs. |
| Core Widgets & Widget Studio (P1) | `FR-101`–`FR-107` | `NEEDS TESTING` | Live preview, tabs, sliders, undo/redo/reset/save preset, 6 Glance widgets + `TextClock` + `WorkManager`. |
| Icon Packs, Custom Maker & Shortcut Apply (P1) | `FR-201`–`FR-203` | `NEEDS TESTING` | 6 packs, search, per-app Custom Icon Maker, shortcut apply with pre-apply disclosure. |
| Wallpapers & One-Tap Themes (P1) | `FR-301`, `FR-302` | `NEEDS TESTING` | Procedural original wallpapers, favourites, Home/Lock/Both, guided theme checklist. |
| Restore Original Look & Settings (P1) | `FR-004`, `FR-701` | `NEEDS TESTING` | Reversible snapshots, live Permission Manager, Help & honest Phase 2 roadmap cards. |
| Secondary Widgets (P2) | `FR-108`–`FR-111` | `NOT STARTED` | Phase 2 scope. |
| Custom Launcher (P2/P3) | `FR-501`–`FR-503` | `NOT STARTED` | Phase 2/3 scope. |
| Liquid Glass Engine (P2) | `FR-402` | `NOT STARTED` | Phase 2 scope. |
| Nav Bar Studio & Overlays (P2/P3) | `FR-401`, `FR-403` | `NOT STARTED` | Phase 2/3 scope. |
| AI Features — Gemini (P2/P3) | `FR-601`, `FR-602` | `NOT STARTED` | Phase 2/3 scope. |
| Accounts, Backup, Community & Billing (P2/P3) | `FR-702`–`FR-704` | `NOT STARTED` | Phase 2/3 scope. |

---

## Current Blockers / Gaps
- **Real-device testing gap:** No physical Android devices or emulators are attached in the cloud VM. Phase 1 cannot move from `NEEDS TESTING` to `COMPLETED` / `VERIFIED` until tested on real devices across **5 phone brands** (widgets surviving reboot + apply/undo).
- **Commercial licensing note (future):** Open-Meteo is zero-cost for non-commercial use (`DEC-003`); verify commercial licensing before monetized Play Store launch.
- **API 37 SDK:** Local VM has API 34/35/36; API 37 testing requires installing platform 37 or external device testing.
