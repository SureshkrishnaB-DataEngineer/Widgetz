# DECISION_LOG.md — Architecture Decision Records (ADRs)

> Records every meaningful product, technical, and architectural decision.

---

## Accepted Decisions

### `DEC-001` — Build Native Android (Kotlin + Jetpack Compose) with Optional Built-in Launcher
- **Date:** 2026-12-23 (sourced from `widgets.pdf` Dec 2026)
- **Status:** `ACCEPTED`
- **Problem:** Deliver full-phone personalization (themes, widgets, icons, wallpapers, glass effects, optional nav bar, launcher) within non-rooted Android constraints.
- **Alternatives:** Cross-platform (weaker Glance/launcher/AGSL support), widgets-only app (no full icon pack support), native Kotlin + Compose + MVVM + optional Phase 2 launcher.
- **Selected Approach:** Native Kotlin + Jetpack Compose + MVVM + Glance (`minSdk = 29`, `targetSdk = 36`, test on API 37).
- **Reason:** Best platform fidelity, widget/launcher integration, performance (60 fps / < 2 s cold start), and Play Store compliance.
- **Consequences:** Higher engineering effort in Phase 2 for the launcher, mitigated by strictly phasing it after Phase 1 MVP is verified.

### `DEC-002` — Official App Display Name & `applicationId`
- **Date:** 2026-12-23
- **Status:** `ACCEPTED` *(user delegated: "Your choice, zero cost")*
- **Problem:** `widgets.pdf` did not specify a final app display name or reverse-DNS `applicationId`.
- **Alternatives:** Custom brand name vs. matching repository name `Widgetz`.
- **Selected Approach:** Display name `Widgetz`, `applicationId = "com.widgetz.app"`.
- **Reason:** Matches repository name, zero trademark/domain cost, clear and concise.
- **Consequences:** Verify uniqueness on Google Play Console before first store upload.

### `DEC-003` — Zero-Cost Weather API Provider (Open-Meteo)
- **Date:** 2026-12-23
- **Status:** `ACCEPTED` *(user delegated: "Your choice, zero cost")*
- **Problem:** `FR-104` requires current, hourly, and weekly weather data without embedding paid API keys in the APK.
- **Alternatives:** Paid key-based APIs (OpenWeatherMap/WeatherAPI requiring backend proxy & billing), Open-Meteo (free, no API key), static mock only.
- **Selected Approach:** **Open-Meteo** (`api.open-meteo.com/v1/forecast` and `geocoding-api.open-meteo.com/v1/search`) behind an abstract `WeatherDataSource` interface, with Room `weather_cache` offline fallback.
- **Reason:** Completely zero cost, no API key required for non-commercial use, no secrets inside APK, works offline from cache.
- **Consequences:** Before commercial/monetized Play Store launch, verify Open-Meteo commercial terms or swap `WeatherDataSource` to a server-proxied commercial plan.

### `DEC-004` — Zero-Cost Bundled Original Artwork & Content
- **Date:** 2026-12-23
- **Status:** `ACCEPTED` *(user delegated: "Your choice, zero cost")*
- **Problem:** Themes, wallpapers, 6 icon packs, and quotes need original artwork without Apple assets/names or paid stock/CDN fees.
- **Alternatives:** Paid stock/CDN assets vs. locally generated procedural artwork, vector drawables, and curated original quote lists.
- **Selected Approach:** Procedural high-res wallpaper rendering (saved/applied via `WallpaperManager`), programmatic/vector original icon pack styles (Glass, Neon, Flat, Clay, Pastel, Monochrome), and bundled original quote sets.
- **Reason:** Zero cost, 100% original, ultra-small APK size, and 100% offline-ready.
- **Consequences:** Creators/designers can later replace or add curated bitmap packs without changing UI or schema.

### `DEC-005` — Defer Firebase to Phase 2 (100% Offline-First Phase 1)
- **Date:** 2026-12-23
- **Status:** `ACCEPTED` *(user delegated: "Your choice, zero cost")*
- **Problem:** Keep Phase 1 zero cost, fast to build, and free of sign-in/cloud dependencies.
- **Alternatives:** Configure Firebase in Phase 1 vs. defer all Firebase services until Phase 2.
- **Selected Approach:** Defer Firebase (Auth, Firestore, Storage, Remote Config, Crashlytics) to Phase 2. Use Room + DataStore + Open-Meteo only in Phase 1.
- **Reason:** Zero cloud setup cost, aligns with offline-first & no-sign-in requirements.
- **Consequences:** Cloud backup, sharing, and remote config begin in Phase 2 (`TASK-210`).

### `DEC-006` — Phase 1 Toolchain, Supporting Libraries & Language Scope
- **Date:** 2026-12-23
- **Status:** `ACCEPTED` *(user delegated: "Your choice, zero cost")*
- **Problem:** Select zero-cost, Apache/MIT-licensed libraries and localization baseline for Phase 1.
- **Selected Approach:**
  - Toolchain: Gradle `8.11.1`, AGP `8.9.1`, Kotlin `2.1.0`, KSP `2.1.0-1.0.29`, JDK `21`, `compileSdk = 36`, `targetSdk = 36`, `minSdk = 29`.
  - UI & Widgets: Compose BOM `2025.02.00`, Material 3, Navigation Compose `2.8.8`, Glance `1.1.1`, `WorkManager` `2.10.0`.
  - Persistence & Data: Room `2.7.0`, DataStore `1.1.2`, OkHttp `4.12.0`, Kotlinx Serialization `1.7.3`, Coil `2.7.0`.
  - DI: Clean manual `AppContainer` graph (zero extra annotation processor overhead, blazing fast builds, easy to migrate to Hilt later if needed).
  - Localization: English (`en`) baseline with **all user-facing strings externalized in `strings.xml`**.
- **Reason:** Rock-solid compatibility with JDK 21 and API 36, open-source/zero-cost, minimal build complexity.
- **Consequences:** Backend proxy runtime for Phase 2 Gemini/Play Billing remains open until Phase 2 starts.

### `DEC-007` — Keep Accessibility-Based Nav Bar & Overlays Strictly Optional (Phase 2/3)
- **Date:** 2026-12-23 (sourced from `widgets.pdf` Dec 2026)
- **Status:** `ACCEPTED`
- **Problem:** Custom navigation bar styling requires `AccessibilityService`, which carries Play Console review risk and is blocked under Android 17 Advanced Protection for non-accessibility tools.
- **Selected Approach:** Strictly optional, off by default, behind prominent disclosure & explicit consent in Phase 2/3. Zero personal data collected; rest of app works 100% if denied or blocked.
- **Consequences:** Play Console Accessibility declaration required before releasing Phase 2.

### `DEC-008` — GitHub-Centric Continuous Documentation Workflow
- **Date:** 2026-12-23
- **Status:** `ACCEPTED`
- **Problem:** Project must remain fully understandable and resumable across AI models, accounts, environments, and session interruptions.
- **Selected Approach:** Maintain 16 cross-linked Markdown docs in `main`, led by `AGENTS.md` and `SESSION_HANDOFF.md`, updated on every milestone.
- **Consequences:** Small documentation overhead per task; eliminates reliance on ephemeral chat memory.

### `DEC-009` — Dual Gradle Product Flavors (`standard` vs. `full`) for Play Protect Compatibility
- **Date:** 2026-12-23
- **Status:** `ACCEPTED`
- **Problem:** Sideloading `v0.3.0-alpha.1` triggered Google Play Protect Enhanced Fraud Protection (*"App blocked to protect your device — This app can request access to sensitive data"*) because the merged manifest declared `BIND_ACCESSIBILITY_SERVICE` and `BIND_NOTIFICATION_LISTENER_SERVICE`.
- **Selected Approach:** Split `:app` into two flavors:
  - `standard` (recommended default): strips both services via `app/src/standard/AndroidManifest.xml` (`tools:node="remove"`) so sideloading installs cleanly without Play Protect blocks.
  - `full` (optional): keeps both services for ADB/USB testing or Play Console reviewed releases.
- **Consequences:** Users in India and regions enforcing Play Protect Enhanced Fraud Protection can install and test `Widgetz` cleanly right away while retaining the full optional architecture in source control.
