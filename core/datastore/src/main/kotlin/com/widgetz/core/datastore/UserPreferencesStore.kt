package com.widgetz.core.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.widgetz.core.model.StarterStyle
import com.widgetz.core.model.ThemeMode
import com.widgetz.core.model.TimeFormatPreference
import com.widgetz.core.model.UserPreferences
import com.widgetz.core.model.WeatherUnit
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.io.IOException

private val Context.widgetzDataStore: DataStore<Preferences> by preferencesDataStore(name = "widgetz_prefs")

class UserPreferencesStore(private val context: Context) {

    private object Keys {
        val ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
        val STARTER_STYLE = stringPreferencesKey("starter_style")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val USE_MATERIAL_YOU = booleanPreferencesKey("use_material_you")
        val REDUCE_TRANSPARENCY = booleanPreferencesKey("reduce_transparency")
        val APP_LANGUAGE = stringPreferencesKey("app_language")
        val WEATHER_UNIT = stringPreferencesKey("weather_unit")
        val TIME_FORMAT = stringPreferencesKey("time_format")
        val ACTIVE_THEME_ID = stringPreferencesKey("active_theme_id")
        val ACTIVE_WALLPAPER_ID = stringPreferencesKey("active_wallpaper_id")
        val DEFAULT_WEATHER_CITY = stringPreferencesKey("default_weather_city")
    }

    val preferencesFlow: Flow<UserPreferences> = context.widgetzDataStore.data
        .catch { e -> if (e is IOException) emit(emptyPreferences()) else throw e }
        .map { p ->
            UserPreferences(
                onboardingCompleted = p[Keys.ONBOARDING_COMPLETED] ?: false,
                starterStyle = StarterStyle.fromKey(p[Keys.STARTER_STYLE] ?: StarterStyle.LIQUID_GLASS.key),
                themeMode = ThemeMode.fromKey(p[Keys.THEME_MODE] ?: ThemeMode.SYSTEM.key),
                useMaterialYou = p[Keys.USE_MATERIAL_YOU] ?: false,
                reduceTransparency = p[Keys.REDUCE_TRANSPARENCY] ?: false,
                appLanguage = p[Keys.APP_LANGUAGE] ?: "system",
                weatherUnit = WeatherUnit.fromKey(p[Keys.WEATHER_UNIT] ?: WeatherUnit.CELSIUS.key),
                timeFormat = TimeFormatPreference.fromKey(p[Keys.TIME_FORMAT] ?: TimeFormatPreference.SYSTEM.key),
                activeThemeId = p[Keys.ACTIVE_THEME_ID],
                activeWallpaperId = p[Keys.ACTIVE_WALLPAPER_ID] ?: "aurora_glass",
                defaultWeatherCity = p[Keys.DEFAULT_WEATHER_CITY] ?: "Bengaluru",
            )
        }

    suspend fun current(): UserPreferences = preferencesFlow.first()

    suspend fun setOnboardingCompleted(completed: Boolean, starterStyle: StarterStyle? = null) {
        context.widgetzDataStore.edit { p ->
            p[Keys.ONBOARDING_COMPLETED] = completed
            if (starterStyle != null) p[Keys.STARTER_STYLE] = starterStyle.key
        }
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.widgetzDataStore.edit { it[Keys.THEME_MODE] = mode.key }
    }

    suspend fun setUseMaterialYou(enabled: Boolean) {
        context.widgetzDataStore.edit { it[Keys.USE_MATERIAL_YOU] = enabled }
    }

    suspend fun setReduceTransparency(enabled: Boolean) {
        context.widgetzDataStore.edit { it[Keys.REDUCE_TRANSPARENCY] = enabled }
    }

    suspend fun setAppLanguage(languageCode: String) {
        context.widgetzDataStore.edit { it[Keys.APP_LANGUAGE] = languageCode }
    }

    suspend fun setWeatherUnit(unit: WeatherUnit) {
        context.widgetzDataStore.edit { it[Keys.WEATHER_UNIT] = unit.key }
    }

    suspend fun setTimeFormat(format: TimeFormatPreference) {
        context.widgetzDataStore.edit { it[Keys.TIME_FORMAT] = format.key }
    }

    suspend fun setActiveTheme(themeId: String?) {
        context.widgetzDataStore.edit {
            if (themeId == null) it.remove(Keys.ACTIVE_THEME_ID) else it[Keys.ACTIVE_THEME_ID] = themeId
        }
    }

    suspend fun setActiveWallpaperId(wallpaperId: String) {
        context.widgetzDataStore.edit { it[Keys.ACTIVE_WALLPAPER_ID] = wallpaperId }
    }

    suspend fun setDefaultWeatherCity(city: String) {
        context.widgetzDataStore.edit { it[Keys.DEFAULT_WEATHER_CITY] = city.trim().ifBlank { "Bengaluru" } }
    }
}
