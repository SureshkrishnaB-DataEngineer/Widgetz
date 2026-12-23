# DEVELOPMENT_PLAN.md

> Phased build roadmap aligned directly with [`widgets.pdf`](widgets.pdf) §10.
> **Rule:** Never begin Phase `N+1` until Phase `N` meets its exit criteria and is verified on real hardware (as explicitly instructed in `widgets.pdf` p.8).

---

## Phase 0 — Repository Audit & Documentation Foundation

- **Objective:** Audit the existing repository, capture every specification detail from `widgets.pdf`, and establish a permanent GitHub-based documentation system for continuous AI development.
- **Features Included:** None (documentation only).
- **Tasks Required:** `TASK-001` through `TASK-003` (see [`TASK_TRACKER.md`](TASK_TRACKER.md)).
- **Dependencies:** Access to `widgets.pdf` and GitHub remote `origin`.
- **Expected Results:** 16 cross-linked Markdown docs reflecting verified repo state and risks.
- **Testing Requirements:** Manual cross-check against all 8 pages of `widgets.pdf`, internal link check, secret scan, `git status` verification.
- **Completion Criteria:** All required docs committed and pushed to `main`.
- **Current Status:** `COMPLETED` *(final push tracked in git log)*.

---

## Phase 1 — Core MVP (P1 First Release)

- **Objective:** Deliver a polished, offline-capable personalization app covering onboarding, theme discovery, 6 core customizable widgets, 6 icon packs + custom icon maker + shortcut apply, static wallpapers + one-tap theme checklists, settings/permission manager, and one-tap restore.
- **Features Included:** `FR-001`–`FR-005`, `FR-101`–`FR-107`, `FR-201`–`FR-203`, `FR-301`–`FR-302`, `FR-701`.
- **Tasks Required:** `TASK-101` through `TASK-116` (see [`TASK_TRACKER.md`](TASK_TRACKER.md)).
- **Dependencies:** Decisions on app name/`applicationId`, weather API provider, asset bundling strategy, and Phase 1 Firebase scope (`DEC-002`–`DEC-005`).
- **Expected Results:** Installable debug/release APK running smoothly on Android 10–17 (`minSdk = 29`, `targetSdk = 36`) with all Phase 1 screens supporting loading, empty, error, and offline states.
- **Testing Requirements:**
  - Unit tests for ViewModels, Room DAOs, repositories, weather caching, countdown/date calculations, and restore snapshot logic.
  - Compose UI tests for Onboarding, Discover search/filters, Widget Studio sliders/undo-redo, Icon Studio, and Permission Manager.
  - Real-device verification across **5 phone brands** (e.g. Samsung, Xiaomi, Oppo/Vivo/Realme, OnePlus, Motorola/Pixel) including reboot persistence.
  - Performance (< 2 s cold start on mid-range, ≥ 60 fps scrolling/editing) and accessibility checks (TalkBack, large font, 4.5:1 contrast, reduced motion, Reduce transparency).
- **Completion Criteria (`widgets.pdf` §10):**
  - Every P1 screen demonstrated working on real device(s).
  - Widgets survive a device restart.
  - Apply and undo ("Restore my original look") work reliably on **5 phone brands**.
- **Current Status:** `COMPLETED` *(CI passed on `v0.1.0-alpha.1`; user confirmed tested on 2026-12-23).*

---

## Phase 2 — Power Features (P2 Second Release)

- **Objective:** Unlock deep customization: built-in home screen launcher, API-tiered Liquid Glass rendering engine, secondary widgets, optional Accessibility nav bar overlay, live/auto-changing wallpapers, Gemini AI theme generator, and optional cloud backup/sharing.
- **Features Included:** `FR-108`–`FR-111`, `FR-204`, `FR-303`–`FR-304`, `FR-401`–`FR-402`, `FR-501`–`FR-502`, `FR-601`, `FR-702`.
- **Tasks Required:** `TASK-201` through `TASK-211` (see [`TASK_TRACKER.md`](TASK_TRACKER.md)).
- **Dependencies:**
  - Phase 1 `COMPLETED` and `VERIFIED`.
  - Optional backend proxy deployed for live Gemini calls (zero-cost on-device fallback works immediately; template in `backend/gemini-proxy/worker.js`).
  - Optional Firebase project configured when enabling cloud backup (`docs/account-deletion.html` placeholder ready).
- **Expected Results:** Daily-driver stable launcher, smooth tiered glass engine (API 37.2 backdrop blur down to translucent fallback), optional nav bar with explicit consent flow.
- **Testing Requirements:**
  - Launcher stability & gesture tests on multiple OEM brands (Samsung, Xiaomi, Oppo/Vivo/Realme, OnePlus, Motorola, Pixel).
  - Permission-denial matrix test: verify the entire app works cleanly with **all** special permissions refused (Accessibility, Notification Listener, Health Connect, `ROLE_HOME`).
  - Android 17 Advanced Protection behaviour check for Accessibility blocking.
  - Gemini proxy security review (no API key inside APK).
- **Completion Criteria (`widgets.pdf` §10):**
  - Launcher is stable for daily use.
  - App works cleanly with all special permissions refused.
- **Current Status:** `NEEDS TESTING` *(19 modules implemented, `16/16` unit tests passed, `0` lint errors, `v0.2.0-alpha.1` built).*

---

## Phase 3 — Ecosystem, Overlays & Monetization (P3 Later)

- **Objective:** Add dynamic overlays, advanced launcher features, community setup gallery/creator store with moderation, Google Play Billing, and AI wallpapers/icon generation.
- **Features Included:** `FR-403`, `FR-503`, `FR-602`, `FR-703`, `FR-704`.
- **Tasks Required:** `TASK-301` through `TASK-306` (see [`TASK_TRACKER.md`](TASK_TRACKER.md)).
- **Dependencies:**
  - Phase 2 `COMPLETED` and `VERIFIED`.
  - Backend billing verification service & content moderation pipeline.
  - Legal/privacy policy updates and Play Console declarations (Accessibility, Billing, Data Safety, AI reporting).
- **Expected Results:** Sustainable creator & subscription ecosystem with compliant moderation, reporting, and server-verified billing.
- **Testing Requirements:**
  - Play Billing sandbox tests (monthly, yearly, one-time, restore purchases, cancellation).
  - Moderation & abuse reporting end-to-end tests (AI content filtering + community gallery).
  - Full privacy/Play Console pre-launch audit (zero personal data from Accessibility, ad placement checks, account deletion).
- **Completion Criteria (`widgets.pdf` §10):**
  - Moderation, billing, and privacy checks pass.
- **Current Status:** `NEEDS TESTING` *(all P3 features implemented across 20 modules with `standard`/`full` flavors per `DEC-009`; `v0.3.1-alpha.1` CI green. Latest commit wires `Phase3OverlaysSection`, Launcher smart folders/transitions, and Backup v2 — pending CI confirmation & real-device QA. Live Play Billing/cloud moderation require external Play Console/cloud setup).*
