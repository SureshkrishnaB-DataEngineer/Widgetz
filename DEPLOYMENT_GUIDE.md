# DEPLOYMENT_GUIDE.md

> **Status:** Buildable 20-module Android project with automated GitHub Actions CI (`.github/workflows/android-ci.yml`) and dual product flavors (`standard` Play Protect safe default, `full` optional Accessibility/NotificationListener — `DEC-009`). Play Store release keystore is not yet configured.
> Never commit signing keystores, passwords, `local.properties`, or service-account JSONs to Git.

---

## 1. Build Requirements

- **JDK:** OpenJDK 21
- **Android SDK:** `compileSdk = 36` (`targetSdk = 36`, Google Play requirement for new apps as of Dec 2026), `minSdk = 29` (Android 10)
- **Additional test target:** Android 17 (API 37 / 37.2 for backdrop blur verification)
- **Build artifacts:**
  - Play Protect safe debug APK (recommended for sideload testing): `./gradlew :app:assembleStandardDebug`
  - Full debug APK (ADB / Play-reviewed optional services): `./gradlew :app:assembleFullDebug`
  - Lint check (`standard`): `./gradlew :app:lintStandardDebug`
  - Signed Release AAB (Google Play, once keystore configured): `./gradlew :app:bundleStandardRelease` (or `:app:bundleFullRelease` after Play Console Accessibility review)

## 2. Environment Configuration & Secrets

Store all sensitive configuration **outside Git** (local `local.properties` or CI/CD encrypted secrets):
- Upload keystore (`.jks`) + keystore/key aliases & passwords
- Play Console service account credentials (if using automated publishing)
- Firebase config (`google-services.json`, if adopted in `DEC-005` / Phase 2)
- Server-side secrets (Gemini API key, Play Billing verification credentials, paid Weather API key) — deployed **only** to the backend environment, never inside the APK.

## 3. Google Play Store Compliance Checklist

Before submitting any release:
- [ ] `targetSdk` meets current Google Play minimum (≥ API 36).
- [ ] Play Console **Data Safety** form matches actual SDKs and data flows.
- [ ] Privacy Policy URL live and accurate.
- [ ] **Phase 2+ (if Firebase Auth enabled):** In-app **and** web account deletion URL active and verified.
- [ ] **Phase 2+ (if Accessibility Nav Bar included):** Play Console Accessibility API declaration submitted, prominent in-app disclosure + explicit consent verified, zero personal data collected, app works when denied or blocked by Android 17 Advanced Protection.
- [ ] **Phase 3 (if Billing/AI/Community included):** Server-side receipt verification enabled; AI usage limits, content filtering, and report button live; community moderation active.
- [ ] Originality check: zero Apple assets, trademarks, or naming.
- [ ] Ad policy check (if ads exist): never shown over home screen or during apply flows.

## 4. Release Procedure (Planned)

1. Confirm active phase exit criteria and tests are `VERIFIED` in [`TESTING_DOCUMENTATION.md`](TESTING_DOCUMENTATION.md).
2. Bump `versionCode` and `versionName`; update [`CHANGELOG.md`](CHANGELOG.md).
3. Run clean build + tests + lint + secret scan on CI.
4. Generate signed AAB (`./gradlew bundleRelease`).
5. Upload to **Internal testing** track → verify on real devices across multiple OEM brands → **Closed/Open beta** → **Staged production rollout** (e.g., 5% → 20% → 50% → 100%).
6. Tag the release commit in Git (e.g., `v1.0.0-alpha.1`).

## 5. Rollback Procedure

- **App binary issues:** Halt staged rollout immediately in Google Play Console; ship a hotfix patch release with incremented `versionCode` (Android/Play does not downgrade installed `versionCode` values).
- **Remote config / feature flags (Phase 2+):** Disable problematic features (e.g., Accessibility nav bar entry, AI generation, specific themes) remotely via Firebase Remote Config without requiring an APK update.
- **Backend proxy issues (Phase 2/3):** Roll back Cloud Function / server deployment revision; client degrades cleanly to offline/cached state.
- **Database migrations:** Ensure Room migrations are thoroughly tested and non-destructive; never ship destructive fallback migrations in production.
