# TECHNICAL_ARCHITECTURE.md

> **Status:** **Phases 0–3 modular MVVM architecture implemented across 20 Gradle modules** with `standard` (Play Protect safe) and `full` product flavors (`DEC-009`).

---

## 1. High-Level Architecture

Native Android application built with **Kotlin**, **Jetpack Compose**, and **MVVM** (unidirectional data flow: UI → ViewModel events → Repository/UseCase → Room/DataStore/Network → `StateFlow<UiState>` → Compose UI), organized into **feature-based Gradle modules**.

```mermaid
flowchart TD
    subgraph UI["Presentation Layer (Jetpack Compose + MVVM)"]
        App[":app (Shell, NavHost, DI)"]
        FHome[":feature:home (Discover)"]
        FOnboard[":feature:onboarding"]
        FWidgets[":feature:widgets (Gallery + Studio)"]
        FIcons[":feature:icons (Packs + Maker)"]
        FWalls[":feature:wallpapers"]
        FStudio[":feature:studio (Settings, P2/P3 Hub)"]
        FLauncher[":feature:launcher (Phase 2)"]
        FNavBar[":feature:navbar (Phase 2)"]
        FAI[":feature:ai (Phase 2/3)"]
        FCommunity[":feature:community (Phase 3)"]
    end

    subgraph Core["Shared Core Modules"]
        CDesign[":core:designsystem"]
        CData[":core:data"]
        CDB[":core:database (Room)"]
        CStore[":core:datastore (Preferences)"]
        CModel[":core:model"]
        CPerm[":core:permissions"]
        CRestore[":core:restore"]
        CGlass[":core:glass (Phase 2 Engine)"]
        CNet[":core:network (Weather + Backend Proxy)"]
    end

    subgraph OS["Android Platform & Services"]
        Glance["Jetpack Glance + WorkManager"]
        WM["WallpaperManager / ShortcutManager"]
        OSServ["NotificationListener / AccessibilityService (P2)"]
    end

    subgraph Cloud["External / Backend Services"]
        Weather["Weather API"]
        Firebase["Firebase (Auth, Firestore, Storage, Remote Config, Crashlytics)"]
        Proxy["Server-Side Proxy (Gemini + Play Billing Verification)"]
    end

    App --> FOnboard & FHome & FWidgets & FIcons & FWalls & FStudio
    App -.->|Phase 2| FLauncher & FNavBar & FAI
    App -.->|Phase 3| FCommunity
    UI --> CDesign & CModel & CPerm & CData
    FWidgets --> CRestore & Glance
    FWalls --> CRestore & WM
    FIcons --> CRestore & WM
    FNavBar -.->|Phase 2| CGlass & OSServ
    FLauncher -.->|Phase 2| CGlass
    CData --> CDB & CStore & CNet
    CNet --> Weather
    CNet -.->|Phase 2/3| Firebase & Proxy
```

## 2. Planned Module Layout

| Module | Responsibility | Phase |
|---|---|---|
| `:app` | `Application` class, DI graph (e.g., Hilt — see `DEC-006`), top-level `NavHost`, floating 5-tab bar, manifest merging | P1 |
| `:core:model` | Pure Kotlin domain models (`ThemePreset`, `WidgetConfig`, `IconConfig`, `WallpaperItem`, `RestoreSnapshot`) | P1 |
| `:core:designsystem` | Liquid Glass tokens (`#5B4BE1`, `#19B5C9`, `#17152F`), Material 3 themes (Light/Dark/AMOLED/Dynamic), 8 dp grid, shared loading/empty/error/offline composables | P1 |
| `:core:database` | Room database, DAOs, migrations, local asset seed loaders | P1 |
| `:core:datastore` | Jetpack DataStore for user preferences (theme mode, onboarding done, reduce transparency, language, weather units) | P1 |
| `:core:data` | Repositories coordinating Room, DataStore, Android system managers, and network sources | P1 |
| `:core:network` | HTTP client + DTOs for Weather API (P1) and backend proxy (P2/P3) | P1 |
| `:core:permissions` | Live OS permission checks, rationale state helpers, system settings deep-link builders | P1 |
| `:core:restore` | Snapshot creation and one-tap "Restore my original look" coordinator | P1 |
| `:core:glass` | API-tiered Liquid Glass renderer (Low/Balanced/High presets) | P2 |
| `:feature:onboarding` | 3-step onboarding ("Make it yours") | P1 |
| `:feature:home` | Discover feed, hero card, search, filter chips, 2-column grid, saved items | P1 |
| `:feature:widgets` | Widget gallery, Widget Studio editor, Glance widget receivers, `WorkManager` refresh workers | P1 (+ P2 widgets) |
| `:feature:icons` | Icon Studio, 6 bundled packs, Custom Icon Maker, shortcut apply flow | P1 (+ P2 launcher/import) |
| `:feature:wallpapers` | Wallpaper gallery, crop/apply flow, one-tap theme apply checklist | P1 (+ P2 live/auto-change) |
| `:feature:studio` | Settings, Permission Manager, Restore entry, Help/Feedback (P1); Studio control hub (P2/P3) | P1–P3 |
| `:feature:launcher` | `ROLE_HOME` launcher, grid, dock, folders, A–Z drawer, `AppWidgetHost`, gestures | P2/P3 |
| `:feature:navbar` | Nav Bar Studio, disclosure/consent flow, optional `AccessibilityService` overlay | P2/P3 |
| `:feature:ai` | Gemini photo/text theme generation (P2) & AI wallpapers/icons (P3) | P2/P3 |
| `:feature:community` | Community gallery, creator store, reporting, Play Billing UI | P3 |

*(Start Phase 1 with only the P1 modules; add P2/P3 modules when those phases begin so builds stay fast.)*

## 3. Data Flow Principles

1. **Offline-first:** Local Room database + bundled assets are the primary source of truth for P1 themes, widgets, icons, notes/to-dos/quotes/countdowns, and wallpapers.
2. **Unidirectional UI state:** Each screen exposes a single `StateFlow<UiState>` covering `Loading`, `Content`, `Empty`, `Error`, and `Offline` states.
3. **Widget updates:**
   - Time/date use Android system clock views (`TextClock` / analog clock) so no polling is required.
   - Weather, battery/storage, and calendar refresh on tap and periodically via `WorkManager` (15–60 min target; respect Doze/OEM throttling).
   - Notes/to-do/countdown updates immediately trigger Glance `updateAll()` / targeted widget update on state mutation.
4. **Restore snapshot flow:** Before any theme/wallpaper/preset apply mutates user state, `:core:restore` captures the previous app-managed state and home wallpaper (where Android permits) so one-tap restore can revert cleanly.

## 4. Liquid Glass Rendering Strategy (API-Tiered)

Defined in [`widgets.pdf`](widgets.pdf) §6.4:

| OS / Hardware Tier | Rendering Implementation |
|---|---|
| Android 17 QPR2 (API 37.2)+ | Platform backdrop blur (`setBackdropRenderEffect`) |
| Android 13 – 17 QPR1 (API 33–37.1) | Custom AGSL `RuntimeShader` refraction + blur on app-owned layers |
| Android 12 / 12L (API 31–32) | Simple `RenderEffect` blur |
| Android 10–11 (API 29–30), low-end, battery saver, or "Reduce transparency" | Tinted translucent or solid panel, no blur |

**Widgets exception:** Home screen widgets (`RemoteViews`/Glance) cannot perform real live blur; they simulate frosted glass with tinted gradients, subtle noise/highlight assets, and thin borders.

## 5. Authentication & Security Architecture

- **Phase 1:** No user accounts, no sign-in required. Minimal permissions requested just-in-time.
- **Phase 2+:** Optional Firebase Auth (anonymous or federated/email TBD). If enabled, include in-app **and** web account deletion.
- **Server-side secret isolation:** Gemini API keys and Google Play Billing verification credentials live strictly on the backend server/proxy — never embedded in `BuildConfig`, `strings.xml`, or client assets.
- **Accessibility privacy guarantee:** `AccessibilityService` (P2/P3) must never read, log, transmit, or store screen text, keystrokes, or personal data.

## 6. Third-Party Integrations

- Jetpack Compose / Material 3 / Navigation Compose (implemented)
- Jetpack Glance & AndroidX `WorkManager` (implemented)
- Room v2 & Jetpack DataStore (implemented)
- Dependency Injection: Manual `AppContainer` graph (`DEC-006`, implemented)
- Image loading: Coil `2.7.0` (`DEC-006`)
- HTTP client: OkHttp `4.12.0` + Kotlinx Serialization `1.7.3` (`DEC-006`, implemented)
- Weather API: Open-Meteo (`DEC-003`, implemented with Room `weather_cache` fallback)
- Backend proxy template: Cloudflare Workers (`backend/gemini-proxy/worker.js`, not yet deployed)
- Optional future integrations (deferred for zero cost): Health Connect SDK (`FR-110`), Firebase Suite (`DEC-005`), live Gemini API behind proxy, Google Play Billing Library (`FR-704`)

## 7. Key Technical Decisions

Tracked authoritatively in [`DECISION_LOG.md`](DECISION_LOG.md).
