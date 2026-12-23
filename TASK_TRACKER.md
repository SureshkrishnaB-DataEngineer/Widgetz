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
| `TASK-100` | Resolve open setup decisions (`DEC-002` app name/package ID, `DEC-003` weather provider, `DEC-004` asset pipeline, `DEC-005` Phase 1 Firebase scope) | Critical | `TASK-003` | Phase 1 | `NOT STARTED` | — |
| `TASK-101` | Add `.gitignore`, Gradle wrapper, version catalog (`libs.versions.toml`), and multi-module Kotlin/Jetpack Compose scaffold (`minSdk = 29`, `targetSdk = 36`) | Critical | `TASK-100` | Phase 1 | `NOT STARTED` | — |
| `TASK-102` | Set up GitHub Actions CI workflow (build, lint, unit tests) | High | `TASK-101` | Phase 1 | `NOT STARTED` | — |
| `TASK-103` | Build `core:designsystem` (Liquid Glass tokens, `#5B4BE1`/`#19B5C9`/`#17152F`, Light/Dark/AMOLED/System modes, Material You opt-in, Reduce transparency, 8 dp grid, shared loading/empty/error/offline components) | Critical | `TASK-101` | Phase 1 | `NOT STARTED` | — |
| `TASK-104` | Build `core:database` (Room entities, DAOs, initial schema) and `core:datastore` (user preferences) | Critical | `TASK-101` | Phase 1 | `NOT STARTED` | — |
| `TASK-105` | Build `core:permissions` (runtime permission state reader, rationale sheet helper, zero launch-time prompts) and `core:restore` (snapshot + "Restore my original look" engine) | High | `TASK-104` | Phase 1 | `NOT STARTED` | — |
| `TASK-106` | Build `app` floating 5-tab navigation shell (Home, Widgets, Icons, Walls, Studio placeholder) + Profile/Settings entry | High | `TASK-103` | Phase 1 | `NOT STARTED` | — |
| `TASK-107` | Implement Onboarding flow (`FR-001`: ≤ 3 steps, Skip always visible, zero sign-in/permissions) | High | `TASK-103`, `TASK-104`, `TASK-106` | Phase 1 | `NOT STARTED` | — |
| `TASK-108` | Implement Home / Discover screen (`FR-003`: hero card, search, filter chips, 2-column grid, long-press save, favourites) | High | `TASK-104`, `TASK-106` | Phase 1 | `NOT STARTED` | — |
| `TASK-109` | Build Widget Studio editor & gallery (`FR-101`: live preview on chosen wallpaper, Style/Colour/Font/Actions tabs, sliders, undo/redo/reset/save preset, pin widget flow) | Critical | `TASK-103`, `TASK-104` | Phase 1 | `NOT STARTED` | — |
| `TASK-110` | Implement P1 widgets via Jetpack Glance + `WorkManager`: Clock/World Clock (`FR-102`), Battery/Storage (`FR-105`), Notes/To-Do/Quotes/Countdown (`FR-107`) | Critical | `TASK-109` | Phase 1 | `NOT STARTED` | — |
| `TASK-111` | Implement P1 permission/picker widgets: Date/Calendar (`FR-103`), Weather (`FR-104` + offline cache), Photos (`FR-106` via Photo Picker) | Critical | `TASK-105`, `TASK-109` | Phase 1 | `NOT STARTED` | — |
| `TASK-112` | Implement Icon Studio & 6 ready-made icon packs (`FR-201`), search, per-app override, and shortcut apply disclosure flow (`FR-202`) | High | `TASK-103`, `TASK-104` | Phase 1 | `NOT STARTED` | — |
| `TASK-113` | Implement Custom Icon Maker (`FR-203`: photo or symbol, background, shape, border, label) | Medium | `TASK-112` | Phase 1 | `NOT STARTED` | — |
| `TASK-114` | Implement Static Wallpapers (`FR-301`: categories, favourites, crop, home/lock/both) & One-Tap Bundled Themes checklist (`FR-302`) | High | `TASK-105`, `TASK-108`, `TASK-110`, `TASK-112` | Phase 1 | `NOT STARTED` | — |
| `TASK-115` | Implement Settings, Permission Manager, Language picker, Help & Feedback (`FR-701`) | High | `TASK-105`, `TASK-106` | Phase 1 | `NOT STARTED` | — |
| `TASK-116` | Phase 1 QA: unit tests, Compose UI tests, accessibility & performance audit, and real-device verification across 5 OEM brands (reboot widget persistence + apply/undo) | Critical | `TASK-107`–`TASK-115` | Phase 1 | `NOT STARTED` | — |

---

## Phase 2 — Power Features (P2 Second Release)

| Task ID | Description | Priority | Dependencies | Phase | Status | Completed |
|---|---|---|---|---|---|---|
| `TASK-201` | Build API-tiered Liquid Glass rendering engine (`FR-402`: API 37.2 `setBackdropRenderEffect`, API 33+ AGSL shaders, API 31–32 blur, fallback translucent panel, Low/Balanced/High presets) | High | Phase 1 `VERIFIED` | Phase 2 | `NOT STARTED` | — |
| `TASK-202` | Build custom Home Screen Launcher (`FR-501`: 4x5–6x8 grid, pages, dock, folders, A–Z drawer, `AppWidgetHost`, `ROLE_HOME`) | Critical | Phase 1 `VERIFIED` | Phase 2 | `NOT STARTED` | — |
| `TASK-203` | Add Launcher gestures, hide apps, lock layout, notification dots (`FR-502`) & full icon pack + 3rd-party pack import (`FR-204`) | High | `TASK-202` | Phase 2 | `NOT STARTED` | — |
| `TASK-204` | Implement Quick Controls widget (`FR-108`: torch, Wi-Fi/Bluetooth/sound panels) | Medium | Phase 1 `VERIFIED` | Phase 2 | `NOT STARTED` | — |
| `TASK-205` | Implement Music widget (`FR-109` via `NotificationListenerService`) | High | Phase 1 `VERIFIED` | Phase 2 | `NOT STARTED` | — |
| `TASK-206` | Implement Steps/Habits widget (`FR-110` via Health Connect) & Search/Apps/Contacts widget (`FR-111` via Contact picker) | Medium | Phase 1 `VERIFIED` | Phase 2 | `NOT STARTED` | — |
| `TASK-207` | Build Nav Bar Studio & optional `AccessibilityService` overlay (`FR-401`: off by default, disclosure/consent, auto-hide, zero data collection) | High | `TASK-201` | Phase 2 | `NOT STARTED` | — |
| `TASK-208` | Implement Live, Parallax & Depth Wallpapers (`FR-303`) & Auto-changing wallpapers (`FR-304`) | Medium | Phase 1 `VERIFIED` | Phase 2 | `NOT STARTED` | — |
| `TASK-209` | Deploy server-side proxy & implement Gemini AI Theme Generator (`FR-601`: from photo & text prompt) | High | Backend setup | Phase 2 | `NOT STARTED` | — |
| `TASK-210` | Configure Firebase Auth/Firestore/Storage + optional sign-in, cloud backup, export/import, share links, and **in-app + web account deletion** (`FR-702`) | High | Backend setup | Phase 2 | `NOT STARTED` | — |
| `TASK-211` | Phase 2 QA: daily-driver launcher test across OEMs + full special-permissions-refused matrix + Android 17 Advanced Protection check | Critical | `TASK-201`–`TASK-210` | Phase 2 | `NOT STARTED` | — |

---

## Phase 3 — Ecosystem, Overlays & Monetization (P3 Later)

| Task ID | Description | Priority | Dependencies | Phase | Status | Completed |
|---|---|---|---|---|---|---|
| `TASK-301` | Implement island-style pill, edge lighting, and charging animation overlays (`FR-403`) | Medium | Phase 2 `VERIFIED` | Phase 3 | `NOT STARTED` | — |
| `TASK-302` | Implement launcher page transitions, smart folders, and layout backup (`FR-503`) | Medium | `TASK-202`, `TASK-210` | Phase 3 | `NOT STARTED` | — |
| `TASK-303` | Implement AI wallpapers & icon styles with quotas, content filtering, and report button (`FR-602`) | Medium | `TASK-209`, `TASK-305` | Phase 3 | `NOT STARTED` | — |
| `TASK-304` | Build Community Gallery & Creator Store with moderation queue and reporting (`FR-703`) | High | `TASK-210` | Phase 3 | `NOT STARTED` | — |
| `TASK-305` | Integrate Google Play Billing (monthly, yearly, one-time) with server-side purchase verification (`FR-704`) | Critical | Backend setup | Phase 3 | `NOT STARTED` | — |
| `TASK-306` | Phase 3 QA & Play Console compliance audit (moderation, billing sandbox, Accessibility, Data Safety, Privacy Policy) | Critical | `TASK-301`–`TASK-305` | Phase 3 | `NOT STARTED` | — |
