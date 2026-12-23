package com.widgetz.core.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.widgetz.core.model.ClockStyle
import com.widgetz.core.model.WidgetBackgroundStyle
import com.widgetz.core.model.WidgetConfig
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

@Database(
    entities = [
        ThemeEntity::class,
        WallpaperEntity::class,
        WidgetPresetEntity::class,
        WidgetInstanceEntity::class,
        NoteTodoItemEntity::class,
        WeatherCacheEntity::class,
        IconPackEntity::class,
        CustomIconOverrideEntity::class,
        RestoreSnapshotEntity::class,
        LauncherItemEntity::class,
        HabitEntryEntity::class,
        NavBarPresetEntity::class,
    ],
    version = 2,
    exportSchema = false,
)
abstract class WidgetzDatabase : RoomDatabase() {
    abstract fun themeDao(): ThemeDao
    abstract fun wallpaperDao(): WallpaperDao
    abstract fun widgetPresetDao(): WidgetPresetDao
    abstract fun widgetInstanceDao(): WidgetInstanceDao
    abstract fun noteTodoDao(): NoteTodoDao
    abstract fun weatherCacheDao(): WeatherCacheDao
    abstract fun iconDao(): IconDao
    abstract fun restoreSnapshotDao(): RestoreSnapshotDao
    abstract fun launcherItemDao(): LauncherItemDao
    abstract fun habitDao(): HabitDao
    abstract fun navBarPresetDao(): NavBarPresetDao

    companion object {
        @Volatile
        private var instance: WidgetzDatabase? = null

        fun getInstance(context: Context): WidgetzDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    WidgetzDatabase::class.java,
                    "widgetz_db",
                ).addMigrations(MIGRATION_1_2).build().also { instance = it }
            }
    }
}

/** Original zero-cost offline seed catalog aligned with widgets.pdf screen designs. */
object BundledSeedCatalog {
    private val json = Json { encodeDefaults = true }

    fun wallpapers(): List<WallpaperEntity> = listOf(
        WallpaperEntity("aurora_glass", "Aurora Glass", "Glass", "static", json.encodeToString(listOf(0xFF2B216E, 0xFF17152F, 0xFF0E6E82)), json.encodeToString(listOf(0xFF5B4BE1, 0xFF19B5C9)), false, false),
        WallpaperEntity("dune_horizon", "Dune Horizon", "Minimal", "static", json.encodeToString(listOf(0xFF3E2B2E, 0xFF8C5B4A, 0xFFE3B587)), json.encodeToString(listOf(0xFFF3C693, 0xFF5B4BE1)), false, false),
        WallpaperEntity("mono_slate", "Mono Slate", "Minimal", "static", json.encodeToString(listOf(0xFF0F1117, 0xFF1D2230, 0xFF394154)), json.encodeToString(listOf(0xFF94A3B8, 0xFF475569)), false, false),
        WallpaperEntity("candy_mist", "Candy Mist", "Pastel", "static", json.encodeToString(listOf(0xFF5D3FD3, 0xFFC084FC, 0xFFFDA4AF)), json.encodeToString(listOf(0xFFF9A8D4, 0xFF67E8F9)), false, false),
        WallpaperEntity("night_pulse", "Night Pulse", "Neon", "static", json.encodeToString(listOf(0xFF080716, 0xFF191243, 0xFF0C3B59)), json.encodeToString(listOf(0xFF00E5FF, 0xFFA855F7)), false, false),
        WallpaperEntity("fjord_calm", "Fjord Calm", "Nature", "static", json.encodeToString(listOf(0xFF102A43, 0xFF1D5B79, 0xFF468B97)), json.encodeToString(listOf(0xFF19B5C9, 0xFFA7F3D0)), false, false),
        WallpaperEntity("peach_bloom", "Peach Bloom", "Pastel", "static", json.encodeToString(listOf(0xFF4A2545, 0xFFB56576, 0xFFF4A261)), json.encodeToString(listOf(0xFFFFB703, 0xFFE56B6F)), false, false),
        WallpaperEntity("obsidian_wave", "Obsidian Wave", "Neon", "static", json.encodeToString(listOf(0xFF000000, 0xFF121026, 0xFF231942)), json.encodeToString(listOf(0xFF5B4BE1, 0xFF19B5C9)), false, false),
    )

    fun iconPacks(): List<IconPackEntity> = listOf(
        IconPackEntity("pack_glass", "Frost Glass", "glass", "squircle", 0xFF19B5C9, 0xFF5B4BE1, 0xFFFFFFFF, false),
        IconPackEntity("pack_neon", "Neon Edge", "neon", "circle", 0xFF00E5FF, 0xFF111026, 0xFF00E5FF, false),
        IconPackEntity("pack_flat", "Crisp Flat", "flat", "rounded", 0xFF5B4BE1, 0xFF2D2A54, 0xFFFFFFFF, false),
        IconPackEntity("pack_clay", "Soft Clay", "clay", "pebble", 0xFFF472B6, 0xFFEDE9FE, 0xFF17152F, false),
        IconPackEntity("pack_pastel", "Pastel Dew", "pastel", "squircle", 0xFFC084FC, 0xFFFCE7F3, 0xFF4C1D95, false),
        IconPackEntity("pack_mono", "Pure Mono", "monochrome", "rounded", 0xFFE2E8F0, 0xFF1E293B, 0xFFF8FAFC, false),
    )

    fun themes(): List<ThemeEntity> {
        val baseTime = 1766400000000L
        return listOf(
            ThemeEntity("aurora_glass", "Aurora Glass", "Glass", "Theme of the day — violet and aqua frosted panels", true, 0xFF5B4BE1, 0xFF19B5C9, 0xFF17152F, "aurora_glass", "pack_glass", json.encodeToString(listOf("preset_clock_glass", "preset_weather_glass", "preset_battery_glass")), false, false, "bundled", baseTime + 600),
            ThemeEntity("dune", "Dune", "Minimal", "Warm terracotta gradients & quiet minimal icons", false, 0xFFE3B587, 0xFF8C5B4A, 0xFF2C1E1F, "dune_horizon", "pack_flat", json.encodeToString(listOf("preset_clock_flip", "preset_notes_clean")), false, false, "bundled", baseTime + 500),
            ThemeEntity("mono", "Mono", "Minimal", "High-contrast slate monochrome for focus", false, 0xFFE2E8F0, 0xFF94A3B8, 0xFF0F1117, "mono_slate", "pack_mono", json.encodeToString(listOf("preset_clock_analog", "preset_battery_glass")), false, false, "bundled", baseTime + 400),
            ThemeEntity("candy", "Candy", "Pastel", "Airy lilac & rose soft clay cards", false, 0xFFC084FC, 0xFFFDA4AF, 0xFF311B4F, "candy_mist", "pack_pastel", json.encodeToString(listOf("preset_clock_glass", "preset_notes_clean")), false, false, "bundled", baseTime + 300),
            ThemeEntity("night", "Night", "Neon", "Deep midnight canvas with luminous cyan accents", false, 0xFFA855F7, 0xFF00E5FF, 0xFF080716, "night_pulse", "pack_neon", json.encodeToString(listOf("preset_clock_flip", "preset_weather_glass")), false, false, "bundled", baseTime + 200),
            ThemeEntity("fjord", "Fjord", "Glass", "Cool coastal blues & calm readable typography", false, 0xFF19B5C9, 0xFFA7F3D0, 0xFF102A43, "fjord_calm", "pack_glass", json.encodeToString(listOf("preset_calendar_glass", "preset_weather_glass")), false, false, "bundled", baseTime + 100),
        )
    }

    fun widgetPresets(): List<WidgetPresetEntity> {
        val now = 1766400000000L
        return listOf(
            WidgetPresetEntity("preset_clock_glass", "clock", "4x2", "Aurora Clock", json.encodeToString(WidgetConfig(widgetTypeKey = "clock", sizeKey = "4x2", clockStyle = ClockStyle.DIGITAL)), false, now),
            WidgetPresetEntity("preset_clock_analog", "clock", "2x2", "Ink Analog", json.encodeToString(WidgetConfig(widgetTypeKey = "clock", sizeKey = "2x2", clockStyle = ClockStyle.ANALOG, backgroundStyle = WidgetBackgroundStyle.SOLID, backgroundHex = 0xFF17152F)), false, now),
            WidgetPresetEntity("preset_clock_flip", "clock", "4x2", "Retro Flip", json.encodeToString(WidgetConfig(widgetTypeKey = "clock", sizeKey = "4x2", clockStyle = ClockStyle.FLIP, backgroundHex = 0xFF101321)), false, now),
            WidgetPresetEntity("preset_calendar_glass", "calendar", "4x2", "Month Glass", json.encodeToString(WidgetConfig(widgetTypeKey = "calendar", sizeKey = "4x2")), false, now),
            WidgetPresetEntity("preset_weather_glass", "weather", "4x2", "Forecast Glass", json.encodeToString(WidgetConfig(widgetTypeKey = "weather", sizeKey = "4x2")), false, now),
            WidgetPresetEntity("preset_battery_glass", "battery", "2x2", "Power Ring", json.encodeToString(WidgetConfig(widgetTypeKey = "battery", sizeKey = "2x2")), false, now),
            WidgetPresetEntity("preset_photos_arch", "photos", "2x2", "Arch Frame", json.encodeToString(WidgetConfig(widgetTypeKey = "photos", sizeKey = "2x2")), false, now),
            WidgetPresetEntity("preset_notes_clean", "notes", "4x2", "Daily Checklist", json.encodeToString(WidgetConfig(widgetTypeKey = "notes", sizeKey = "4x2")), false, now),
        )
    }

    fun noteTodoSeed(): List<NoteTodoItemEntity> = listOf(
        NoteTodoItemEntity("todo_1", null, "todo", "Pick your favorite wallpaper", false, null, 0),
        NoteTodoItemEntity("todo_2", null, "todo", "Pin a frosted clock widget", false, null, 1),
        NoteTodoItemEntity("quote_1", null, "quote", "Small details shape how every day feels.", false, null, 0),
        NoteTodoItemEntity("quote_2", null, "quote", "Simplicity is clarity with warmth.", false, null, 1),
        NoteTodoItemEntity("quote_3", null, "quote", "Make your screen calm enough to think.", false, null, 2),
        NoteTodoItemEntity("countdown_1", null, "countdown", "New Year", false, 1798761600000L, 0),
        NoteTodoItemEntity("note_1", null, "note", "Welcome to Widgetz! Tap + to add your own note or to-do.", false, null, 0),
    )

    fun habitSeed(): List<HabitEntryEntity> = listOf(
        HabitEntryEntity("habit_water", "Hydration", 8, 3, 4, "2026-12-23"),
        HabitEntryEntity("habit_walk", "Walk 6,000 steps", 6000, 2400, 2, "2026-12-23"),
    )

    fun navBarPresetSeed(): List<NavBarPresetEntity> = listOf(
        NavBarPresetEntity("nav_pill", "Liquid pill", "liquid_pill", 22, 42, 0.72f, 0xFF5B4BE1, "home", "lock_hint", true, true),
        NavBarPresetEntity("nav_neon", "Neon line", "neon_line", 10, 52, 0.85f, 0xFF19B5C9, "home", "recents", true, true),
        NavBarPresetEntity("nav_dock", "Glass dock", "glass_dock", 40, 82, 0.58f, 0xFFFFFFFF, "home", "back", true, true),
        NavBarPresetEntity("nav_wave", "Gradient wave", "gradient_wave", 18, 60, 0.78f, 0xFFF472B6, "home", "none", true, true),
        NavBarPresetEntity("nav_dots", "Animated dots", "animated_dots", 16, 48, 0.80f, 0xFFA855F7, "home", "recents", true, true),
    )

    suspend fun seedIfNeeded(db: WidgetzDatabase) {
        db.wallpaperDao().insertAllIgnore(wallpapers())
        db.iconDao().insertPacksIgnore(iconPacks())
        db.themeDao().insertAllIgnore(themes())
        db.widgetPresetDao().insertAllIgnore(widgetPresets())
        db.noteTodoDao().insertAllIgnore(noteTodoSeed())
        db.habitDao().insertAllIgnore(habitSeed())
        db.navBarPresetDao().insertAllIgnore(navBarPresetSeed())
    }
}
