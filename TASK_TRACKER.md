# TASK_TRACKER.md

> Granular task backlog across Phases 0–3.
> Status values: `NOT STARTED`, `IN PROGRESS`, `PARTIALLY COMPLETED`, `COMPLETED`, `BLOCKED`, `NEEDS TESTING`, `VERIFIED`.
> Priority values: `Critical`, `High`, `Medium`, `Low`.

---

## Phase 0 — Repository Audit & Documentation Foundation

| Task ID | Description | Priority | Dependencies | Phase | Status | Completed |
|---|---|---|---|---|---|---|
| `TASK-001` | Inspect repository files, Git history, GitHub metadata, and local VM Android toolchain | Critical | None | Phase 0 | `COMPLETED` | 2026-12-23 |
| `TASK-002` | Read and extract all requirements, screen specs, platform limits, permissions, and reference links from `widgets.pdf` | Critical | `TASK-001` | Phase 0 | `COMPLETED` | 2026-12-23 |
| `TASK-003` | Create permanent GitHub documentation structure (16 Markdown files including `PROJECT_AUDIT.md`) and push to `main` | Critical | `TASK-002` | Phase 0 | `COMPLETED` | 2026-12-23 |

---

## Phase 1 — Core MVP (P1 First Release)

| Task ID | Description | Priority | Dependencies | Phase | Status | Completed |
|---|---|---|---|---|---|---|
| `TASK-100` | Resolve open setup decisions with zero-cost choices (`DEC-002`–`DEC-006`) | Critical | `TASK-003` | Phase 1 | `COMPLETED` | 2026-12-23 |
| `TASK-101` | Add `.gitignore`, Gradle wrapper `8.11.1`, version catalog, and multi-module Compose scaffold | Critical | `TASK-100` | Phase 1 | `COMPLETED` | 2026-12-23 |
| `TASK-102` | Set up GitHub Actions CI workflow (unit tests, debug APK artifact, lint, pre-release on `v*` tags) | High | `TASK-101` | Phase 1 | `COMPLETED` | 2026-12-23 |
| `TASK-103` | Build `core:designsystem` | Critical | `TASK-101` | Phase 1 | `COMPLETED` | 2026-12-23 |
| `TASK-104` | Build `core:database`, `core:datastore`, `core:network`, and `core:data` + unit tests | Critical | `TASK-101` | Phase 1 | `COMPLETED` | 2026-12-23 |
| `TASK-105` | Build `core:permissions` and `core:restore` | High | `TASK-104` | Phase 1 | `COMPLETED` | 2026-12-23 |
| `TASK-106` | Build `app` floating 5-tab navigation shell + Profile/Settings entry + launcher icon | High | `TASK-103` | Phase 1 | `COMPLETED` | 2026-12-23 |
| `TASK-107` | Implement Onboarding flow (`FR-001`) | High | `TASK-103`, `TASK-104`, `TASK-106` | Phase 1 | `COMPLETED` | 2026-12-23 |
| `TASK-108` | Implement Home / Discover screen (`FR-003`) | High | `TASK-104`, `TASK-106` | Phase 1 | `COMPLETED` | 2026-12-23 |
| `TASK-109` | Build Widget Studio editor & gallery (`FR-101`) | Critical | `TASK-103`, `TASK-104` | Phase 1 | `COMPLETED` | 2026-12-23 |
| `TASK-110` | Implement Clock, Battery/Storage, Notes/To-Do/Quotes/Countdown Glance widgets (`FR-102`, `FR-105`, `FR-107`) | Critical | `TASK-109` | Phase 1 | `COMPLETED` | 2026-12-23 |
| `TASK-111` | Implement Date/Calendar, Weather (Open-Meteo), Photos Glance widgets (`FR-103`, `FR-104`, `FR-106`) | Critical | `TASK-105`, `TASK-109` | Phase 1 | `COMPLETED` | 2026-12-23 |
| `TASK-112` | Implement Icon Studio & 6 ready-made packs + shortcut disclosure flow (`FR-201`, `FR-202`) | High | `TASK-103`, `TASK-104` | Phase 1 | `COMPLETED` | 2026-12-23 |
| `TASK-113` | Implement Custom Icon Maker (`FR-203`) | Medium | `TASK-112` | Phase 1 | `COMPLETED` | 2026-12-23 |
| `TASK-114` | Implement Static Wallpapers & One-Tap Bundled Themes checklist (`FR-301`, `FR-302`) | High | `TASK-105`, `TASK-108`, `TASK-110`, `TASK-112` | Phase 1 | `COMPLETED` | 2026-12-23 |
| `TASK-115` | Implement Settings, Permission Manager, Restore entry, Help & Feedback (`FR-701`) | High | `TASK-105`, `TASK-106` | Phase 1 | `COMPLETED` | 2026-12-23 |
| `TASK-116` | Phase 1 QA (`v0.1.0-alpha.1`): CI green + user confirmed testing complete | Critical | `TASK-107`–`TASK-115` | Phase 1 | `VERIFIED` | 2026-12-23 |

---

## Phase 2 — Power Features (P2 Second Release)

| Task ID | Description | Priority | Dependencies | Phase | Status | Completed |
|---|---|---|---|---|---|---|
| `TASK-201` | Build API-tiered Liquid Glass rendering engine (`:core:glass`, `FR-402`, Low/Balanced/High presets, API 37.2 reflection hook, AGSL shader, unit tests) | High | Phase 1 `VERIFIED` | Phase 2 | `COMPLETED` | 2026-12-23 |
| `TASK-202` | Build custom Home Screen Launcher (`:feature:launcher`, `FR-501`: 4×5–6×8 grid, pager, dock, folders, A–Z drawer, `ROLE_HOME`) | Critical | Phase 1 `VERIFIED` | Phase 2 | `NEEDS TESTING` | — |
| `TASK-203` | Add Launcher gestures, hide apps, lock layout, notification dots (`FR-502`) & `appfilter.xml` parser (`FR-204`, unit tests) | High | `TASK-202` | Phase 2 | `NEEDS TESTING` | — |
| `TASK-204` | Implement Quick Controls Glance widget (`FR-108`: torch, Wi-Fi/BT/sound panels) | Medium | Phase 1 `VERIFIED` | Phase 2 | `NEEDS TESTING` | — |
| `TASK-205` | Implement Music Glance widget (`FR-109` via optional `NotificationListenerService`) | High | Phase 1 `VERIFIED` | Phase 2 | `NEEDS TESTING` | — |
| `TASK-206` | Implement Steps/Habits (`FR-110` Room v2) & Search/Apps/Contacts (`FR-111`) Glance widgets | Medium | Phase 1 `VERIFIED` | Phase 2 | `NEEDS TESTING` | — |
| `TASK-207` | Build Nav Bar Studio & optional zero-data `AccessibilityService` overlay (`:feature:navbar`, `FR-401`, OFF by default, disclosure + consent) | High | `TASK-201` | Phase 2 | `NEEDS TESTING` | — |
| `TASK-208` | Implement Live Parallax `WallpaperService` (`FR-303`) & Auto-changing `WorkManager` worker (`FR-304`) | Medium | Phase 1 `VERIFIED` | Phase 2 | `NEEDS TESTING` | — |
| `TASK-209` | Build zero-secret AI Theme Studio (`:feature:ai`, `FR-601`: photo palette + local generator + `backend/gemini-proxy/worker.js` template) | High | Zero-cost architecture | Phase 2 | `NEEDS TESTING` | — |
| `TASK-210` | Build offline JSON Export/Import backup (`LocalBackupManager`), `CloudBackupRepository` contract & `docs/account-deletion.html` (`FR-702`) | High | Room v2 | Phase 2 | `NEEDS TESTING` | — |
| `TASK-211` | Phase 2 QA: unit tests (`16/16` passed), debug APK built (`v0.2.0-alpha.1`), lint (`0` errors) — **pending:** daily launcher & special-permissions-refused device QA | Critical | `TASK-201`–`TASK-210` | Phase 2 | `PARTIALLY COMPLETED` | — |

---

## Phase 3 — Ecosystem, Overlays & Monetization (P3 Later)

| Task ID | Description | Priority | Dependencies | Phase | Status | Completed |
|---|---|---|---|---|---|---|
| `TASK-301` | Implement island-style pill, edge lighting, and charging animation overlays (`FR-403`) | Medium | Phase 2 `VERIFIED` | Phase 3 | `NOT STARTED` | — |
| `TASK-302` | Implement launcher page transitions, smart folders, and layout backup (`FR-503`) | Medium | `TASK-202`, `TASK-210` | Phase 3 | `NOT STARTED` | — |
| `TASK-303` | Implement AI wallpapers & icon styles with quotas, content filtering, and report button (`FR-602`) | Medium | `TASK-209`, `TASK-305` | Phase 3 | `NOT STARTED` | — |
| `TASK-304` | Build Community Gallery & Creator Store with moderation queue and reporting (`FR-703`) | High | `TASK-210` | Phase 3 | `NOT STARTED` | — |
| `TASK-305` | Integrate Google Play Billing with server-side purchase verification (`FR-704`) | Critical | Backend setup | Phase 3 | `NOT STARTED` | — |
| `TASK-306` | Phase 3 QA & Play Console compliance audit | Critical | `TASK-301`–`TASK-305` | Phase 3 | `NOT STARTED` | — |
