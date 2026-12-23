# DECISION_LOG.md — Architecture Decision Records (ADRs)

> Records every meaningful product, technical, and architectural decision.

---

## Accepted Decisions (from `widgets.pdf` v1.0)

### `DEC-001` — Build Native Android (Kotlin + Jetpack Compose) with Optional Built-in Launcher
- **Date:** 2026-12-23 (sourced from `widgets.pdf` Dec 2026)
- **Status:** `ACCEPTED`
- **Problem:** Deliver full-phone personalization (themes, widgets, icons, wallpapers, glass effects, optional nav bar, launcher) within non-rooted Android constraints.
- **Alternatives:**
  1. Cross-platform (Flutter/React Native) — weaker ergonomics for Jetpack Glance widgets, `AppWidgetHost` launchers, AGSL shaders, and `AccessibilityService`.
  2. Widgets/wallpapers-only native app — cannot apply full icon packs cleanly (shortcuts only).
  3. Native Kotlin + Jetpack Compose + MVVM + Glance + optional built-in launcher (Phase 2).
- **Selected Approach:** Option 3 (`minSdk = 29`, `targetSdk >= 36`, test on API 37).
- **Reason:** Best platform fidelity, widget/launcher integration, performance (60 fps / < 2 s cold start), and Play Store compliance.
- **Consequences:** Higher engineering effort in Phase 2 for the launcher, mitigated by strictly phasing it after Phase 1 MVP is verified.

### `DEC-007` — Keep Accessibility-Based Nav Bar & Overlays Strictly Optional (Phase 2/3)
- **Date:** 2026-12-23 (sourced from `widgets.pdf` Dec 2026)
- **Status:** `ACCEPTED`
- **Problem:** Custom navigation bar styling requires `AccessibilityService`, which carries Play Console review risk and is blocked under Android 17 Advanced Protection for non-accessibility tools.
- **Alternatives:**
  1. Make custom nav bar a core/required feature — risks Play Store rejection or broken app experience.
  2. Omit completely — loses a requested power-user feature.
  3. Keep optional, off by default, behind prominent disclosure & explicit consent in Phase 2/3.
- **Selected Approach:** Option 3. Zero personal data collected; rest of app works 100% if denied or blocked.
- **Consequences:** Play Console Accessibility declaration must be prepared before releasing Phase 2.

### `DEC-008` — GitHub-Centric Continuous Documentation Workflow
- **Date:** 2026-12-23
- **Status:** `ACCEPTED`
- **Problem:** Project must remain fully understandable and resumable across AI models, accounts, environments, and session interruptions.
- **Selected Approach:** Maintain 16 cross-linked Markdown docs in `main`, led by `AGENTS.md` and `SESSION_HANDOFF.md`, updated on every milestone.
- **Consequences:** Small documentation overhead per task; eliminates reliance on ephemeral chat memory.

---

## Pending Decisions (Must Resolve Before Relevant Phase)

### `DEC-002` — Official App Display Name & `applicationId`
- **Date:** 2026-12-23
- **Status:** `PENDING` (needed before `TASK-101`)
- **Problem:** Repository is named `Widgetz`, but `widgets.pdf` does not define a final brand name or reverse-DNS `applicationId`.
- **Alternatives:** `Widgetz` (`com.widgetz.app` / personal domain) vs. another custom name.
- **Consequences:** Changing `applicationId` after Play Store publication is not possible; decide before scaffolding.

### `DEC-003` — Weather API Provider & Key Handling (P1)
- **Date:** 2026-12-23
- **Status:** `PENDING` (needed before `TASK-111`)
- **Problem:** `FR-104` requires current/hourly/weekly weather data.
- **Alternatives:**
  1. Open-Meteo (free/no key for non-commercial use; check licensing for commercial app).
  2. OpenWeatherMap / WeatherAPI via server-side proxy (protects API key; adds hosting cost).
  3. Mock/static weather provider during early UI development, swappable via interface.
- **Consequences:** Impacts Phase 1 backend requirements and commercial licensing.

### `DEC-004` — Phase 1 Content & Artwork Strategy
- **Date:** 2026-12-23
- **Status:** `PENDING` (needed before `TASK-108`, `TASK-112`, `TASK-114`)
- **Problem:** `widgets.pdf` requires original artwork (no Apple assets/names) for themes, wallpapers, 6 icon packs, and quotes.
- **Alternatives:** Bundle lightweight vector/generated originals locally in Phase 1 (supports offline-first) vs. fetch from Firebase Storage.
- **Consequences:** Local bundling keeps APK offline-ready and avoids backend setup in Phase 1, though APK size must be monitored.

### `DEC-005` — Phase 1 Firebase Scope
- **Date:** 2026-12-23
- **Status:** `PENDING` (needed before `TASK-101`)
- **Problem:** `widgets.pdf` lists Firebase (optional Auth, Firestore, Storage, Remote Config, Crashlytics) in §8, while Phase 1 requires core features to work offline with no sign-in.
- **Alternatives:** Defer all Firebase to Phase 2 (strictly offline Phase 1) vs. integrate Crashlytics/Remote Config in Phase 1.
- **Consequences:** Deferring keeps Phase 1 faster to build and test without cloud project setup.

### `DEC-006` — Supporting Libraries & Backend Runtime
- **Date:** 2026-12-23
- **Status:** `PENDING` (needed before `TASK-101` / Phase 2)
- **Problem:** `widgets.pdf` leaves DI framework, image loader, HTTP client, and server-side proxy runtime unspecified.
- **Proposed Candidates:** Hilt (DI), Coil (Compose images), Ktor Client or Retrofit+OkHttp (HTTP), Kotlinx Serialization (JSON), Firebase Cloud Functions (P2/P3 backend proxy).
- **Consequences:** Document final selections here and in `TECHNICAL_ARCHITECTURE.md` once confirmed.
