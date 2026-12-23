# PROJECT_AUDIT.md — Initial Repository Audit Report

- **Audit Date:** 2026-12-23
- **Repository:** `https://github.com/SureshkrishnaB-DataEngineer/Widgetz` (Public)
- **Branch Audited:** `main`
- **Commit Audited:** `522f5ab9d142d69d7b3b8a5fc9fce1a48b34a4a9` (`Add files via upload`, 2026-12-23 15:38:48 +05:30)
- **Auditor:** AI Coding Agent (Session 1 — Phase 0)

---

## 1. Executive Summary

The `Widgetz` repository is currently a **pre-implementation specification repository**. It contains **no source code**, no build configuration, no tests, no CI/CD workflows, no `.gitignore`, and no prior documentation — only a single 8-page PDF specification: [`widgets.pdf`](widgets.pdf) (*Android Personalization App — Product, feature and UI specification, Version 1.0, December 2026*).

GitHub metadata confirms:
- Visibility: `PUBLIC`
- Default branch: `main`
- Open/closed Issues: `0`
- Open/closed Pull Requests: `0`
- Repository description / homepage URL: empty

## 2. Repository Inventory

| Path | Type | Size | Notes |
|---|---|---|---|
| `widgets.pdf` | Binary PDF (8 pages) | 77,841 bytes | Complete v1.0 product, feature, UI, permission, technical plan, and roadmap specification. |

Missing standard project artifacts (expected for a new repo):
- Source code (`app/`, feature modules, Kotlin/Compose sources)
- Gradle wrapper & build scripts (`settings.gradle.kts`, `build.gradle.kts`, `gradle/libs.versions.toml`)
- `.gitignore`, `.editorconfig`, `LICENSE`
- Automated tests (`src/test`, `src/androidTest`)
- CI/CD workflows (`.github/workflows/`)
- Documentation files (being created now in Phase 0)

## 3. Git History Review

| Commit | Date | Author | Message | Summary |
|---|---|---|---|---|
| `522f5ab` | 2026-12-23 | SureshkrishnaB-DataEngineer | `Add files via upload` | Added `widgets.pdf` (initial commit). |

No feature branches, tags, or releases exist.

## 4. Planned Architecture & Technology Stack (from `widgets.pdf`)

| Layer | Planned Technology | Current State |
|---|---|---|
| Platform | Native Android (`minSdk` 29 / Android 10, `targetSdk` ≥ 36, test on API 37) | `NOT STARTED` |
| Language & UI | Kotlin, Jetpack Compose, MVVM, feature-based modules | `NOT STARTED` |
| Home Screen Widgets | Jetpack Glance, `WorkManager` for periodic refresh | `NOT STARTED` |
| Local Persistence | Room (presets, layouts, state), DataStore (settings) | `NOT STARTED` |
| Backend Services | Firebase (optional Auth, Firestore, Storage, Remote Config, Crashlytics) | `NOT STARTED` |
| AI Features (P2/P3) | Gemini API (keys strictly server-side, never in APK) | `NOT STARTED` |
| Payments (P3) | Google Play Billing with server-side receipt/entitlement verification | `NOT STARTED` |
| External APIs | Weather API (for Weather widget), Google/Firebase endpoints | `NOT STARTED` |

## 5. Authentication & Authorization Analysis

- **No existing auth implementation.**
- Spec design: No sign-in required to start or use Phase 1 core features.
- Phase 2 adds **optional sign-in** (Firebase Auth) for cloud backup and setup sharing.
- **Compliance requirement:** If accounts are created, account deletion must be available both **in-app and on the web**.
- **Android permissions:** Runtime/special permissions requested strictly just-in-time with clear rationale (full table in [`REQUIREMENTS.md`](REQUIREMENTS.md#permissions-matrix-spec-7--audit-notes)).

## 6. Feature Implementation Audit

| Phase | Feature Area | Status | Evidence |
|---|---|---|---|
| Phase 1 (P1) | Onboarding (≤ 3 steps, Skip, no launch permissions) | `NOT STARTED` | Spec only (`widgets.pdf` p.3) |
| Phase 1 (P1) | Home / Discover (hero theme, search, filters, 2-col grid, save) | `NOT STARTED` | Spec only (`widgets.pdf` p.2–3) |
| Phase 1 (P1) | Core Widgets (6 types: Clock, Date/Calendar, Weather, Battery/Storage, Photos, Notes/To-do/Quotes/Countdown) + Widget Studio | `NOT STARTED` | Spec only (`widgets.pdf` p.4, 6) |
| Phase 1 (P1) | Icons (6 ready-made packs, search, per-app, shortcut apply, custom icon maker) + Icon Studio | `NOT STARTED` | Spec only (`widgets.pdf` p.4, 6) |
| Phase 1 (P1) | Wallpapers (categories, favourites, crop, home/lock/both) & One-Tap Themes (guided checklist) | `NOT STARTED` | Spec only (`widgets.pdf` p.7) |
| Phase 1 (P1) | Favourites, Restore Original Look, Permission Manager, Language, Help & Feedback | `NOT STARTED` | Spec only (`widgets.pdf` p.1, 7) |
| Phase 2 (P2) | Custom Launcher (4x5–6x8 grid, dock, folders, drawer, widget host, gestures, dots) | `NOT STARTED` | Spec only (`widgets.pdf` p.5, 7) |
| Phase 2 (P2) | Liquid Glass Engine (API-tiered blur/refraction shaders) | `NOT STARTED` | Spec only (`widgets.pdf` p.6) |
| Phase 2 (P2) | Secondary Widgets (Quick controls, Music, Steps/habits, Search/apps/contacts) | `NOT STARTED` | Spec only (`widgets.pdf` p.6) |
| Phase 2 (P2) | Nav Bar Studio & Accessibility overlay (optional, off by default, disclosure + consent) | `NOT STARTED` | Spec only (`widgets.pdf` p.1, 5, 6) |
| Phase 2 (P2) | Live/parallax/depth & auto-changing wallpapers; launcher icon pack & 3rd-party pack import | `NOT STARTED` | Spec only (`widgets.pdf` p.6–7) |
| Phase 2 (P2) | AI Theme (Gemini: from photo / describe style) | `NOT STARTED` | Spec only (`widgets.pdf` p.7) |
| Phase 2 (P2) | Optional sign-in, cloud backup, export/import setups, share link | `NOT STARTED` | Spec only (`widgets.pdf` p.7) |
| Phase 3 (P3) | Overlays (island-style pill, edge lighting, charging animation) | `NOT STARTED` | Spec only (`widgets.pdf` p.6) |
| Phase 3 (P3) | Launcher extras (page transitions, smart folders, layout backup) | `NOT STARTED` | Spec only (`widgets.pdf` p.7) |
| Phase 3 (P3) | Community gallery, creator store, moderation, Google Play Billing, AI wallpapers/icons | `NOT STARTED` | Spec only (`widgets.pdf` p.7–8) |

## 7. Local Development Environment Audit (Cloud VM)

Inspected on 2026-12-23:

| Tool | Detected Version / Path | Status |
|---|---|---|
| Java | OpenJDK `21.0.13.0.3` (`/usr/lib/jvm/java-21-openjdk-amd64`) | Ready |
| Gradle | `8.8` (system global; project should add `./gradlew` wrapper) | Ready |
| Android SDK | `/opt/android-sdk` (`ANDROID_HOME` set; `ANDROID_SDK_ROOT` unset) | Ready for API 34–36 |
| Installed Platforms | `android-34`, `android-35`, `android-36` | API 37 **not installed** |
| Installed Build Tools | `33.0.2`, `34.0.0`, `35.0.0` | Build tools `36.x` **not installed** |
| `adb` / `sdkmanager` | Present under `/opt/android-sdk/` | Present |
| Physical devices / emulators | None attached in remote Linux VM | Requires external/local device testing |

## 8. Bugs, Technical Debt & Policy Risks

- **Bugs in existing code:** None (no code exists yet).
- **Technical debt:**
  - Missing `.gitignore`, license, Gradle wrapper, and CI pipeline.
  - No modular project skeleton yet.
- **Compliance & platform risks identified in `widgets.pdf`:**
  1. **Accessibility API Play Store Risk:** Using `AccessibilityService` for decorative nav bar/overlays requires Play Console declaration, explicit in-app disclosure, and user consent; approval is not guaranteed. Blocked under Android 17 Advanced Protection for non-accessibility tools.
  2. **API 37.2 Backdrop Blur Dependency:** `setBackdropRenderEffect` only works on Android 17 QPR2 (API 37.2)+; older devices require fallback layers (custom AGSL shaders on API 33+, simple blur on API 31–32, solid/translucent panel on API 29–30 or low-end/battery saver).
  3. **Widget Platform Limits:** `RemoteViews` / Glance widgets cannot render live blur, have constrained layouts/animations, and `WorkManager` updates may be throttled by OEM battery optimizers (Samsung, Xiaomi, Oppo/Vivo/Realme, etc.).
  4. **Icon Shortcut Limits:** Outside the app's own launcher, pinned shortcuts leave the original icon on the home screen, are added one by one, and some OEMs append an app badge.
  5. **Third-party Launcher Smoothness:** Gesture navigation animations can feel less smooth than the OEM system launcher across brands; requires real-device validation.
  6. **Additional Permissions Not Listed in Section 7 Table:** Section 6.1 mentions Health Connect (Steps widget, P2) and Contact picker (Contacts widget, P2), and Quick controls mentions torch toggle (P2). These must be handled explicitly when reaching Phase 2.
  7. **Android Backup/Account Deletion:** Adding Firebase Auth in Phase 2 triggers mandatory in-app and web account deletion.

## 9. Open Questions & Ambiguities to Resolve

Before implementing Phase 1 code (`TASK-101`), clarify the following unspecified items from `widgets.pdf`:

1. **App Name & Package ID (`applicationId`):** Should the app be named `Widgetz` or something else? What package name (e.g., `com.widgetz.app` or personal domain)?
2. **Weather API Provider (P1):** Which provider should be used (e.g., Open-Meteo [no API key required for non-commercial], OpenWeatherMap, WeatherAPI), and should calls go directly or via a backend proxy?
3. **Seed Content & Artwork (P1):** Will themes, wallpapers, 6 icon packs, and quote sets be bundled locally as original vector/generated assets in Phase 1, or fetched from Firebase Storage / CDN?
4. **Restore Original Look Scope (P1):** Android does not allow an app to read or programmatically remove another launcher's existing widgets or pinned shortcuts, nor read the current lock-screen wallpaper on Android 13+. Define exact UX for "Restore my original look" (e.g., backup home wallpaper where accessible, remove app-tracked settings/presets, guide user to remove shortcuts/widgets).
5. **Firebase Usage in Phase 1:** Should Phase 1 ship **100% offline-first with zero Firebase**, deferring Firebase setup (Auth, Firestore, Storage, Remote Config, Crashlytics) until Phase 2, or include Crashlytics/Remote Config in Phase 1?
6. **Backend Stack for Server-Side Secrets (P2/P3):** Cloud Functions for Firebase vs. separate backend API for Gemini keys, Play Billing verification, and weather proxy.
7. **License & Monetization Pricing:** Open-source vs. proprietary license (`LICENSE` file), plus target pricing tiers and ad policy (no ads vs. non-intrusive ads outside home/apply flows).
8. **Localization Languages (P1):** Which languages are required in Phase 1 besides English?
9. **Testing Devices:** Which physical devices/brands are available to the user for Phase 1's 5-brand exit criterion?

## 10. Audit References (from `widgets.pdf` p.8)

Embedded reference URLs checked in the December 2026 specification (not re-fetched during this audit):
- Accessibility API policy: https://support.google.com/googleplay/android-developer/answer/10964491
- Target API level rule: https://support.google.com/googleplay/android-developer/answer/11926878
- Android 17 QPR2 backdrop blur: https://developer.android.com/blog/posts/android-17-qpr-2-is-live-in-aosp
- Advanced Protection and accessibility: https://www.heise.de/en/news/Android-17-Google-cracks-down-on-Accessibility-API-abuse-11210703.html

## 11. Next Recommended Action

Establish the Phase 0 documentation baseline (this commit), present this audit report to the user, confirm open Phase 1 setup decisions (Section 9), and then begin Phase 1 scaffolding (`TASK-101`).
