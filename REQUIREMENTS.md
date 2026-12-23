# REQUIREMENTS.md

> Complete functional requirement catalogue derived from [`widgets.pdf`](widgets.pdf) (Version 1.0, December 2026).
> Priorities match the spec: **P1** (Phase 1 / first release), **P2** (Phase 2 / second release), **P3** (Phase 3 / later).
> **Status note:** All **P1** features are `COMPLETED` (user confirmed tested). All **P2** and **P3** features are implemented across 20 modules (`v0.3.1-alpha.1` `standard`/`full` flavors + `TASK-307` wiring fixes) and `NEEDS TESTING` on real devices (`FR-704` Billing is `PARTIALLY COMPLETED` pending live Play Console merchant setup).

---

## Core Experience & Navigation

| ID | Feature Name | Pri | Description | Expected Behaviour & I/O | Dependencies | Acceptance Criteria | Status |
|---|---|---|---|---|---|---|---|
| `FR-001` | Onboarding Flow | P1 | 3-step intro ("Make it yours"): pick style, preview, apply. | Input: style selection (Liquid glass, Minimal, Neon, Cute & pastel) or Skip. Output: saved starter preference, navigates to Home. | DataStore | ≤ 3 steps; Skip always visible; no sign-in required; zero permission prompts at launch. | `COMPLETED` |
| `FR-002` | Floating 5-Tab Shell & Profile/Settings | P1 | Persistent bottom floating glass tab bar (Home, Widgets, Icons, Walls, Studio) + Profile/Settings top-right on Home. | Smooth tab switching with spring animations (200–350 ms); honours reduced motion & "Reduce transparency". | Design system | All 5 tabs reachable with ≥ 48 dp touch targets; active state clearly indicated; TalkBack labels present. | `COMPLETED` |
| `FR-003` | Home / Discover | P1 | Theme discovery feed with large title, search bar, hero card ("Theme of the day"), filter chips, 2-column theme grid. | Input: query text, filter chip, long-press to save, tap Apply. Output: filtered themes, saved flag persisted in Room. | Theme catalog, Room | Hero card has direct Apply CTA; long-press saves; loading/empty/error/offline states implemented. | `COMPLETED` |
| `FR-004` | Restore Original Look | P1 | One-tap undo/reset back to the user's baseline look. | Restores saved app state/presets and home wallpaper (where Android permits); guides user for OS-protected items (pinned shortcuts, widgets, lock wallpaper). | Room snapshots, `WallpaperManager` | Works on 5 phone brands; never crashes when permissions are revoked or prior snapshot is missing. | `COMPLETED` |
| `FR-005` | Theme Engine Modes & Accessibility | P1 | Light, dark, AMOLED black, follow system; Material You opt-in; "Reduce transparency" toggle. | Persists display preferences in DataStore; immediately re-themes app UI. | DataStore | Contrast ≥ 4.5:1 across all modes; "Reduce transparency" converts frosted panels to solid panels; respects system font scaling. | `COMPLETED` |

## Widgets (Spec §6.1)

Common widget specs: Sizes `2x1`, `2x2`, `4x1`, `4x2`, `4x4`, resizable. Customisable: background (solid, gradient, photo, simulated glass), text & accent colour, font, opacity, radius, border, shadow, padding, 12/24-hour, units, tap action. Updates: system clock views for time; `WorkManager` refresh ~15–60 min and on tap (Android may delay background updates).

| ID | Feature Name | Pri | Description | Inputs / Outputs / Permissions | Dependencies | Acceptance Criteria | Status |
|---|---|---|---|---|---|---|---|
| `FR-101` | Widget Gallery & Widget Studio | P1 | Browse widgets by type/size; customize with live preview over user's chosen wallpaper. | Bottom tabs: Style, Colour, Font, Actions; sliders: Blur, Opacity, Corner radius; Undo/Redo/Reset/Save preset; CTA: Add to home screen. | Room, Jetpack Glance | Live preview updates smoothly (≥ 60 fps); presets survive restart; pins widget via `requestPinAppWidget` with fallback instructions. | `COMPLETED` |
| `FR-102` | Clock / World Clock Widget | P1 | Digital, analog, flip styles, multiple cities. | Needs no runtime permission. Uses system clock views (`TextClock` / analog clock) for accurate time. | Glance, Room | Time updates without polling; survives device restart; supports 12/24-hour format and multiple time zones. | `COMPLETED` |
| `FR-103` | Date / Calendar Widget | P1 | Month view and upcoming events. | Needs `READ_CALENDAR` (requested only when adding event view). Degrades cleanly to date-only view if denied. | Calendar Provider, Glance | Events render accurately; permission rationale shown first; works without permission in date-only mode. | `COMPLETED` |
| `FR-104` | Weather Widget | P1 | Current, hourly, and weekly forecast. | Needs Weather API + `ACCESS_COARSE_LOCATION` **or** typed city. Units (°C/°F) configurable. | Weather API (TBD), `WorkManager` | Works with typed city even if location denied; caches last response offline; refreshes every 15–60 min & on tap. | `COMPLETED` |
| `FR-105` | Battery / Storage Widget | P1 | Battery level, charging state, free internal storage. | Needs no runtime permission. Reads `BatteryManager` & `StatFs`. | Glance, `WorkManager` | Accurate percentage/charging state and free GB; updates on tap and periodic worker; survives reboot. | `COMPLETED` |
| `FR-106` | Photos Widget | P1 | Single or rotating photos in shaped frames. | Uses Android system Photo Picker (no broad storage permission). | Photo Picker, Room, Glance | Renders chosen photo(s) clipped to selected frame shape; handles deleted source URIs gracefully. | `COMPLETED` |
| `FR-107` | Notes, To-Do, Quotes & Countdown Widget | P1 | Checkable to-do items, sticky notes, daily quotes, countdown days left. | Needs no permission. Data stored locally in Room. | Room, Glance | Interactive to-do tick updates widget immediately; countdown accurately computes days left; works offline. | `COMPLETED` |
| `FR-108` | Quick Controls Widget | P2 | Torch toggle; shortcuts to Wi-Fi, Bluetooth, and sound settings panels. | Torch via `CameraManager` (`FLASHLIGHT`/camera handling); system Settings Panels API. | Glance | Toggle flips torch reliably; shortcuts open correct OS panels without requiring extra privileged permissions. | `NEEDS TESTING` |
| `FR-109` | Music Widget | P2 | Play, pause, skip controls and album artwork. | Needs Notification access (`NotificationListenerService`) to read `MediaSession`. | Notification Listener | Explains permission before redirecting; degrades gracefully when denied; updates track info & artwork live. | `NEEDS TESTING` |
| `FR-110` | Steps / Habits Widget | P2 | Daily step goal and habit streaks. | Needs Health Connect permission for steps; local Room for habits. | Health Connect SDK, Room | Habits work offline without Health Connect; step count syncs accurately when authorized. | `NEEDS TESTING` |
| `FR-111` | Search, Apps & Contacts Widget | P2 | One-tap search, app launch, and contact call/action. | Uses Android Contact picker (minimizes permissions). | Contact picker, PackageManager | Launches selected app/search/contact cleanly; handles uninstalled apps or removed contacts. | `NEEDS TESTING` |

## Icons (Spec §6.2)

| ID | Feature Name | Pri | Description | Inputs / Outputs / Permissions | Dependencies | Acceptance Criteria | Status |
|---|---|---|---|---|---|---|---|
| `FR-201` | Ready-Made Icon Packs & Icon Studio | P1 | Packs: glass, neon, flat, clay, pastel, monochrome; instant style chip switching; search; per-app override. | Controls: shape, size, colour, labels. Output: previewed pack config. | Room, PackageManager | Switching style chips updates preview immediately; tapping one icon edits only that app; search filters apps/icons. | `COMPLETED` |
| `FR-202` | Shortcut Apply Flow | P1 | Apply themed icons on third-party launchers as pinned shortcuts. | Clearly states launcher vs shortcut method (and OS limits: one-by-one, badge, original stays) before applying. | `ShortcutManagerCompat` | Clear pre-apply disclosure; guided apply flow; works on 5 OEM brands without crashing. | `COMPLETED` |
| `FR-203` | Custom Icon Maker | P1 | Create bespoke icon using photo or symbol, background, shape, border, and label. | Input: Photo Picker image or bundled symbol + style params. Output: saved bitmap/preset in Room/app storage. | Photo Picker, Room | Exported icon usable in Icon Studio and shortcut apply; supports undo/reset. | `COMPLETED` |
| `FR-204` | Launcher Icon Pack & 3rd-Party Import | P2 | Apply full icon pack inside built-in launcher; auto-style unmatched apps; import external icon packs. | Parses standard icon pack APKs (`appfilter.xml`, etc.). | Built-in Launcher (`FR-501`) | Zero duplicate icons inside own launcher; unmatched apps auto-masked; invalid pack imports fail gracefully. | `NEEDS TESTING` |

## Wallpapers & Themes (Spec §6.6)

| ID | Feature Name | Pri | Description | Inputs / Outputs / Permissions | Dependencies | Acceptance Criteria | Status |
|---|---|---|---|---|---|---|---|
| `FR-301` | Static Wallpapers | P1 | Browse by category, favourite, crop, set for home, lock, or both. | Uses `SET_WALLPAPER` (install-time). Output: applied system wallpaper + saved favourite. | `WallpaperManager`, Room | Crop preview accurate to device aspect ratio; handles Home/Lock/Both targets; works offline for bundled walls. | `COMPLETED` |
| `FR-302` | One-Tap Bundled Themes | P1 | Apply wallpaper + widgets + icons + colours together with guided checklist. | Because Android requires user confirmation for widgets/shortcuts, displays a short step-by-step checklist. | `FR-101`, `FR-202`, `FR-301` | Users can selectively pick components (wallpaper, widgets, icons); checklist tracks completion accurately; undo snapshot saved first. | `COMPLETED` |
| `FR-303` | Live, Parallax & Depth Wallpapers | P2 | Interactive animated/gyro wallpapers and depth layering. | Uses `WallpaperService` / sensor input; battery-saver fallback. | Sensors / OpenGL or Canvas | Smooth 60 fps; pauses when screen off or hidden; battery impact kept low. | `NEEDS TESTING` |
| `FR-304` | Auto-Changing Wallpapers | P2 | Automatically rotate wallpapers by time of day or schedule. | `WorkManager` scheduled task + user playlist/rules. | `WorkManager`, DataStore | Switches on schedule (accounting for Doze delays); instant pause/disable toggle. | `NEEDS TESTING` |

## Navigation Bar, Overlays & Liquid Glass (Spec §6.3, §6.4)

| ID | Feature Name | Pri | Description | Inputs / Outputs / Permissions | Dependencies | Acceptance Criteria | Status |
|---|---|---|---|---|---|---|---|
| `FR-401` | Nav Bar Studio & Accessibility Overlay | P2 | Styles: liquid pill, neon line, glass dock, gradient wave, animated characters, custom image. Height/width/colour/transparency/button order/icons; tap/double-tap/long-press/swipe actions; auto-hide (keyboard, games, video, fullscreen). | Master switch **off by default**; instant off switch. Requires `AccessibilityService` after prominent disclosure & consent. | `AccessibilityService` | Zero personal data collected; app works completely if denied/blocked (e.g. Android 17 Advanced Protection); auto-hides reliably. | `NEEDS TESTING` |
| `FR-402` | Liquid Glass Rendering Engine | P2 | Controls: blur strength, tint, transparency, edge highlight, refraction, depth, motion shine. Presets: Low, Balanced, High. | Tiered rendering: API 37.2+ `setBackdropRenderEffect`; API 33–37.1 custom AGSL shader blur/refraction; API 31–32 simple blur; older/low-end/battery-saver translucent panel (no blur). | Compose / RenderEffect / AGSL | Automatic capability detection; respects "Reduce transparency"; maintains ≥ 60 fps on mid-range hardware. | `NEEDS TESTING` |
| `FR-403` | Island-Style Pill, Edge Lighting & Charging Animation | P3 | Dynamic pill overlay for music/timer/charging; notification edge lighting; charging animation. | Optional overlay permissions + Notification listener as needed. | `FR-401`, Notification Listener | Strictly optional; instant toggle off; Play Store policy verified prior to release. | `NEEDS TESTING` |

## Launcher (Spec §6.5)

| ID | Feature Name | Pri | Description | Inputs / Outputs / Permissions | Dependencies | Acceptance Criteria | Status |
|---|---|---|---|---|---|---|---|
| `FR-501` | Custom Home Screen Launcher | P2 | Grid `4x5` to `6x8`, multiple pages, dock, folders, A–Z app drawer with search, Android widget hosting (`AppWidgetHost`). | Requests `ROLE_HOME` only when user taps "Use as my launcher". | Room, `AppWidgetHost`, `LauncherApps` | Daily-driver stable; hosts standard & own widgets; handles app install/uninstall events; smooth icon grid & dock. | `NEEDS TESTING` |
| `FR-502` | Launcher Gestures, Hide Apps & Dots | P2 | Swipe/double-tap gestures, hide apps, lock layout, notification dots. | Notification dots require Notification access. | `FR-501`, Notification Listener | Gestures configurable and conflict-free; tested across multiple OEM brands; dots degrade cleanly without permission. | `NEEDS TESTING` |
| `FR-503` | Launcher Page Transitions, Smart Folders & Backup | P3 | Transition animations, auto-grouped smart folders, layout backup/restore. | Serialized layout stored locally & optionally in cloud. | `FR-501`, `FR-702` | Layout restores cleanly across restarts/reinstalls; transitions honour reduced motion. | `NEEDS TESTING` |

## AI Features — Gemini (Spec §6.7)

| ID | Feature Name | Pri | Description | Inputs / Outputs / Permissions | Dependencies | Acceptance Criteria | Status |
|---|---|---|---|---|---|---|---|
| `FR-601` | AI Theme Generator (Gemini) | P2 | "Make a theme from my photo" and "Describe your style" generating colours, wallpaper match, and widget styles. | Input: user photo (Photo Picker) or text prompt. Sent to backend proxy holding Gemini API key. | Backend proxy, Gemini API | Zero API keys in APK; validates/sanitizes returned palette; clear error/offline handling. | `NEEDS TESTING` |
| `FR-602` | AI Wallpapers & Icon Styles | P3 | Generate custom wallpapers and icon style sets with usage limits, content filtering, and report button. | Server-enforced quotas, safety filtering, report endpoint. | Backend proxy, Play Billing | Enforces free/premium quotas; abusive content blocked & reportable; transparent user disclosures. | `NEEDS TESTING` |

## Account, Sharing, Settings & Monetization (Spec §6.8, §9)

| ID | Feature Name | Pri | Description | Inputs / Outputs / Permissions | Dependencies | Acceptance Criteria | Status |
|---|---|---|---|---|---|---|---|
| `FR-701` | Settings, Permission Manager, Help & Feedback | P1 | Favourites management, permission dashboard with plain-language explanations, language picker, help & feedback. | Reads live OS permission states; deep-links to settings only on explicit tap. | DataStore | Shows accurate granted/denied state for every permission; never nags at launch. | `COMPLETED` |
| `FR-702` | Optional Sign-In, Cloud Backup & Share Links | P2 | Optional Firebase Auth, cloud backup of presets/setups, local export/import, shareable links. | Mandatory **in-app and web account deletion** when accounts exist. | Firebase Auth, Firestore, Storage | Core app fully usable without account; export/import validates schema; deletion wipes user cloud data. | `NEEDS TESTING` |
| `FR-703` | Community Gallery & Creator Store | P3 | Publish/browse creator setups with moderation, reporting, and store review workflow. | Backend moderation queue, abuse reporting. | `FR-702`, Firestore, Storage | Moderation checks active before public visibility; report flow functional; privacy policy updated. | `NEEDS TESTING` |
| `FR-704` | Free / Premium Subscriptions & Billing | P3 | Google Play Billing (monthly, yearly, one-time) unlocking all packs, advanced glass controls, AI, cloud backup. | Server-side purchase verification; no ads over home screen or apply flows. | Play Billing Library, Backend | Receipt verification server-side; restore purchases works; clear upgrade/cancel UI. | `PARTIALLY COMPLETED` |

---

## Permissions Matrix (Spec §7 + Audit Notes)

| Permission / Role | Used For | When to Request | Priority |
|---|---|---|---|
| `SET_WALLPAPER` | Applying wallpapers | Install-time (normal permission) | P1 |
| `POST_NOTIFICATIONS` (API 33+) | Reminders & new theme alerts | After first useful action (never at launch) | P1 |
| `ACCESS_COARSE_LOCATION` | Local weather | Only when adding weather widget (typed city works without it) | P1 |
| `READ_CALENDAR` | Calendar widget events | Only when adding event view to calendar widget | P1 |
| Android Photo Picker | Photos widget, custom icon maker, AI photo theme | Invoked directly (no broad storage permission needed) | P1/P2 |
| Notification Access (`NotificationListenerService`) | Music widget, launcher notification dots | When user enables those features | P2 |
| `AccessibilityService` | Nav bar & overlays only | Only after prominent disclosure & explicit user consent | P2/P3 |
| Default Home App (`ROLE_HOME`) | Built-in launcher | When user taps "Use as my launcher" | P2 |
| Health Connect (Steps)* | Steps/habits widget | Only when user enables step tracking in widget | P2 |
| Contact Picker* | Contacts widget | Invoked directly (minimizes `READ_CONTACTS` need) | P2 |
| Torch (`CameraManager` / `FLASHLIGHT`)* | Quick controls widget torch toggle | Install-time / runtime check depending on API | P2 |

*\*Identified during audit from `widgets.pdf` §6.1; not listed in §7 summary table.*
