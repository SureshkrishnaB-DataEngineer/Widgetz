package com.widgetz.core.model

import kotlinx.serialization.Serializable

/** Unified UI state wrapper ensuring every screen handles loading, empty, error, and offline states. */
sealed interface ScreenState<out T> {
    data object Loading : ScreenState<Nothing>
    data class Content<T>(val data: T, val isOffline: Boolean = false) : ScreenState<T>
    data class Empty(val message: String) : ScreenState<Nothing>
    data class Error(val message: String, val isOffline: Boolean = false) : ScreenState<Nothing>
}

enum class ThemeMode(val key: String, val label: String) {
    SYSTEM("system", "Follow system"),
    LIGHT("light", "Light"),
    DARK("dark", "Dark"),
    AMOLED("amoled", "AMOLED black"),
    ;

    companion object {
        fun fromKey(key: String): ThemeMode = entries.firstOrNull { it.key == key } ?: SYSTEM
    }
}

enum class TimeFormatPreference(val key: String, val label: String) {
    SYSTEM("system", "System default"),
    H12("12h", "12-hour"),
    H24("24h", "24-hour"),
    ;

    companion object {
        fun fromKey(key: String): TimeFormatPreference = entries.firstOrNull { it.key == key } ?: SYSTEM
    }
}

enum class WeatherUnit(val key: String, val symbol: String) {
    CELSIUS("C", "°C"),
    FAHRENHEIT("F", "°F"),
    ;

    companion object {
        fun fromKey(key: String): WeatherUnit = entries.firstOrNull { it.key == key } ?: CELSIUS
    }
}

enum class StarterStyle(val key: String, val title: String, val subtitle: String, val primaryHex: Long, val secondaryHex: Long) {
    LIQUID_GLASS("liquid_glass", "Liquid glass", "Frosted depth, violet & aqua glow", 0xFF5B4BE1, 0xFF19B5C9),
    MINIMAL("minimal", "Minimal", "Quiet ink surfaces & crisp spacing", 0xFF2D2B42, 0xFF6B7280),
    NEON("neon", "Neon", "Vibrant luminous edges over night tones", 0xFF7C3AED, 0xFF06B6D4),
    CUTE_PASTEL("pastel", "Cute and pastel", "Soft peach, lilac & airy rounded shapes", 0xFFC084FC, 0xFFFB7185),
    ;

    companion object {
        fun fromKey(key: String): StarterStyle = entries.firstOrNull { it.key == key } ?: LIQUID_GLASS
    }
}

data class UserPreferences(
    val onboardingCompleted: Boolean = false,
    val starterStyle: StarterStyle = StarterStyle.LIQUID_GLASS,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val useMaterialYou: Boolean = false,
    val reduceTransparency: Boolean = false,
    val appLanguage: String = "system",
    val weatherUnit: WeatherUnit = WeatherUnit.CELSIUS,
    val timeFormat: TimeFormatPreference = TimeFormatPreference.SYSTEM,
    val activeThemeId: String? = null,
    val activeWallpaperId: String = "aurora_glass",
    val defaultWeatherCity: String = "Bengaluru",
)

data class ThemePreset(
    val id: String,
    val name: String,
    val category: String,
    val description: String,
    val isHero: Boolean = false,
    val accentVioletHex: Long = 0xFF5B4BE1,
    val accentAquaHex: Long = 0xFF19B5C9,
    val surfaceHex: Long = 0xFF17152F,
    val wallpaperId: String? = null,
    val iconPackId: String? = null,
    val widgetPresetIds: List<String> = emptyList(),
    val isPremium: Boolean = false,
    val isFavourite: Boolean = false,
    val source: String = "bundled",
    val createdAtEpochMs: Long = 0L,
)

data class WallpaperItem(
    val id: String,
    val title: String,
    val category: String,
    val type: String = "static",
    val gradientColors: List<Long>,
    val accentOrbColors: List<Long>,
    val isPremium: Boolean = false,
    val isFavourite: Boolean = false,
)

@Serializable
data class RestoreSnapshot(
    val id: String,
    val createdAtEpochMs: Long,
    val label: String,
    val previousThemeId: String? = null,
    val previousWallpaperPath: String? = null,
    val previousThemeModeKey: String = "system",
    val previousReduceTransparency: Boolean = false,
    val previousUseMaterialYou: Boolean = false,
    val previousActiveWallpaperId: String = "aurora_glass",
    val appliedComponents: List<String> = emptyList(),
)
