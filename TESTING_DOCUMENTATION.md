# TESTING_DOCUMENTATION.md

> Test strategy, quality targets, test case matrix, and execution log.
> **Current status:** `PARTIALLY COMPLETED` — `v0.3.0-alpha.1` (`20/20` unit tests, `0` lint errors), `v0.3.1-alpha.1` (`standard`/`full` CI `51328526875`), and `TASK-307` (`069b0d0`, CI `51329798727`: unit tests incl. `+7` new tests, `assembleStandardDebug`, `assembleFullDebug`, `lintStandardDebug`) all passed. Real-device QA pending.

---

## 1. Quality Targets (from `widgets.pdf` §8)

- **Rendering performance:** ≥ 60 fps while scrolling lists and editing in Widget/Icon Studio.
- **Startup speed:** Cold start < 2 seconds on a mid-range device.
- **Offline resilience:** Core P1 features work without internet connection.
- **Accessibility:** TalkBack labels, ≥ 48 dp touch targets, ≥ 4.5:1 text contrast, large system text scaling, reduced motion honoured, "Reduce transparency" solid-panel switch.
- **Privacy:** Zero personal data collected via `AccessibilityService`.
- **Device matrix:** Test on **Samsung, Xiaomi, Oppo/Vivo/Realme, OnePlus, Motorola, and Pixel** (Phase 1 exit requires apply/undo & widget persistence on **5 phone brands**).

## 2. Testing Strategy

1. **Unit tests (`src/test`):** Domain models, formatting/countdown math, undo/redo stack, weather code mapping (expand with ViewModel, Room/Robolectric, and Restore snapshot tests).
2. **UI tests (`src/androidTest` / Compose Test):** Onboarding flow (no launch permissions, Skip visible), Discover search/filter/long-press save, Widget Studio sliders/tabs, Icon Studio disclosure banner, Permission Manager states, loading/empty/error/offline states.
3. **Integration tests:** `WorkManager` periodic refresh (`TestListenableWorkerBuilder`), Glance widget pin/update flow, `WallpaperManager` invocation wrappers, backend proxy contract tests (P2/P3).
4. **Manual real-device testing:** Required for widget survival across reboot, OEM battery throttling, third-party launcher shortcut badges, launcher gesture smoothness (P2), Accessibility auto-hide (P2), and Android 17 Advanced Protection behaviour (P2).
5. **Security & compliance tests:** APK secret scan (ensure zero API keys embedded), Play Billing sandbox verification (P3), Accessibility data audit, account deletion E2E (P2).

## 3. Phase 1 Test Cases

| Test ID | Area | Scenario | Expected Result | Status |
|---|---|---|---|---|
| `TC-001` | Onboarding | Launch fresh install | No permission dialogs appear; Skip is always visible; max 3 steps | `NEEDS TESTING` |
| `TC-002` | Discover | Search, filter chip, long-press save | Grid updates accurately; saved item persists across process death | `NEEDS TESTING` |
| `TC-003` | Widgets | Customize & pin all 6 P1 widgets, then reboot device | All widgets retain style/data and resume updates after restart | `NEEDS TESTING` |
| `TC-004` | Weather | Deny location permission; type city manually | Weather fetches & caches via typed city; works offline from cache | `NEEDS TESTING` |
| `TC-005` | Calendar | Deny `READ_CALENDAR` | Shows date-only mode with no crash and clear rationale on retry | `NEEDS TESTING` |
| `TC-006` | Photos | Pick photo, then delete original | Widget handles missing URI gracefully without crashing | `NEEDS TESTING` |
| `TC-007` | Icons | Apply shortcut icon on 5 OEM brands | Pre-apply disclosure shown; shortcut works cleanly | `NEEDS TESTING` |
| `TC-008` | Restore | Apply theme then tap "Restore my original look" | App state & accessible wallpaper revert; OS-protected items explained | `NEEDS TESTING` |
| `TC-009` | Accessibility | Enable TalkBack, max font size, reduced motion, Reduce transparency | UI remains readable (≥ 4.5:1), usable, solid panels replace blur | `NEEDS TESTING` |
| `TC-010` | Offline | Disable network across all P1 screens | Bundled assets & editing work; network screens show clear offline state | `NEEDS TESTING` |

## 4. Test Execution Log

| Date | Phase / Task | Suite / Environment | Passed | Failed | Notes |
|---|---|---|---|---|---|
| 2026-12-23 | Phase 0 (`TASK-003`) | Documentation audit (manual) | N/A | N/A | Verified 16 docs against `widgets.pdf`, internal links, and zero secrets. |
| 2026-12-23 | Phase 1 (`TASK-116`) | `./gradlew testDebugUnitTest :app:assembleDebug :app:lintDebug` (Cloud VM, JDK 21, API 36) | 8 | 0 | `CoreModelsTest` (4/4), `WmoCodeMappingTest` (1/1), `WidgetzDataHelpersTest` (3/3). Lint: **0 errors**. Published `v0.1.0-alpha.1` (CI `51317453063`). |
| 2026-12-23 | Phase 1 (`TASK-116`) | Real-device test confirmation (user-reported) | — | — | User reported *"Everything is tested, go on the build."* (individual OEM model matrix not recorded in chat). |
| 2026-12-23 | Phase 2 (`TASK-211`) | `./gradlew testDebugUnitTest :app:assembleDebug :app:lintDebug` (Cloud VM, 19 modules) | 16 | 0 | Added `GlassTierResolverTest` (4/4), `IconPackFilterParserTest` (2/2), `AiThemeEngineTest` (2/2). Built `app-debug.apk` (`64 MB`, `v0.2.0-alpha.1`). Lint: **0 errors**, 54 version-update warnings. |
| 2026-12-23 | Phase 3 (`TASK-306`) | `./gradlew testDebugUnitTest :app:assembleDebug :app:lintDebug` (Cloud VM, 20 modules) | 20 | 0 | Added `SmartFolderCategorizerTest` (1/1), `AiSafetyAndQuotaTest` (2/2), `CommunityCatalogTest` (1/1). Built `app-debug.apk` (`64 MB`, `v0.3.0-alpha.1`). Lint: **0 errors**, 54 version-update warnings. |
| 2026-12-23 | Fix (`v0.3.1-alpha.1`) | `./gradlew :app:assembleStandardDebug :app:lintStandardDebug` + merged manifest audit | — | 0 | `BUILD SUCCESSFUL` (`1m 53s`). Verified zero `BIND_ACCESSIBILITY_SERVICE`, `BIND_NOTIFICATION_LISTENER_SERVICE`, `SYSTEM_ALERT_WINDOW`, or SMS permissions in merged `standardDebug` manifest. CI run `51328526875` passed. |
| 2026-12-23 | Phase 3 (`TASK-307`) | `./gradlew testDebugUnitTest :app:assembleStandardDebug :app:assembleFullDebug :app:lintStandardDebug` (Local VM) | — | — | Blocked locally by Maven Central `HTTP/2 429` resolving `com.google.devtools.ksp:2.1.0-1.0.29`. |
| 2026-12-23 | Phase 3 (`TASK-307`) | GitHub Actions `Android CI` run `51329798727` (`069b0d0`) | — | 0 | **PASSED** (`2m20s`). `testDebugUnitTest` (`35s`, ran `:core:data` & `:feature:launcher` incl. +7 new tests), `:app:assembleStandardDebug :app:assembleFullDebug` (`13s`), `:app:lintStandardDebug` (`51s`). Exact per-test count not printed in Gradle default log; zero failures. |

## 5. Fixed Issues During Initial Build
1. `:core:restore` could not access `androidx.room.RoomDatabase` supertype — changed `room-runtime`/`room-ktx` to `api(...)` in `core/database/build.gradle.kts`.
2. `RestoreManager.applyBitmapWallpaper` inferred `Result<Int>` instead of `Result<Unit>` — added explicit `Unit` return.
3. `:core:data` could not access `okhttp3.OkHttpClient` — changed `okhttp` to `api(...)` in `core/network/build.gradle.kts`.
4. `:feature:widgets` missing `kotlinx-serialization-json` dependency — added in `feature/widgets/build.gradle.kts`.
5. `IconStudioScreen.kt` deprecated `Icons.Rounded.StickyNote2` — migrated to `Icons.AutoMirrored.Rounded.StickyNote2`.

## 6. Outstanding Testing Requirements
- **Real-device testing:** Cloud VM has no attached Android devices or emulators; run `TC-001` through `TC-010` on physical devices across **5 phone brands** before closing Phase 1.
- **Additional automated tests:** Add Compose UI tests (`src/androidTest`), Room DAO tests (Robolectric or instrumented), and `WorkManager` worker tests.
