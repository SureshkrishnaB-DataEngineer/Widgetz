package com.widgetz.core.database

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "themes",
    indices = [Index("name"), Index("category"), Index("is_favourite")],
)
data class ThemeEntity(
    @PrimaryKey val id: String,
    val name: String,
    val category: String,
    val description: String,
    @ColumnInfo(name = "is_hero") val isHero: Boolean,
    @ColumnInfo(name = "accent_violet_hex") val accentVioletHex: Long,
    @ColumnInfo(name = "accent_aqua_hex") val accentAquaHex: Long,
    @ColumnInfo(name = "surface_hex") val surfaceHex: Long,
    @ColumnInfo(name = "wallpaper_id") val wallpaperId: String?,
    @ColumnInfo(name = "icon_pack_id") val iconPackId: String?,
    @ColumnInfo(name = "widget_preset_ids_json") val widgetPresetIdsJson: String,
    @ColumnInfo(name = "is_premium") val isPremium: Boolean,
    @ColumnInfo(name = "is_favourite") val isFavourite: Boolean,
    val source: String,
    @ColumnInfo(name = "created_at_epoch_ms") val createdAtEpochMs: Long,
)

@Entity(
    tableName = "wallpapers",
    indices = [Index("category"), Index("is_favourite")],
)
data class WallpaperEntity(
    @PrimaryKey val id: String,
    val title: String,
    val category: String,
    val type: String,
    @ColumnInfo(name = "gradient_colors_json") val gradientColorsJson: String,
    @ColumnInfo(name = "orb_colors_json") val orbColorsJson: String,
    @ColumnInfo(name = "is_premium") val isPremium: Boolean,
    @ColumnInfo(name = "is_favourite") val isFavourite: Boolean,
)

@Entity(
    tableName = "widget_presets",
    indices = [Index("widget_type")],
)
data class WidgetPresetEntity(
    @PrimaryKey val id: String,
    @ColumnInfo(name = "widget_type") val widgetType: String,
    @ColumnInfo(name = "size_preset") val sizePreset: String,
    val name: String,
    @ColumnInfo(name = "config_json") val configJson: String,
    @ColumnInfo(name = "is_user_preset") val isUserPreset: Boolean,
    @ColumnInfo(name = "updated_at_epoch_ms") val updatedAtEpochMs: Long,
)

@Entity(tableName = "widget_instances")
data class WidgetInstanceEntity(
    @PrimaryKey @ColumnInfo(name = "app_widget_id") val appWidgetId: Int,
    @ColumnInfo(name = "preset_id") val presetId: String,
    @ColumnInfo(name = "config_json") val configJson: String,
    @ColumnInfo(name = "last_refreshed_epoch_ms") val lastRefreshedEpochMs: Long,
)

@Entity(
    tableName = "note_todo_items",
    indices = [Index("item_type"), Index("widget_instance_id")],
)
data class NoteTodoItemEntity(
    @PrimaryKey val id: String,
    @ColumnInfo(name = "widget_instance_id") val widgetInstanceId: Int?,
    @ColumnInfo(name = "item_type") val itemType: String,
    val title: String,
    @ColumnInfo(name = "is_checked") val isChecked: Boolean,
    @ColumnInfo(name = "target_date_epoch_ms") val targetDateEpochMs: Long?,
    @ColumnInfo(name = "sort_order") val sortOrder: Int,
)

@Entity(tableName = "weather_cache")
data class WeatherCacheEntity(
    @PrimaryKey @ColumnInfo(name = "location_key") val locationKey: String,
    @ColumnInfo(name = "display_name") val displayName: String,
    @ColumnInfo(name = "payload_json") val payloadJson: String,
    @ColumnInfo(name = "fetched_at_epoch_ms") val fetchedAtEpochMs: Long,
)

@Entity(tableName = "icon_packs")
data class IconPackEntity(
    @PrimaryKey val id: String,
    val name: String,
    @ColumnInfo(name = "style_key") val styleKey: String,
    val shape: String,
    @ColumnInfo(name = "accent_hex") val accentHex: Long,
    @ColumnInfo(name = "background_hex") val backgroundHex: Long,
    @ColumnInfo(name = "glyph_tint_hex") val glyphTintHex: Long,
    @ColumnInfo(name = "is_premium") val isPremium: Boolean,
)

@Entity(
    tableName = "custom_icon_overrides",
    indices = [Index("target_package")],
)
data class CustomIconOverrideEntity(
    @PrimaryKey val id: String,
    @ColumnInfo(name = "pack_id") val packId: String?,
    @ColumnInfo(name = "target_package") val targetPackage: String,
    @ColumnInfo(name = "target_activity") val targetActivity: String,
    @ColumnInfo(name = "custom_label") val customLabel: String,
    @ColumnInfo(name = "icon_symbol_key") val iconSymbolKey: String,
    @ColumnInfo(name = "photo_uri") val photoUri: String?,
    val shape: String,
    @ColumnInfo(name = "border_hex") val borderHex: Long,
    @ColumnInfo(name = "bg_hex") val bgHex: Long,
    @ColumnInfo(name = "glyph_tint_hex") val glyphTintHex: Long,
    @ColumnInfo(name = "size_scale") val sizeScale: Float,
    @ColumnInfo(name = "show_label") val showLabel: Boolean,
)

@Entity(
    tableName = "restore_snapshots",
    indices = [Index("created_at_epoch_ms")],
)
data class RestoreSnapshotEntity(
    @PrimaryKey val id: String,
    @ColumnInfo(name = "created_at_epoch_ms") val createdAtEpochMs: Long,
    val label: String,
    @ColumnInfo(name = "previous_theme_id") val previousThemeId: String?,
    @ColumnInfo(name = "previous_wallpaper_path") val previousWallpaperPath: String?,
    @ColumnInfo(name = "previous_settings_json") val previousSettingsJson: String,
    @ColumnInfo(name = "applied_components_json") val appliedComponentsJson: String,
)
