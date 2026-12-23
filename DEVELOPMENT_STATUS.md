# DEVELOPMENT_STATUS.md

> Live status snapshot of the entire `Widgetz` project.
> Allowed statuses: `NOT STARTED`, `IN PROGRESS`, `PARTIALLY COMPLETED`, `COMPLETED`, `BLOCKED`, `NEEDS TESTING`, `VERIFIED`.

- **Last updated:** 2026-12-23
- **Active phase:** Phase 3 — Ecosystem, Overlays & Monetization (`NEEDS TESTING` on real devices)
- **Codebase state:** **All 3 roadmap phases implemented across 20 Gradle modules (`v0.3.1-alpha.1` + Phase 3 wiring fixes), dual `standard`/`full` flavors (`DEC-009`).** Latest wiring fixes (overlays rendered in Studio, smart folders & page transitions wired in Launcher, Backup v2 export/import) pending CI & device verification.
- **Next milestone:** Confirm green GitHub Actions CI run for Phase 3 wiring fixes, test `standard` APK on real Android devices, then optional production rollout (Play Console signing, Play Billing merchant setup, Firebase Auth/Firestore & deployed Cloudflare Worker proxy).

---

## Phase Summary

| Phase | Name | Status | Progress | Notes |
|---|---|---|---|---|
| **Phase 0** | Repository Audit & Permanent Documentation | `COMPLETED` | 100% | Baseline committed & pushed (`067bf35`). |
| **Phase 1** | Core MVP (P1) — Onboarding, Themes, Core Widgets, Icons, Walls, Restore | `COMPLETED` | 100% | User confirmed tested on `v0.1.0-alpha.1` (2026-12-23). |
| **Phase 2** | Power Features (P2) — Launcher, Glass Engine, Nav Bar, AI Theme, Backup | `NEEDS TESTING` | ~90% | Implemented in `v0.2.0-alpha.1` (`712ea9a`); included in `v0.3.0-alpha.1`. Pending real-device QA. |
| **Phase 3** | Ecosystem & Monetization (P3) — Overlays, Smart Folders, AI Quotas, Community, Billing | `NEEDS TESTING` | ~90% | All P3 modules implemented in `v0.3.0-alpha.1` (`20/20` unit tests, `0` lint errors). Zero-cost offline/preview modes active; live Play Billing / cloud moderation require external accounts. |

---

## Area-by-Area Status

| Area | Requirements | Status | Notes |
|---|---|---|---|
| Repository & Docs Foundation | Audit, 16 Markdown docs | `COMPLETED` | Synced with Phase 3 (`v0.3.0-alpha.1`). |
| Android Project & CI | 20 Gradle modules, GitHub Actions release pipeline | `COMPLETED` | Automated APK pre-release on `v*` tags. |
| Phase 1 Core MVP (P1) | `FR-001`–`FR-005`, `FR-101`–`FR-107`, `FR-201`–`FR-203`, `FR-301`–`FR-302`, `FR-701` | `COMPLETED` | User confirmed tested (`v0.1.0-alpha.1`). |
| Phase 2 Power Features (P2) | `FR-108`–`FR-111`, `FR-204`, `FR-303`–`FR-304`, `FR-401`–`FR-402`, `FR-501`–`FR-502`, `FR-601`, `FR-702` | `NEEDS TESTING` | Bundled in `v0.3.0-alpha.1`. |
| Status Pill, Edge Lighting & Charging Overlays (P3) | `FR-403` | `NEEDS TESTING` | Original naming (no Apple marks), OFF by default, respects reduced motion. |
| Launcher Transitions, Smart Folders & Layout Backup (P3) | `FR-503` | `NEEDS TESTING` | `SmartFolderCategorizer`, `slide`/`depth`/`scale` options, backup payload v2. |
| AI Wallpapers, Icon Styles, Safety Filter, Quotas & Report (P3) | `FR-602` | `NEEDS TESTING` | 5/day local quota, `PromptSafetyFilter`, procedural wallpaper apply, report dialog. |
| Community Showcase & Moderation (P3) | `FR-703` | `NEEDS TESTING` | Offline showcase + submission moderation queue (`pending_moderation`) + report flagging. |
| Monetization / Plus Preview & Billing Contract (P3) | `FR-704` | `PARTIALLY COMPLETED` | Clean `BillingRepository` contract + UI preview + `/v1/billing/verify` stub; live charges require Play Console merchant account. |

---

## Production Readiness Gaps (External / Zero-Cost Boundaries)
1. **Real-device QA:** Run Phase 2 & 3 checks on physical phones (Launcher daily use, special-permissions-refused matrix, Android 17 Advanced Protection, overlays & battery impact).
2. **External services deferred for zero cost:** Firebase Auth/Firestore cloud backup & live community DB, Cloudflare Worker deployment for `GEMINI_API_KEY`, Play Console merchant setup for live Play Billing, and Open-Meteo commercial licensing check before monetized launch.
3. **Release signing:** Upload keystore + Play Console listing & Privacy Policy URL required prior to Play Store publication.
