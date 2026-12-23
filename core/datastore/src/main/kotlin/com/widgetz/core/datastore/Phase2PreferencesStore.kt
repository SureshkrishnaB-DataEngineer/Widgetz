package com.widgetz.core.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.io.IOException

private val Context.phase2DataStore: DataStore<Preferences> by preferencesDataStore(name = "widgetz_phase2_prefs")

data class Phase2Preferences(
    val glassPresetKey: String = "balanced",
    val glassBlurStrength: Float = 0.6f,
    val glassTransparency: Float = 0.16f,
    val glassEdgeHighlight: Float = 0.30f,
    val glassRefraction: Float = 0.40f,
    val glassDepth: Float = 0.50f,
    val glassMotionShine: Boolean = true,
    val navBarEnabled: Boolean = false, // Strictly OFF by default (widgets.pdf Section 5)
    val navBarConsentAccepted: Boolean = false,
    val navBarStyleKey: String = "liquid_pill",
    val navBarHeightDp: Int = 22,
    val navBarWidthPct: Int = 42,
    val navBarTransparency: Float = 0.72f,
    val navBarAutoHideKeyboard: Boolean = true,
    val navBarAutoHideFullscreen: Boolean = true,
    val navBarSwipeUpAction: String = "home",
    val launcherGridCols: Int = 4,
    val launcherGridRows: Int = 6,
    val launcherLocked: Boolean = false,
    val launcherNotificationDots: Boolean = true,
    val launcherHiddenPackages: Set<String> = emptySet(),
    val autoWallpaperEnabled: Boolean = false,
    val autoWallpaperIntervalHours: Int = 6,
    val aiProxyBaseUrl: String = "",
)

class Phase2PreferencesStore(private val context: Context) {
    private object Keys {
        val GLASS_PRESET = stringPreferencesKey("glass_preset")
        val GLASS_BLUR = floatPreferencesKey("glass_blur")
        val GLASS_ALPHA = floatPreferencesKey("glass_alpha")
        val GLASS_EDGE = floatPreferencesKey("glass_edge")
        val GLASS_REFRACTION = floatPreferencesKey("glass_refraction")
        val GLASS_DEPTH = floatPreferencesKey("glass_depth")
        val GLASS_SHINE = booleanPreferencesKey("glass_shine")
        val NAVBAR_ENABLED = booleanPreferencesKey("navbar_enabled")
        val NAVBAR_CONSENT = booleanPreferencesKey("navbar_consent")
        val NAVBAR_STYLE = stringPreferencesKey("navbar_style")
        val NAVBAR_HEIGHT = intPreferencesKey("navbar_height")
        val NAVBAR_WIDTH = intPreferencesKey("navbar_width")
        val NAVBAR_ALPHA = floatPreferencesKey("navbar_alpha")
        val NAVBAR_HIDE_KB = booleanPreferencesKey("navbar_hide_kb")
        val NAVBAR_HIDE_FS = booleanPreferencesKey("navbar_hide_fs")
        val NAVBAR_SWIPE = stringPreferencesKey("navbar_swipe")
        val LAUNCHER_COLS = intPreferencesKey("launcher_cols")
        val LAUNCHER_ROWS = intPreferencesKey("launcher_rows")
        val LAUNCHER_LOCKED = booleanPreferencesKey("launcher_locked")
        val LAUNCHER_DOTS = booleanPreferencesKey("launcher_dots")
        val LAUNCHER_HIDDEN = stringPreferencesKey("launcher_hidden")
        val AUTO_WALL_ENABLED = booleanPreferencesKey("auto_wall_enabled")
        val AUTO_WALL_HOURS = intPreferencesKey("auto_wall_hours")
        val AI_PROXY_URL = stringPreferencesKey("ai_proxy_url")
    }

    val flow: Flow<Phase2Preferences> = context.phase2DataStore.data
        .catch { e -> if (e is IOException) emit(emptyPreferences()) else throw e }
        .map { p ->
            Phase2Preferences(
                glassPresetKey = p[Keys.GLASS_PRESET] ?: "balanced",
                glassBlurStrength = p[Keys.GLASS_BLUR] ?: 0.6f,
                glassTransparency = p[Keys.GLASS_ALPHA] ?: 0.16f,
                glassEdgeHighlight = p[Keys.GLASS_EDGE] ?: 0.30f,
                glassRefraction = p[Keys.GLASS_REFRACTION] ?: 0.40f,
                glassDepth = p[Keys.GLASS_DEPTH] ?: 0.50f,
                glassMotionShine = p[Keys.GLASS_SHINE] ?: true,
                navBarEnabled = p[Keys.NAVBAR_ENABLED] ?: false,
                navBarConsentAccepted = p[Keys.NAVBAR_CONSENT] ?: false,
                navBarStyleKey = p[Keys.NAVBAR_STYLE] ?: "liquid_pill",
                navBarHeightDp = p[Keys.NAVBAR_HEIGHT] ?: 22,
                navBarWidthPct = p[Keys.NAVBAR_WIDTH] ?: 42,
                navBarTransparency = p[Keys.NAVBAR_ALPHA] ?: 0.72f,
                navBarAutoHideKeyboard = p[Keys.NAVBAR_HIDE_KB] ?: true,
                navBarAutoHideFullscreen = p[Keys.NAVBAR_HIDE_FS] ?: true,
                navBarSwipeUpAction = p[Keys.NAVBAR_SWIPE] ?: "home",
                launcherGridCols = (p[Keys.LAUNCHER_COLS] ?: 4).coerceIn(4, 6),
                launcherGridRows = (p[Keys.LAUNCHER_ROWS] ?: 6).coerceIn(5, 8),
                launcherLocked = p[Keys.LAUNCHER_LOCKED] ?: false,
                launcherNotificationDots = p[Keys.LAUNCHER_DOTS] ?: true,
                launcherHiddenPackages = (p[Keys.LAUNCHER_HIDDEN] ?: "")
                    .split(',').map { it.trim() }.filter { it.isNotEmpty() }.toSet(),
                autoWallpaperEnabled = p[Keys.AUTO_WALL_ENABLED] ?: false,
                autoWallpaperIntervalHours = (p[Keys.AUTO_WALL_HOURS] ?: 6).coerceIn(1, 24),
                aiProxyBaseUrl = p[Keys.AI_PROXY_URL] ?: "",
            )
        }

    suspend fun current(): Phase2Preferences = flow.first()

    suspend fun updateGlass(
        presetKey: String,
        blur: Float,
        transparency: Float,
        edgeHighlight: Float,
        refraction: Float,
        depth: Float,
        motionShine: Boolean,
    ) {
        context.phase2DataStore.edit { p ->
            p[Keys.GLASS_PRESET] = presetKey
            p[Keys.GLASS_BLUR] = blur
            p[Keys.GLASS_ALPHA] = transparency
            p[Keys.GLASS_EDGE] = edgeHighlight
            p[Keys.GLASS_REFRACTION] = refraction
            p[Keys.GLASS_DEPTH] = depth
            p[Keys.GLASS_SHINE] = motionShine
        }
    }

    suspend fun setGlassPresetKey(presetKey: String) {
        val safeKey = presetKey.lowercase().takeIf { it in setOf("low", "balanced", "high") } ?: "balanced"
        context.phase2DataStore.edit { p ->
            p[Keys.GLASS_PRESET] = safeKey
        }
    }

    suspend fun setNavBarEnabled(enabled: Boolean) {
        context.phase2DataStore.edit { it[Keys.NAVBAR_ENABLED] = enabled }
    }

    suspend fun setNavBarConsent(accepted: Boolean) {
        context.phase2DataStore.edit { it[Keys.NAVBAR_CONSENT] = accepted }
    }

    suspend fun updateNavBarConfig(
        styleKey: String,
        heightDp: Int,
        widthPct: Int,
        transparency: Float,
        autoHideKeyboard: Boolean,
        autoHideFullscreen: Boolean,
        swipeUpAction: String,
    ) {
        context.phase2DataStore.edit { p ->
            p[Keys.NAVBAR_STYLE] = styleKey
            p[Keys.NAVBAR_HEIGHT] = heightDp.coerceIn(6, 56)
            p[Keys.NAVBAR_WIDTH] = widthPct.coerceIn(20, 100)
            p[Keys.NAVBAR_ALPHA] = transparency.coerceIn(0.2f, 1f)
            p[Keys.NAVBAR_HIDE_KB] = autoHideKeyboard
            p[Keys.NAVBAR_HIDE_FS] = autoHideFullscreen
            p[Keys.NAVBAR_SWIPE] = swipeUpAction
        }
    }

    suspend fun updateLauncherGrid(cols: Int, rows: Int) {
        context.phase2DataStore.edit { p ->
            p[Keys.LAUNCHER_COLS] = cols.coerceIn(4, 6)
            p[Keys.LAUNCHER_ROWS] = rows.coerceIn(5, 8)
        }
    }

    suspend fun setLauncherLocked(locked: Boolean) {
        context.phase2DataStore.edit { it[Keys.LAUNCHER_LOCKED] = locked }
    }

    suspend fun setLauncherDots(enabled: Boolean) {
        context.phase2DataStore.edit { it[Keys.LAUNCHER_DOTS] = enabled }
    }

    suspend fun setHiddenPackages(packages: Set<String>) {
        context.phase2DataStore.edit { it[Keys.LAUNCHER_HIDDEN] = packages.joinToString(",") }
    }

    suspend fun setAutoWallpaper(enabled: Boolean, intervalHours: Int) {
        context.phase2DataStore.edit { p ->
            p[Keys.AUTO_WALL_ENABLED] = enabled
            p[Keys.AUTO_WALL_HOURS] = intervalHours.coerceIn(1, 24)
        }
    }

    suspend fun setAiProxyBaseUrl(url: String) {
        context.phase2DataStore.edit { it[Keys.AI_PROXY_URL] = url.trim() }
    }
}
