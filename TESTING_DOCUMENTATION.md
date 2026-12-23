# TESTING_DOCUMENTATION.md

> Test strategy, quality targets, test case matrix, and execution log.
> **Current status:** `NOT STARTED` — no application code or automated tests exist yet.

---

## 1. Quality Targets (from `widgets.pdf` §8)

- **Rendering performance:** ≥ 60 fps while scrolling lists and editing in Widget/Icon Studio.
- **Startup speed:** Cold start < 2 seconds on a mid-range device.
- **Offline resilience:** Core P1 features work without internet connection.
- **Accessibility:** TalkBack labels, ≥ 48 dp touch targets, ≥ 4.5:1 text contrast, large system text scaling, reduced motion honoured, "Reduce transparency" solid-panel switch.
- **Privacy:** Zero personal data collected via `AccessibilityService`.
- **Device matrix:** Test on **Samsung, Xiaomi, Oppo/Vivo/Realme, OnePlus, Motorola, and Pixel** (Phase 1 exit requires apply/undo & widget persistence on **5 phone brands**).

## 2. Testing Strategy

1. **Unit tests (`src/test`):** ViewModels, state reducers (undo/redo), Room migrations/DAOs (Robolectric/in-memory), countdown/date math, weather caching, restore snapshot logic, icon pack parsing.
2. **UI tests (`src/androidTest` / Compose Test):** Onboarding flow (no launch permissions, Skip visible), Discover search/filter/long-press save, Widget Studio sliders/tabs, Icon Studio disclosure banner, Permission Manager states, loading/empty/error/offline states.
3. **Integration tests:** `WorkManager` periodic refresh (`TestListenableWorkerBuilder`), Glance widget pin/update flow, `WallpaperManager` invocation wrappers, backend proxy contract tests (P2/P3).
4. **Manual real-device testing:** Required for widget survival across reboot, OEM battery throttling, third-party launcher shortcut badges, launcher gesture smoothness (P2), Accessibility auto-hide (P2), and Android 17 Advanced Protection behaviour (P2).
5. **Security & compliance tests:** APK secret scan (ensure zero API keys embedded), Play Billing sandbox verification (P3), Accessibility data audit, account deletion E2E (P2).

## 3. Planned Phase 1 Test Cases

| Test ID | Area | Scenario | Expected Result | Status |
|---|---|---|---|---|
| `TC-001` | Onboarding | Launch fresh install | No permission dialogs appear; Skip is always visible; max 3 steps | `NOT STARTED` |
| `TC-002` | Discover | Search, filter chip, long-press save | Grid updates accurately; saved item persists across process death | `NOT STARTED` |
| `TC-003` | Widgets | Customize & pin all 6 P1 widgets, then reboot device | All widgets retain style/data and resume updates after restart | `NOT STARTED` |
| `TC-004` | Weather | Deny location permission; type city manually | Weather fetches & caches via typed city; works offline from cache | `NOT STARTED` |
| `TC-005` | Calendar | Deny `READ_CALENDAR` | Shows date-only mode with no crash and clear rationale on retry | `NOT STARTED` |
| `TC-006` | Photos | Pick photo, then delete original | Widget handles missing URI gracefully without crashing | `NOT STARTED` |
| `TC-007` | Icons | Apply shortcut icon on 5 OEM brands | Pre-apply disclosure shown; shortcut works cleanly | `NOT STARTED` |
| `TC-008` | Restore | Apply theme then tap "Restore my original look" | App state & accessible wallpaper revert; OS-protected items explained | `NOT STARTED` |
| `TC-009` | Accessibility | Enable TalkBack, max font size, reduced motion, Reduce transparency | UI remains readable (≥ 4.5:1), usable, solid panels replace blur | `NOT STARTED` |
| `TC-010` | Offline | Disable network across all P1 screens | Bundled assets & editing work; network screens show clear offline state | `NOT STARTED` |

## 4. Test Execution Log

| Date | Phase / Task | Suite / Environment | Passed | Failed | Notes |
|---|---|---|---|---|---|
| 2026-12-23 | Phase 0 (`TASK-003`) | Documentation audit (manual) | N/A | N/A | No app code yet. Verified 16 docs against `widgets.pdf`, internal links, and zero secrets. |

## 5. Known Failures & Outstanding Testing Requirements

- None failing (no code yet).
- **Environment gap:** Cloud VM has no attached Android devices or emulators; real-device tests (`TC-003`, `TC-007`, `TC-008`, etc.) must be run externally across 5+ OEM brands before Phase 1 can be marked `COMPLETED`.
