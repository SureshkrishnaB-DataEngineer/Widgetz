package com.widgetz.core.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.io.IOException

private val Context.phase3DataStore: DataStore<Preferences> by preferencesDataStore(name = "widgetz_phase3_prefs")

data class Phase3Preferences(
    val statusPillEnabled: Boolean = false, // Strictly OFF by default
    val edgeLightingEnabled: Boolean = false, // Strictly OFF by default
    val edgeLightingStyleKey: String = "aurora",
    val chargingAnimEnabled: Boolean = false, // Strictly OFF by default
    val launcherTransitionKey: String = "slide", // slide, depth, scale, cube
    val launcherSmartFolders: Boolean = true,
    val aiQuotaDate: String = "",
    val aiQuotaUsedToday: Int = 0,
    val aiDailyLimit: Int = 5,
    val billingPreviewTier: String = "free", // free, monthly, yearly, lifetime (preview only until Play Billing live)
)

class Phase3PreferencesStore(private val context: Context) {
    private object Keys {
        val PILL_ENABLED = booleanPreferencesKey("status_pill_enabled")
        val EDGE_ENABLED = booleanPreferencesKey("edge_lighting_enabled")
        val EDGE_STYLE = stringPreferencesKey("edge_lighting_style")
        val CHARGING_ENABLED = booleanPreferencesKey("charging_anim_enabled")
        val LAUNCHER_TRANSITION = stringPreferencesKey("launcher_transition")
        val SMART_FOLDERS = booleanPreferencesKey("launcher_smart_folders")
        val AI_QUOTA_DATE = stringPreferencesKey("ai_quota_date")
        val AI_QUOTA_USED = intPreferencesKey("ai_quota_used")
        val BILLING_TIER = stringPreferencesKey("billing_preview_tier")
    }

    val flow: Flow<Phase3Preferences> = context.phase3DataStore.data
        .catch { e -> if (e is IOException) emit(emptyPreferences()) else throw e }
        .map { p ->
            Phase3Preferences(
                statusPillEnabled = p[Keys.PILL_ENABLED] ?: false,
                edgeLightingEnabled = p[Keys.EDGE_ENABLED] ?: false,
                edgeLightingStyleKey = p[Keys.EDGE_STYLE] ?: "aurora",
                chargingAnimEnabled = p[Keys.CHARGING_ENABLED] ?: false,
                launcherTransitionKey = p[Keys.LAUNCHER_TRANSITION] ?: "slide",
                launcherSmartFolders = p[Keys.SMART_FOLDERS] ?: true,
                aiQuotaDate = p[Keys.AI_QUOTA_DATE] ?: "",
                aiQuotaUsedToday = p[Keys.AI_QUOTA_USED] ?: 0,
                billingPreviewTier = p[Keys.BILLING_TIER] ?: "free",
            )
        }

    suspend fun current(): Phase3Preferences = flow.first()

    suspend fun setStatusPillEnabled(enabled: Boolean) {
        context.phase3DataStore.edit { it[Keys.PILL_ENABLED] = enabled }
    }

    suspend fun setEdgeLighting(enabled: Boolean, styleKey: String) {
        context.phase3DataStore.edit {
            it[Keys.EDGE_ENABLED] = enabled
            it[Keys.EDGE_STYLE] = styleKey
        }
    }

    suspend fun setChargingAnimEnabled(enabled: Boolean) {
        context.phase3DataStore.edit { it[Keys.CHARGING_ENABLED] = enabled }
    }

    suspend fun setLauncherTransition(key: String) {
        context.phase3DataStore.edit { it[Keys.LAUNCHER_TRANSITION] = key }
    }

    suspend fun setSmartFolders(enabled: Boolean) {
        context.phase3DataStore.edit { it[Keys.SMART_FOLDERS] = enabled }
    }

    suspend fun recordAiUsage(todayIso: String): Int {
        var used = 0
        context.phase3DataStore.edit { p ->
            val current = if (p[Keys.AI_QUOTA_DATE] == todayIso) p[Keys.AI_QUOTA_USED] ?: 0 else 0
            used = current + 1
            p[Keys.AI_QUOTA_DATE] = todayIso
            p[Keys.AI_QUOTA_USED] = used
        }
        return used
    }

    suspend fun setBillingPreviewTier(tier: String) {
        context.phase3DataStore.edit { it[Keys.BILLING_TIER] = tier }
    }
}
