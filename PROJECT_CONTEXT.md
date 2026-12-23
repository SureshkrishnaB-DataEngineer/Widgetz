# PROJECT_CONTEXT.md

> Authoritative product vision, constraints, UX principles, visual design tokens, and project-wide conventions distilled from [`widgets.pdf`](widgets.pdf) (Version 1.0, December 2026).

---

## 1. Original Project Requirements & Vision

Build **one Android personalization app** that lets users restyle their entire phone in a few taps: themes, widgets, icons, navigation bar, wallpapers, home screen launcher, and liquid-glass effects. It should be **simple for a first-time user** and **deep for a power user**.

- **Repository:** `SureshkrishnaB-DataEngineer/Widgetz`
- **Source spec:** [`widgets.pdf`](widgets.pdf) (8 pages, December 2026)
- **Originality rule:** Use original artwork, icons, and naming only — never Apple assets or trademarked names.

## 2. Target Users

| Persona | Goal |
|---|---|
| **Quick stylers** | Want a finished, cohesive, good-looking setup in under a minute. |
| **Tinkerers** | Want fine-grained control over colour, font, shape, blur, opacity, and gestures. |
| **Creators** | Want to build custom setups and share them with others. |

## 3. Core Design Principles

1. **Preview before applying:** Every theme, widget, icon pack, wallpaper, and nav bar style can be previewed before committing changes.
2. **Fully reversible:** Every change can be undone, with a one-tap **"Restore my original look"** action.
3. **Just-in-time permissions:** Ask for a permission only when a feature needs it, and explain why first (zero permission pop-ups at launch).
4. **Smooth & battery-friendly:** Smooth performance and light battery usage matter more than extra visual effects.

## 4. Android Platform Limits (Non-Rooted Devices)

Build and market features strictly within what standard, unrooted Android allows:

| Feature | What Is Possible | Platform Limit |
|---|---|---|
| Widgets | Fully custom home screen widgets (Jetpack Glance / `RemoteViews`) | Limited layouts and animation; no live blur inside a widget |
| App icons | Full icon packs inside the app's own launcher; pinned shortcuts on third-party launchers | Shortcuts added one by one; original icon remains; some OEMs add a badge |
| Navigation bar | Styled overlay layer drawn over the system bar | Requires `AccessibilityService`; does not replace the real system bar |
| Liquid glass | Real blur and refraction inside the app's own screens and launcher | Cannot restyle other apps; home screen widgets can only simulate it |
| Wallpaper | Static and live wallpapers | User picks image inside the app for custom effects |
| **Out of scope** | System fonts, Quick Settings, boot animation, lock screen design | Controlled by Android / OEM — **do not offer or advertise** |

**Key strategic decision:** Include an optional custom **launcher (home screen)** in Phase 2. Without it, "full customisation" is limited to widgets, wallpapers, and shortcuts.

**Play Store risk:** Using `AccessibilityService` for visual customization requires a Play Console declaration, prominent in-app disclosure, and explicit user consent; approval is not guaranteed. Android 17 Advanced Protection blocks it for non-accessibility tools. Keep nav bar and overlay features completely optional so the rest of the app works cleanly without them.

## 5. App Structure & Main User Flow

### Navigation
Five bottom tabs inside a floating glass tab bar. **Profile** and **Settings** sit at the top right of **Home**.

| Tab | Contents |
|---|---|
| **Home** | Theme of the day, trending setups, categories, search, saved items |
| **Widgets** | Widget gallery by type and size, Widget Studio editor |
| **Icons** | Icon packs, custom icon maker, apply flow |
| **Walls** | Static, live, depth, and auto-changing wallpapers |
| **Studio** | Nav bar, launcher, glass effects, gestures, edge lighting, my setups |

### Main User Flow
`Onboarding` → `Choose a style` → `Preview a theme` → `Choose what to apply (wallpaper, widgets, icons, bar)` → `Grant only needed permissions` → `Apply` → `Fine-tune in Studio`.

## 6. Screen Designs Summary (Spec pp. 3–5)

- **Onboarding ("Make it yours"):** Max 3 steps (pick style, preview, apply); no sign-in required; no permission pop-ups at launch; "Skip" always visible. Initial styles shown: Liquid glass, Minimal, Neon, Cute and pastel.
- **Home / Discover:** Large title, search bar ("Search themes, widgets, icons"), one hero card ("Theme of the day" e.g. Aurora Glass with direct Apply button), filter chips (All, Glass, Neon, Minimal, etc.), 2-column theme preview grid (e.g. Dune, Mono, Candy, Night), long-press to save, floating glass tab bar.
- **Widget Studio:** Live preview on user's chosen wallpaper; bottom sheet tabs (`Style`, `Colour`, `Font`, `Actions`); sliders for `Blur`, `Opacity`, `Corner radius`; undo, redo, reset, save as preset; single primary CTA (`Add to home screen`).
- **Icon Studio:** Style chips switch whole pack instantly (Glass, Neon, Flat, Clay); tap single icon to customize just that app; controls for shape (e.g., squircle), size (e.g., 100%), colour, labels; clearly indicate **launcher** vs **shortcut** apply method before applying; primary CTA (`Apply icon pack`).
- **Nav Bar Studio (Phase 2):** Master switch at top (**off by default**); style list with mini preview per row (Liquid pill, Neon line, Glass dock, Gradient wave); height, transparency, gesture mapping controls; explicit disclosure + consent screen before opening Accessibility settings; `Preview bar` button.
- **Finished Home Screen / Launcher (Phase 2):** Large clock, weather, battery, music widgets; matching glass icons and dock; consistent corner radius, spacing, and accent colour across all elements.

## 7. Visual Design Rules

| Element | Rule |
|---|---|
| Style | Liquid glass over rich wallpapers: frosted panels, thin light border, soft depth. Original artwork only. |
| Colour | Accent violet `#5B4BE1`, aqua `#19B5C9`, ink `#17152F`; support Material You dynamic wallpaper colours when enabled by user. |
| Theme Modes | Light, dark, AMOLED black, follow system. |
| Typography | One clean sans-serif family; sizes `12`, `14`, `16`, `22`, `28 sp`; respect system font scale. |
| Shape & Spacing | `8 dp` grid; corner radius `16` to `28 dp`; minimum touch target `48 dp`. |
| Motion | Spring animations `200` to `350 ms`; light haptic feedback on apply; honour system reduced-motion setting. |
| UI States | Every screen must design and handle **loading**, **empty**, **error**, and **offline** states. |
| Readability | Text contrast ≥ `4.5:1`; `"Reduce transparency"` toggle converts glass panels to solid panels. |

## 8. Non-Functional Requirements & Quality Targets

- **Frame rate:** ≥ 60 fps while scrolling and editing.
- **Cold start:** < 2 seconds on a mid-range device.
- **Offline support:** Core features (browsing bundled assets, editing presets, widgets without network data, icons, restore) work offline.
- **Privacy:** Zero personal data collected from `AccessibilityService`. Keep AI/external API keys server-side.
- **Compatibility:** Test across Samsung, Xiaomi, Oppo/Vivo/Realme, OnePlus, Motorola, and Pixel.
- **Accessibility:** Full TalkBack support and large-text scaling.
- **Monetization guardrails:** Free tier covers basic themes, widgets, and icons. Premium (monthly, yearly, or one-time) covers all packs, advanced glass controls, AI generation, and cloud backup. If ads are introduced, **never** show ads over the home screen or during an apply flow.

## 9. Existing Implementation Details

All three roadmap phases (P1–P3) are implemented across **20 Gradle modules** in Kotlin + Jetpack Compose with dual distribution flavors (`standard` Play Protect safe default, `full` optional Accessibility/NotificationListener — see `DEC-009`). See [`DEVELOPMENT_STATUS.md`](DEVELOPMENT_STATUS.md) and [`TECHNICAL_ARCHITECTURE.md`](TECHNICAL_ARCHITECTURE.md) for current details; original audit baseline preserved in [`PROJECT_AUDIT.md`](PROJECT_AUDIT.md).

## 10. Project-Wide Conventions

- Coding, Git, docs, and AI agent conventions are maintained authoritatively in [`AGENTS.md`](AGENTS.md).
- App naming, `applicationId`, localization scope, and asset delivery strategy are tracked as pending decisions in [`DECISION_LOG.md`](DECISION_LOG.md).
