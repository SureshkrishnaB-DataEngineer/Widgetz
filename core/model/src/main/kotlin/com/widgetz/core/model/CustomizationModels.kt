package com.widgetz.core.model

import kotlinx.serialization.Serializable

enum class WidgetType(val key: String, val label: String, val description: String, val permissionNote: String? = null) {
    CLOCK("clock", "Clock", "Digital, analog & flip styles", null),
    CALENDAR("calendar", "Date & Calendar", "Month view & next events", "Optional Calendar access for events"),
    WEATHER("weather", "Weather", "Now, hourly & weekly forecast", "Location or typed city"),
    BATTERY("battery", "Battery & Storage", "Level, charging & free space", null),
    PHOTOS("photos", "Photos", "Single or rotating shaped frame", "Uses Android Photo Picker"),
    NOTES("notes", "Notes & Countdown", "To-do ticks, quotes & days left", null),
    ;

    companion object {
        fun fromKey(key: String): WidgetType = entries.firstOrNull { it.key == key } ?: CLOCK
    }
}

enum class WidgetSizePreset(val key: String, val label: String, val widthCells: Int, val heightCells: Int) {
    SIZE_2X1("2x1", "2×1", 2, 1),
    SIZE_2X2("2x2", "2×2", 2, 2),
    SIZE_4X1("4x1", "4×1", 4, 1),
    SIZE_4X2("4x2", "4×2", 4, 2),
    SIZE_4X4("4x4", "4×4", 4, 4),
    ;

    companion object {
        fun fromKey(key: String): WidgetSizePreset = entries.firstOrNull { it.key == key } ?: SIZE_4X2
    }
}

@Serializable
enum class WidgetBackgroundStyle(val label: String) {
    SIMULATED_GLASS("Glass"),
    SOLID("Solid"),
    GRADIENT("Gradient"),
    PHOTO("Photo"),
}

@Serializable
enum class ClockStyle(val label: String) {
    DIGITAL("Digital"),
    ANALOG("Analog"),
    FLIP("Flip"),
}

@Serializable
enum class PhotoFrameShape(val label: String) {
    ROUNDED("Rounded"),
    CIRCLE("Circle"),
    ARCH("Arch"),
    DIAMOND("Diamond"),
}

@Serializable
data class WidgetConfig(
    val widgetTypeKey: String = WidgetType.CLOCK.key,
    val sizeKey: String = WidgetSizePreset.SIZE_4X2.key,
    val backgroundStyle: WidgetBackgroundStyle = WidgetBackgroundStyle.SIMULATED_GLASS,
    val backgroundHex: Long = 0xFF1E1B3A,
    val gradientEndHex: Long = 0xFF134E5E,
    val textColorHex: Long = 0xFFFFFFFF,
    val accentColorHex: Long = 0xFF5B4BE1,
    val secondaryAccentHex: Long = 0xFF19B5C9,
    val fontFamily: String = "sans",
    val blurStrength: Float = 0.5f,
    val opacity: Float = 0.72f,
    val cornerRadiusDp: Int = 24,
    val borderWidthDp: Float = 1f,
    val shadowEnabled: Boolean = true,
    val paddingDp: Int = 16,
    val use24Hour: Boolean = false,
    val useCelsius: Boolean = true,
    val clockStyle: ClockStyle = ClockStyle.DIGITAL,
    val worldClockZone: String = "UTC",
    val cityQuery: String = "Bengaluru",
    val photoFrameShape: PhotoFrameShape = PhotoFrameShape.ROUNDED,
    val photoUris: List<String> = emptyList(),
    val tapAction: String = "open_app",
) {
    val widgetType: WidgetType get() = WidgetType.fromKey(widgetTypeKey)
    val sizePreset: WidgetSizePreset get() = WidgetSizePreset.fromKey(sizeKey)
}

data class WidgetPreset(
    val id: String,
    val widgetType: WidgetType,
    val sizePreset: WidgetSizePreset,
    val name: String,
    val config: WidgetConfig,
    val isUserPreset: Boolean = false,
    val updatedAtEpochMs: Long = 0L,
)

enum class NoteItemType(val key: String) {
    NOTE("note"),
    TODO("todo"),
    QUOTE("quote"),
    COUNTDOWN("countdown"),
    ;

    companion object {
        fun fromKey(key: String): NoteItemType = entries.firstOrNull { it.key == key } ?: NOTE
    }
}

data class NoteTodoItem(
    val id: String,
    val widgetInstanceId: Int? = null,
    val itemType: NoteItemType,
    val title: String,
    val isChecked: Boolean = false,
    val targetDateEpochMs: Long? = null,
    val sortOrder: Int = 0,
)

@Serializable
data class HourlyForecast(
    val timeLabel: String,
    val tempC: Double,
    val weatherCode: Int,
)

@Serializable
data class DailyForecast(
    val dayLabel: String,
    val minTempC: Double,
    val maxTempC: Double,
    val weatherCode: Int,
)

@Serializable
data class WeatherForecast(
    val locationKey: String,
    val displayName: String,
    val currentTempC: Double,
    val weatherCode: Int,
    val conditionLabel: String,
    val isDay: Boolean = true,
    val humidityPercent: Int? = null,
    val windKmh: Double? = null,
    val hourly: List<HourlyForecast> = emptyList(),
    val daily: List<DailyForecast> = emptyList(),
    val fetchedAtEpochMs: Long = 0L,
    val isStale: Boolean = false,
)

enum class IconPackStyle(val key: String, val label: String) {
    GLASS("glass", "Glass"),
    NEON("neon", "Neon"),
    FLAT("flat", "Flat"),
    CLAY("clay", "Clay"),
    PASTEL("pastel", "Pastel"),
    MONOCHROME("monochrome", "Mono"),
    ;

    companion object {
        fun fromKey(key: String): IconPackStyle = entries.firstOrNull { it.key == key } ?: GLASS
    }
}

enum class IconShape(val key: String, val label: String) {
    SQUIRCLE("squircle", "Squircle"),
    CIRCLE("circle", "Circle"),
    ROUNDED_SQUARE("rounded", "Rounded"),
    PEBBLE("pebble", "Pebble"),
    ;

    companion object {
        fun fromKey(key: String): IconShape = entries.firstOrNull { it.key == key } ?: SQUIRCLE
    }
}

data class IconPack(
    val id: String,
    val name: String,
    val style: IconPackStyle,
    val shape: IconShape,
    val accentHex: Long,
    val backgroundHex: Long,
    val glyphTintHex: Long,
    val isPremium: Boolean = false,
)

data class CustomIconOverride(
    val id: String,
    val packId: String? = null,
    val targetPackage: String,
    val targetActivity: String = "",
    val customLabel: String,
    val iconSymbolKey: String = "apps",
    val photoUri: String? = null,
    val shape: IconShape = IconShape.SQUIRCLE,
    val borderHex: Long = 0xFFFFFFFF,
    val bgHex: Long = 0xFF5B4BE1,
    val glyphTintHex: Long = 0xFFFFFFFF,
    val sizeScale: Float = 1.0f,
    val showLabel: Boolean = true,
)

data class DeviceAppInfo(
    val packageName: String,
    val activityName: String,
    val label: String,
)
