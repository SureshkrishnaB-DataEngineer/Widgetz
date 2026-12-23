package com.widgetz.core.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CoreModelsTest {
    @Test
    fun themeModeFallbackReturnsSystem() {
        assertEquals(ThemeMode.SYSTEM, ThemeMode.fromKey("unknown"))
        assertEquals(ThemeMode.AMOLED, ThemeMode.fromKey("amoled"))
    }

    @Test
    fun widgetConfigResolvesEnumProperties() {
        val config = WidgetConfig(widgetTypeKey = "weather", sizeKey = "4x4")
        assertEquals(WidgetType.WEATHER, config.widgetType)
        assertEquals(WidgetSizePreset.SIZE_4X4, config.sizePreset)
    }

    @Test
    fun weatherUnitSymbolsAreAccurate() {
        assertEquals("°C", WeatherUnit.CELSIUS.symbol)
        assertEquals("°F", WeatherUnit.FAHRENHEIT.symbol)
    }

    @Test
    fun userPreferencesDefaultsFollowPrivacyAndSpec() {
        val prefs = UserPreferences()
        assertFalse(prefs.onboardingCompleted)
        assertFalse(prefs.useMaterialYou)
        assertFalse(prefs.reduceTransparency)
        assertTrue(prefs.activeWallpaperId.isNotBlank())
    }
}
