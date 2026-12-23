package com.widgetz.core.data

import com.widgetz.core.database.WidgetPresetEntity
import com.widgetz.core.database.WidgetzDatabase
import com.widgetz.core.datastore.Phase2PreferencesStore
import com.widgetz.core.datastore.Phase3PreferencesStore
import com.widgetz.core.datastore.UserPreferencesStore
import com.widgetz.core.model.ThemeMode
import com.widgetz.core.model.WeatherUnit
import kotlinx.coroutines.flow.first
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

@Serializable
data class WidgetzBackupPayload(
    val schemaVersion: Int = CURRENT_SCHEMA_VERSION,
    val exportedAtEpochMs: Long = 0L,
    val themeModeKey: String = "system",
    val reduceTransparency: Boolean = false,
    val useMaterialYou: Boolean = false,
    val weatherUnitKey: String = "C",
    val defaultWeatherCity: String = "Bengaluru",
    val activeWallpaperId: String = "aurora_glass",
    val glassPresetKey: String = "balanced",
    val launcherGridCols: Int = 4,
    val launcherGridRows: Int = 6,
    val launcherTransitionKey: String = "slide",
    val launcherSmartFolders: Boolean = true,
    val savedWidgetPresets: List<BackupWidgetPreset> = emptyList(),
) {
    companion object {
        const val CURRENT_SCHEMA_VERSION = 2
        val SUPPORTED_VERSIONS = 1..CURRENT_SCHEMA_VERSION
    }
}

@Serializable
data class BackupWidgetPreset(
    val id: String,
    val widgetType: String,
    val sizePreset: String,
    val name: String,
    val configJson: String,
)

/** Pure JSON codec for backup validation and round-trip unit tests. */
object BackupPayloadCodec {
    private val json = Json { prettyPrint = true; ignoreUnknownKeys = true; encodeDefaults = true }

    fun encode(payload: WidgetzBackupPayload): String = json.encodeToString(payload)

    fun decode(rawJson: String): Result<WidgetzBackupPayload> = runCatching {
        val payload = json.decodeFromString<WidgetzBackupPayload>(rawJson)
        require(payload.schemaVersion in WidgetzBackupPayload.SUPPORTED_VERSIONS) {
            "Unsupported backup version ${payload.schemaVersion}."
        }
        payload.copy(
            launcherGridCols = payload.launcherGridCols.coerceIn(4, 6),
            launcherGridRows = payload.launcherGridRows.coerceIn(5, 8),
            launcherTransitionKey = payload.launcherTransitionKey.lowercase()
                .takeIf { it in setOf("slide", "depth", "scale") } ?: "slide",
            glassPresetKey = payload.glassPresetKey.lowercase()
                .takeIf { it in setOf("low", "balanced", "high") } ?: "balanced",
        )
    }
}

/**
 * FR-702: Zero-cost offline Export / Import setup backups (via Android Storage Access Framework).
 * Also defines the CloudBackupRepository contract for future optional Firebase Auth/Firestore integration.
 */
interface CloudBackupRepository {
    val isConfigured: Boolean
    suspend fun uploadBackup(payloadJson: String): Result<String>
    suspend fun fetchLatestBackup(): Result<String?>
    suspend fun deleteAccountAndBackups(): Result<Unit>
}

class UnconfiguredCloudBackupRepository : CloudBackupRepository {
    override val isConfigured: Boolean = false
    override suspend fun uploadBackup(payloadJson: String): Result<String> =
        Result.failure(IllegalStateException("Cloud backup is optional and requires a Firebase project configuration."))
    override suspend fun fetchLatestBackup(): Result<String?> = Result.success(null)
    override suspend fun deleteAccountAndBackups(): Result<Unit> = Result.success(Unit)
}

class LocalBackupManager(
    private val db: WidgetzDatabase,
    private val prefsStore: UserPreferencesStore,
    private val phase2Store: Phase2PreferencesStore,
    private val phase3Store: Phase3PreferencesStore? = null,
) {
    suspend fun exportJson(): String {
        val p1 = prefsStore.current()
        val p2 = phase2Store.current()
        val p3 = phase3Store?.current()
        val presets = db.widgetPresetDao().observeAll().first().filter { it.isUserPreset }.map {
            BackupWidgetPreset(it.id, it.widgetType, it.sizePreset, it.name, it.configJson)
        }
        val payload = WidgetzBackupPayload(
            schemaVersion = WidgetzBackupPayload.CURRENT_SCHEMA_VERSION,
            exportedAtEpochMs = System.currentTimeMillis(),
            themeModeKey = p1.themeMode.key,
            reduceTransparency = p1.reduceTransparency,
            useMaterialYou = p1.useMaterialYou,
            weatherUnitKey = p1.weatherUnit.key,
            defaultWeatherCity = p1.defaultWeatherCity,
            activeWallpaperId = p1.activeWallpaperId,
            glassPresetKey = p2.glassPresetKey,
            launcherGridCols = p2.launcherGridCols,
            launcherGridRows = p2.launcherGridRows,
            launcherTransitionKey = p3?.launcherTransitionKey ?: "slide",
            launcherSmartFolders = p3?.launcherSmartFolders ?: true,
            savedWidgetPresets = presets,
        )
        return BackupPayloadCodec.encode(payload)
    }

    suspend fun importJson(rawJson: String): Result<Int> = runCatching {
        val payload = BackupPayloadCodec.decode(rawJson).getOrThrow()
        prefsStore.setThemeMode(ThemeMode.fromKey(payload.themeModeKey))
        prefsStore.setReduceTransparency(payload.reduceTransparency)
        prefsStore.setUseMaterialYou(payload.useMaterialYou)
        prefsStore.setWeatherUnit(WeatherUnit.fromKey(payload.weatherUnitKey))
        prefsStore.setDefaultWeatherCity(payload.defaultWeatherCity)
        prefsStore.setActiveWallpaperId(payload.activeWallpaperId)
        phase2Store.setGlassPresetKey(payload.glassPresetKey)
        phase2Store.updateLauncherGrid(payload.launcherGridCols, payload.launcherGridRows)
        phase3Store?.let { store ->
            store.setLauncherTransition(payload.launcherTransitionKey)
            store.setSmartFolders(payload.launcherSmartFolders)
        }
        payload.savedWidgetPresets.forEach { p ->
            db.widgetPresetDao().upsert(
                WidgetPresetEntity(
                    id = p.id,
                    widgetType = p.widgetType,
                    sizePreset = p.sizePreset,
                    name = p.name,
                    configJson = p.configJson,
                    isUserPreset = true,
                    updatedAtEpochMs = System.currentTimeMillis(),
                ),
            )
        }
        payload.savedWidgetPresets.size
    }
}
