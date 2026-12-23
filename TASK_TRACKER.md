# TASK_TRACKER.md

> Granular task backlog across Phases 0–3.
> Status values: `NOT STARTED`, `IN PROGRESS`, `PARTIALLY COMPLETED`, `COMPLETED`, `BLOCKED`, `NEEDS TESTING`, `VERIFIED`.

---

## Phase 0 — Repository Audit & Documentation Foundation

| Task ID | Description | Priority | Phase | Status | Completed |
|---|---|---|---|---|---|
| `TASK-001`–`TASK-003` | Audit repository, read `widgets.pdf`, create 16 permanent Markdown docs (`067bf35`) | Critical | Phase 0 | `COMPLETED` | 2026-12-23 |

---

## Phase 1 — Core MVP (P1 First Release)

| Task ID | Description | Priority | Phase | Status | Completed |
|---|---|---|---|---|---|
| `TASK-100`–`TASK-115` | Zero-cost decisions, 15-module app, Onboarding, Discover, Widget Studio, 6 Glance widgets, Icon Studio, Wallpapers, Restore, Settings, CI | Critical | Phase 1 | `COMPLETED` | 2026-12-23 |
| `TASK-116` | Phase 1 QA (`v0.1.0-alpha.1`): CI green + user confirmed testing complete | Critical | Phase 1 | `VERIFIED` | 2026-12-23 |

---

## Phase 2 — Power Features (P2 Second Release)

| Task ID | Description | Priority | Phase | Status | Completed |
|---|---|---|---|---|---|
| `TASK-201` | API-tiered Liquid Glass rendering engine (`:core:glass`, `FR-402`, unit tests) | High | Phase 2 | `COMPLETED` | 2026-12-23 |
| `TASK-202` | Custom Home Screen Launcher (`:feature:launcher`, `FR-501`) | Critical | Phase 2 | `NEEDS TESTING` | — |
| `TASK-203` | Launcher gestures, hide apps, lock layout, notification dots (`FR-502`) & `appfilter.xml` parser (`FR-204`) | High | Phase 2 | `NEEDS TESTING` | — |
| `TASK-204`–`TASK-206` | 4 secondary Glance widgets (`FR-108`–`FR-111`: Quick Controls, Music, Habits, Search/Contacts) | High | Phase 2 | `NEEDS TESTING` | — |
| `TASK-207` | Nav Bar Studio & optional zero-data `AccessibilityService` (`:feature:navbar`, `FR-401`) | High | Phase 2 | `NEEDS TESTING` | — |
| `TASK-208` | Live Parallax `WallpaperService` (`FR-303`) & Auto-changing worker (`FR-304`) | Medium | Phase 2 | `NEEDS TESTING` | — |
| `TASK-209` | Zero-secret AI Theme Studio (`:feature:ai`, `FR-601`) & proxy template (`backend/gemini-proxy/worker.js`) | High | Phase 2 | `NEEDS TESTING` | — |
| `TASK-210` | Offline JSON Export/Import backup (`LocalBackupManager`), `CloudBackupRepository` & `docs/account-deletion.html` (`FR-702`) | High | Phase 2 | `NEEDS TESTING` | — |
| `TASK-211` | Phase 2 QA: unit tests, APK build & lint passed; device QA pending | Critical | Phase 2 | `PARTIALLY COMPLETED` | — |

---

## Phase 3 — Ecosystem, Overlays & Monetization (P3 Later)

| Task ID | Description | Priority | Phase | Status | Completed |
|---|---|---|---|---|---|
| `TASK-301` | Status Pill (Music/Timer/Charging), Notification Edge Lighting & Charging Animation (`:feature:navbar`, `FR-403`, OFF by default, reduced motion) — wired in `StudioSettingsScreen` | Medium | Phase 3 | `NEEDS TESTING` | — |
| `TASK-302` | Launcher page transitions (`slide`/`depth`/`scale` + reduced motion), `SmartFolderCategorizer` wired in Launcher & Backup Payload v2 (`FR-503`) + unit tests | Medium | Phase 3 | `NEEDS TESTING` | — |
| `TASK-303` | AI wallpapers & icon swatches, `PromptSafetyFilter`, `AiQuotaPolicy` (5/day), unit tests & report button (`FR-602`) | Medium | Phase 3 | `NEEDS TESTING` | — |
| `TASK-304` | Community Gallery & Creator Store showcase (`:feature:community`, `FR-703`) with moderation queue & reporting + unit tests | High | Phase 3 | `NEEDS TESTING` | — |
| `TASK-305` | Widgetz Plus preview UI, `BillingRepository` contract (`FR-704`), `/v1/billing/verify` & `/v1/reports` backend stubs (live Play Billing requires merchant account) | Critical | Phase 3 | `PARTIALLY COMPLETED` | — |
| `TASK-306` | Phase 3 QA (`v0.3.0-alpha.1` / `v0.3.1-alpha.1`): dual `standard`/`full` flavors verified in CI (`51328526875`) — **pending:** real-device QA & live Play Console compliance audit | Critical | Phase 3 | `PARTIALLY COMPLETED` | — |
| `TASK-307` | Post-audit wiring fixes (`069b0d0`): render `Phase3OverlaysSection`, wire Launcher smart folders/transitions, complete Backup v2 export/import, add `BackupPayloadCodecTest` & `LauncherPageTransitionTest`, sync stale docs — CI `51329798727` PASSED | High | Phase 3 | `NEEDS TESTING` | — |
