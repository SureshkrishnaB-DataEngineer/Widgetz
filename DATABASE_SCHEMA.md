# DATABASE_SCHEMA.md

> **Status:** Room database `widgetz_db` **v2 implemented** (`MIGRATION_1_2` non-destructive) in `:core:database` and DataStore (`widgetz_prefs` + `widgetz_phase2_prefs`) in `:core:datastore`. Cloud Firestore remains planned for optional future cloud sync.
> Never store passwords, API keys, access tokens, or personal Accessibility data in any table or collection.

---

## 1. Local Relational Database (Room — Phase 1 & 2)

Database name: `widgetz_db` | Current version: `2` (12 entities + `BundledSeedCatalog` + `MIGRATION_1_2`).

### Planned Tables

#### `themes`
Catalog of bundled (P1) and remote/AI/community (P2/P3) theme presets.

| Column | Type | Key / Index | Notes |
|---|---|---|---|
| `id` | `TEXT` | PK | Unique slug / UUID |
| `name` | `TEXT` | Index | Display name (e.g., `Aurora Glass`) |
| `category` | `TEXT` | Index | `glass`, `neon`, `minimal`, `pastel`, etc. |
| `is_hero` | `INTEGER` | — | Boolean flag for Theme of the Day |
| `accent_violet_hex` | `TEXT` | — | Primary accent override |
| `accent_aqua_hex` | `TEXT` | — | Secondary accent override |
| `wallpaper_id` | `TEXT` | FK → `wallpapers.id` (nullable) | Bundled wallpaper |
| `icon_pack_id` | `TEXT` | FK → `icon_packs.id` (nullable) | Bundled icon pack |
| `widget_preset_ids_json` | `TEXT` | — | JSON list of included widget presets |
| `is_premium` | `INTEGER` | — | Free vs. Premium entitlement flag |
| `is_favourite` | `INTEGER` | Index | User saved state |
| `source` | `TEXT` | — | `bundled`, `remote`, `ai`, `community` |
| `created_at_epoch_ms` | `INTEGER` | — | Timestamp |

#### `wallpapers`
| Column | Type | Key / Index | Notes |
|---|---|---|---|
| `id` | `TEXT` | PK | Unique ID |
| `title` | `TEXT` | — | Display title |
| `category` | `TEXT` | Index | Category tag |
| `type` | `TEXT` | — | `static` (P1), `live`/`parallax`/`depth` (P2) |
| `asset_uri` | `TEXT` | — | Local drawable/file URI or cached URL |
| `is_premium` | `INTEGER` | — | Entitlement flag |
| `is_favourite` | `INTEGER` | Index | User saved state |

#### `widget_presets`
User-saved and bundled widget configurations from Widget Studio.

| Column | Type | Key / Index | Notes |
|---|---|---|---|
| `id` | `TEXT` | PK | Unique ID |
| `widget_type` | `TEXT` | Index | `clock`, `calendar`, `weather`, `battery`, `photos`, `notes`, etc. |
| `size_preset` | `TEXT` | — | `2x1`, `2x2`, `4x1`, `4x2`, `4x4` |
| `name` | `TEXT` | — | User or preset name |
| `config_json` | `TEXT` | — | Serialized style, colours, font, opacity, radius, border, shadow, padding, units, tap action |
| `is_user_preset` | `INTEGER` | — | `0` bundled, `1` saved by user |
| `updated_at_epoch_ms` | `INTEGER` | — | Last edited timestamp |

#### `widget_instances`
Maps active pinned OS `appWidgetId` instances to their configuration so widgets survive reboot.

| Column | Type | Key / Index | Notes |
|---|---|---|---|
| `app_widget_id` | `INTEGER` | PK | Android `AppWidgetManager` ID |
| `preset_id` | `TEXT` | FK → `widget_presets.id` | Active preset snapshot or reference |
| `override_config_json` | `TEXT` | — | Instance-specific tweaks (e.g., city, countdown target, photo URIs) |
| `last_refreshed_epoch_ms` | `INTEGER` | — | Last successful worker refresh |

#### `note_todo_items`
Local storage for Notes, To-Do, Quotes & Countdown widget (`FR-107`).

| Column | Type | Key / Index | Notes |
|---|---|---|---|
| `id` | `TEXT` | PK | Unique ID |
| `widget_instance_id` | `INTEGER` | Index (nullable) | Bound widget ID |
| `item_type` | `TEXT` | Index | `note`, `todo`, `quote`, `countdown` |
| `title` | `TEXT` | — | Content / label |
| `is_checked` | `INTEGER` | — | For to-do items |
| `target_date_epoch_ms` | `INTEGER` | — | For countdown items |
| `sort_order` | `INTEGER` | — | Display ordering |

#### `weather_cache`
Offline cache for Weather widget (`FR-104`).

| Column | Type | Key / Index | Notes |
|---|---|---|---|
| `location_key` | `TEXT` | PK | Rounded lat/lon grid or normalized city name |
| `display_name` | `TEXT` | — | City / area label |
| `payload_json` | `TEXT` | — | Normalized current, hourly, weekly forecast |
| `fetched_at_epoch_ms` | `INTEGER` | — | Cache freshness check |

#### `icon_packs` & `custom_icon_overrides`
- **`icon_packs`:** `id` (PK), `name`, `style_key` (`glass`/`neon`/`flat`/`clay`/`pastel`/`monochrome`), `shape`, `is_premium`, `source` (`bundled`/`imported`).
- **`custom_icon_overrides`:** `id` (PK), `pack_id` (FK nullable), `target_package` (Index), `target_activity`, `custom_label`, `icon_asset_uri`, `shape`, `border_hex`, `bg_hex`, `size_scale`.

#### `restore_snapshots`
Supports one-tap **"Restore my original look"** (`FR-004`).

| Column | Type | Key / Index | Notes |
|---|---|---|---|
| `id` | `TEXT` | PK | Snapshot ID |
| `created_at_epoch_ms` | `INTEGER` | Index | Snapshot time |
| `label` | `TEXT` | — | e.g., `Before Aurora Glass` |
| `previous_theme_id` | `TEXT` | — | Nullable |
| `previous_wallpaper_path` | `TEXT` | — | App-private copy of prior home wallpaper if readable |
| `previous_settings_json` | `TEXT` | — | Snapshot of DataStore appearance prefs |
| `applied_components_json` | `TEXT` | — | Tracks widgets/shortcuts/wallpaper applied (for guided revert) |

#### Phase 2 Planned Tables (Not Started)
- `launcher_pages`, `launcher_items`, `launcher_folders` (grid coordinates, widget IDs, hidden apps)
- `navbar_presets` (style, height, width, colour, transparency, button order, gesture actions)
- `habit_entries` (for `FR-110` habits/streaks)

---

## 2. Preferences Storage (Jetpack DataStore — Phase 1)

File name (proposed): `widgetz_prefs.preferences_pb`

| Key | Type | Default | Purpose |
|---|---|---|---|
| `onboarding_completed` | `Boolean` | `false` | Skip onboarding after completion/skip |
| `starter_style` | `String` | `"liquid_glass"` | Selected onboarding style |
| `theme_mode` | `String` | `"system"` | `light`, `dark`, `amoled`, `system` |
| `use_material_you` | `Boolean` | `false` | Follow wallpaper dynamic colours |
| `reduce_transparency` | `Boolean` | `false` | Turn glass panels into solid panels |
| `app_language` | `String` | `"system"` | Selected locale override |
| `weather_unit` | `String` | `"C"` | `C` or `F` |
| `time_format` | `String` | `"system"` | `system`, `12h`, `24h` |
| `glass_preset` | `String` | `"balanced"` | P2: `low`, `balanced`, `high` |
| `navbar_enabled` | `Boolean` | `false` | P2: master switch (strictly off by default) |

---

## 3. Cloud Database (Firestore — Phase 2/3, Not Started)

Planned collections (final schema will be locked when Phase 2 starts):
- `users/{uid}` — minimal profile metadata (deleted cleanly on account deletion request)
- `users/{uid}/backups/{backupId}` — exported setup/preset snapshots
- `catalog_themes/{themeId}` — remotely curated themes/wallpapers (public read)
- `community_setups/{setupId}` — P3 user-submitted setups with moderation status (`pending`/`approved`/`rejected`)
- `reports/{reportId}` — P3 abuse/content reports for community & AI outputs

---

## 4. Migrations Log

| Version | Date | Summary |
|---|---|---|
| `0` | 2026-12-23 | No database created yet (Phase 0 documentation baseline). |
