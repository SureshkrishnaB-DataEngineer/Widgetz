# DEVELOPMENT_STATUS.md

> Live status snapshot of the entire `Widgetz` project.
> Allowed statuses: `NOT STARTED`, `IN PROGRESS`, `PARTIALLY COMPLETED`, `COMPLETED`, `BLOCKED`, `NEEDS TESTING`, `VERIFIED`.

- **Last updated:** 2026-12-23
- **Active phase:** Phase 2 — Power Features (`NEEDS TESTING` on real devices)
- **Codebase state:** **19-module Android app (`v0.2.0-alpha.1`) compiled, lint-clean (`0` errors), and unit-tested (`16/16` passed).**
- **Next milestone:** Real-device QA of Phase 2 (`TASK-211`: Launcher daily stability, special-permissions-refused matrix, Accessibility disclosure/consent, Live wallpaper, secondary widgets), then begin Phase 3.

---

## Phase Summary

| Phase | Name | Status | Progress | Notes |
|---|---|---|---|---|
| **Phase 0** | Repository Audit & Permanent Documentation | `COMPLETED` | 100% | Baseline committed & pushed (`067bf35`). |
| **Phase 1** | Core MVP (P1) — Onboarding, Themes, Core Widgets, Icons, Walls, Restore | `COMPLETED` | 100% | Pre-release `v0.1.0-alpha.1` passed CI and user confirmed testing complete on 2026-12-23. |
| **Phase 2** | Power Features (P2) — Launcher, Glass Engine, Nav Bar, AI Theme, Backup | `NEEDS TESTING` | ~90% | All P2 modules implemented (`19` modules, `16/16` unit tests, `0` lint errors). Pending real-device QA (`v0.2.0-alpha.1`). |
| **Phase 3** | Ecosystem & Monetization (P3) — Overlays, Community, Store, Billing, More AI | `NOT STARTED` | 0% | Gated behind Phase 2 real-device completion. |

---

## Area-by-Area Status

| Area | Requirements | Status | Notes |
|---|---|---|---|
| Repository & Docs Foundation | Audit, 16 Markdown docs | `COMPLETED` | Synced with Phase 2 implementation. |
| Android Project & CI | 19 Gradle modules, GitHub Actions release pipeline | `COMPLETED` | Automated APK pre-release on `v*` tags. |
| Phase 1 Core MVP (all P1 features) | `FR-001`–`FR-005`, `FR-101`–`FR-107`, `FR-201`–`FR-203`, `FR-301`–`FR-302`, `FR-701` | `COMPLETED` | User confirmed tested (`v0.1.0-alpha.1`). |
| Liquid Glass Engine (P2) | `FR-402` | `NEEDS TESTING` | API-tiered (`setBackdropRenderEffect` hook, AGSL shader, blur, translucent/solid fallback). |
| Custom Launcher & Icon Pack Parser (P2) | `FR-501`, `FR-502`, `FR-204` | `NEEDS TESTING` | `ROLE_HOME` optional, 4×5–6×8 grid, pager, dock, folders, A–Z drawer, dots, `appfilter.xml`. |
| Secondary Widgets (P2) | `FR-108`–`FR-111` | `NEEDS TESTING` | Quick Controls, Music, Habits, Search/Contacts Glance widgets. |
| Nav Bar Studio & Accessibility Overlay (P2) | `FR-401` | `NEEDS TESTING` | Strictly OFF by default, `canRetrieveWindowContent="false"`, disclosure + consent. |
| Live Parallax & Auto-Changing Walls (P2) | `FR-303`, `FR-304` | `NEEDS TESTING` | `WallpaperService` + `AutoWallpaperWorker`. |
| AI Theme Studio & Server Proxy Template (P2) | `FR-601` | `NEEDS TESTING` | On-device photo palette + local prompt generator + `backend/gemini-proxy/worker.js` (zero keys in APK). |
| Offline JSON Export/Import & Cloud Contract (P2) | `FR-702` | `NEEDS TESTING` | SAF JSON export/import works offline; optional Firebase deferred; `docs/account-deletion.html` added. |
| Phase 3 Overlays, Launcher Extras, AI, Community & Billing | `FR-403`, `FR-503`, `FR-602`, `FR-703`, `FR-704` | `NOT STARTED` | Next phase after Phase 2 verification. |

---

## Current Gaps / Notes
- **Real-device testing:** Phase 2 (`v0.2.0-alpha.1`) awaits device verification in `TASK-211` (launcher gesture smoothness, special-permissions-refused matrix, Android 17 Advanced Protection check).
- **Zero-cost cloud deferral:** Optional Firebase Auth/Firestore cloud backup and deployed Gemini proxy remain unconfigured until the user provides free-tier cloud credentials (local offline fallbacks work out of the box).
