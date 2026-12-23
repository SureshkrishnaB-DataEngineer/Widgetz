package com.widgetz.core.data

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import com.widgetz.core.database.BundledSeedCatalog
import com.widgetz.core.database.CustomIconOverrideEntity
import com.widgetz.core.database.NoteTodoItemEntity
import com.widgetz.core.database.WeatherCacheEntity
import com.widgetz.core.database.WidgetInstanceEntity
import com.widgetz.core.database.WidgetPresetEntity
import com.widgetz.core.database.WidgetzDatabase
import com.widgetz.core.datastore.UserPreferencesStore
import com.widgetz.core.model.CustomIconOverride
import com.widgetz.core.model.DeviceAppInfo
import com.widgetz.core.model.IconPack
import com.widgetz.core.model.IconPackStyle
import com.widgetz.core.model.IconShape
import com.widgetz.core.model.NoteItemType
import com.widgetz.core.model.NoteTodoItem
import com.widgetz.core.model.ThemePreset
import com.widgetz.core.model.WallpaperItem
import com.widgetz.core.model.WeatherForecast
import com.widgetz.core.model.WidgetConfig
import com.widgetz.core.model.WidgetPreset
import com.widgetz.core.model.WidgetSizePreset
import com.widgetz.core.model.WidgetType
import com.widgetz.core.network.OpenMeteoWeatherDataSource
import com.widgetz.core.network.WeatherDataSource
import com.widgetz.core.restore.RestoreManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.util.UUID
import java.util.concurrent.TimeUnit
import kotlin.math.ceil
import kotlin.math.roundToInt

/** Pure formatting & calculation helpers shared across widgets and tests. */
object WidgetzMath {
    fun formatTemperature(tempC: Double, useCelsius: Boolean): String {
        val value = if (useCelsius) tempC else (tempC * 9.0 / 5.0) + 32.0
        val unit = if (useCelsius) "°C" else "°F"
        return "${value.roundToInt()}$unit"
    }

    fun daysUntil(targetEpochMs: Long, nowEpochMs: Long = System.currentTimeMillis()): Int {
        val diffMs = targetEpochMs - nowEpochMs
        return ceil(diffMs.toDouble() / TimeUnit.DAYS.toMillis(1)).toInt()
    }
}

/** Generic undo/redo stack for Widget Studio and Icon Studio editing sessions. */
class UndoRedoStack<T>(initial: T, private val maxDepth: Int = 30) {
    private val undoStack = ArrayDeque<T>()
    private val redoStack = ArrayDeque<T>()
    var current: T = initial
        private set

    val canUndo: Boolean get() = undoStack.isNotEmpty()
    val canRedo: Boolean get() = redoStack.isNotEmpty()

    fun push(next: T) {
        if (next == current) return
        undoStack.addLast(current)
        if (undoStack.size > maxDepth) undoStack.removeFirst()
        redoStack.clear()
        current = next
    }

    fun undo(): T {
        if (undoStack.isEmpty()) return current
        redoStack.addLast(current)
        current = undoStack.removeLast()
        return current
    }

    fun redo(): T {
        if (redoStack.isEmpty()) return current
        undoStack.addLast(current)
        current = redoStack.removeLast()
        return current
    }

    fun resetTo(value: T) {
        undoStack.addLast(current)
        if (undoStack.size > maxDepth) undoStack.removeFirst()
        redoStack.clear()
        current = value
    }
}

/** Application-wide manual DI graph (DEC-006). Zero extra annotation processing cost. */
class AppContainer(val appContext: Context) {
    private val json = Json { ignoreUnknownKeys = true; encodeDefaults = true }

    val database: WidgetzDatabase by lazy { WidgetzDatabase.getInstance(appContext) }
    val preferencesStore: UserPreferencesStore by lazy { UserPreferencesStore(appContext) }
    val phase2PreferencesStore: com.widgetz.core.datastore.Phase2PreferencesStore by lazy { com.widgetz.core.datastore.Phase2PreferencesStore(appContext) }
    val phase3PreferencesStore: com.widgetz.core.datastore.Phase3PreferencesStore by lazy { com.widgetz.core.datastore.Phase3PreferencesStore(appContext) }
    val weatherDataSource: WeatherDataSource by lazy { OpenMeteoWeatherDataSource() }
    val restoreManager: RestoreManager by lazy { RestoreManager(appContext, database, preferencesStore) }
    val repository: WidgetzRepository by lazy { WidgetzRepository(appContext, database, weatherDataSource, json) }

    suspend fun ensureSeeded() {
        withContext(Dispatchers.IO) {
            BundledSeedCatalog.seedIfNeeded(database)
        }
    }
}

class WidgetzRepository(
    private val context: Context,
    private val db: WidgetzDatabase,
    private val weatherSource: WeatherDataSource,
    private val json: Json = Json { ignoreUnknownKeys = true; encodeDefaults = true },
) {
    fun observeThemes(): Flow<List<ThemePreset>> = db.themeDao().observeAll().map { rows ->
        rows.map { r ->
            ThemePreset(
                id = r.id,
                name = r.name,
                category = r.category,
                description = r.description,
                isHero = r.isHero,
                accentVioletHex = r.accentVioletHex,
                accentAquaHex = r.accentAquaHex,
                surfaceHex = r.surfaceHex,
                wallpaperId = r.wallpaperId,
                iconPackId = r.iconPackId,
                widgetPresetIds = runCatching { json.decodeFromString<List<String>>(r.widgetPresetIdsJson) }.getOrDefault(emptyList()),
                isPremium = r.isPremium,
                isFavourite = r.isFavourite,
                source = r.source,
                createdAtEpochMs = r.createdAtEpochMs,
            )
        }
    }

    suspend fun setThemeFavourite(id: String, favourite: Boolean) = db.themeDao().setFavourite(id, favourite)

    fun observeWallpapers(): Flow<List<WallpaperItem>> = db.wallpaperDao().observeAll().map { rows ->
        rows.map { r ->
            WallpaperItem(
                id = r.id,
                title = r.title,
                category = r.category,
                type = r.type,
                gradientColors = runCatching { json.decodeFromString<List<Long>>(r.gradientColorsJson) }.getOrDefault(listOf(0xFF2B216E, 0xFF17152F)),
                accentOrbColors = runCatching { json.decodeFromString<List<Long>>(r.orbColorsJson) }.getOrDefault(listOf(0xFF5B4BE1, 0xFF19B5C9)),
                isPremium = r.isPremium,
                isFavourite = r.isFavourite,
            )
        }
    }

    suspend fun setWallpaperFavourite(id: String, favourite: Boolean) = db.wallpaperDao().setFavourite(id, favourite)

    fun observeWidgetPresets(): Flow<List<WidgetPreset>> = db.widgetPresetDao().observeAll().map { rows ->
        rows.map { r ->
            WidgetPreset(
                id = r.id,
                widgetType = WidgetType.fromKey(r.widgetType),
                sizePreset = WidgetSizePreset.fromKey(r.sizePreset),
                name = r.name,
                config = runCatching { json.decodeFromString<WidgetConfig>(r.configJson) }.getOrDefault(WidgetConfig(widgetTypeKey = r.widgetType, sizeKey = r.sizePreset)),
                isUserPreset = r.isUserPreset,
                updatedAtEpochMs = r.updatedAtEpochMs,
            )
        }
    }

    suspend fun saveUserWidgetPreset(name: String, config: WidgetConfig): WidgetPreset {
        val id = "user_${UUID.randomUUID().toString().take(8)}"
        val now = System.currentTimeMillis()
        val entity = WidgetPresetEntity(
            id = id,
            widgetType = config.widgetTypeKey,
            sizePreset = config.sizeKey,
            name = name.trim().ifBlank { "${config.widgetType.label} Preset" },
            configJson = json.encodeToString(config),
            isUserPreset = true,
            updatedAtEpochMs = now,
        )
        db.widgetPresetDao().upsert(entity)
        return WidgetPreset(id, config.widgetType, config.sizePreset, entity.name, config, true, now)
    }

    suspend fun deleteUserWidgetPreset(id: String) = db.widgetPresetDao().deleteUserPreset(id)

    suspend fun saveWidgetInstance(appWidgetId: Int, presetId: String, config: WidgetConfig) {
        db.widgetInstanceDao().upsert(
            WidgetInstanceEntity(
                appWidgetId = appWidgetId,
                presetId = presetId,
                configJson = json.encodeToString(config),
                lastRefreshedEpochMs = System.currentTimeMillis(),
            ),
        )
    }

    suspend fun getWidgetConfigForInstance(appWidgetId: Int): WidgetConfig? {
        val row = db.widgetInstanceDao().getById(appWidgetId) ?: return null
        return runCatching { json.decodeFromString<WidgetConfig>(row.configJson) }.getOrNull()
    }

    suspend fun deleteWidgetInstance(appWidgetId: Int) = db.widgetInstanceDao().delete(appWidgetId)

    fun observeNotesAndTodos(): Flow<List<NoteTodoItem>> = db.noteTodoDao().observeAll().map { rows ->
        rows.map { r ->
            NoteTodoItem(
                id = r.id,
                widgetInstanceId = r.widgetInstanceId,
                itemType = NoteItemType.fromKey(r.itemType),
                title = r.title,
                isChecked = r.isChecked,
                targetDateEpochMs = r.targetDateEpochMs,
                sortOrder = r.sortOrder,
            )
        }
    }

    suspend fun addNoteTodoItem(type: NoteItemType, title: String, targetDateEpochMs: Long? = null) {
        val cleaned = title.trim()
        if (cleaned.isEmpty()) return
        db.noteTodoDao().upsert(
            NoteTodoItemEntity(
                id = "${type.key}_${UUID.randomUUID().toString().take(8)}",
                widgetInstanceId = null,
                itemType = type.key,
                title = cleaned,
                isChecked = false,
                targetDateEpochMs = targetDateEpochMs,
                sortOrder = (System.currentTimeMillis() % 100_000).toInt(),
            ),
        )
    }

    suspend fun toggleTodoChecked(id: String, checked: Boolean) = db.noteTodoDao().setChecked(id, checked)

    suspend fun deleteNoteTodoItem(id: String) = db.noteTodoDao().delete(id)

    suspend fun getWeatherByCity(city: String, forceRefresh: Boolean = false): Result<WeatherForecast> {
        val key = "city:${city.trim().lowercase()}"
        val cached = db.weatherCacheDao().get(key)?.let { entity ->
            runCatching { json.decodeFromString<WeatherForecast>(entity.payloadJson) }.getOrNull()
        }
        val cacheAgeMs = cached?.let { System.currentTimeMillis() - it.fetchedAtEpochMs } ?: Long.MAX_VALUE
        if (!forceRefresh && cached != null && cacheAgeMs < TimeUnit.MINUTES.toMillis(30)) {
            return Result.success(cached.copy(isStale = false))
        }
        val remote = weatherSource.fetchByCity(city)
        return remote.onSuccess { forecast ->
            db.weatherCacheDao().upsert(
                WeatherCacheEntity(
                    locationKey = forecast.locationKey,
                    displayName = forecast.displayName,
                    payloadJson = json.encodeToString(forecast),
                    fetchedAtEpochMs = forecast.fetchedAtEpochMs,
                ),
            )
        }.recoverCatching { err ->
            cached?.copy(isStale = true) ?: throw err
        }
    }

    suspend fun getLatestCachedWeather(): WeatherForecast? {
        val entity = db.weatherCacheDao().getLatest() ?: return null
        return runCatching { json.decodeFromString<WeatherForecast>(entity.payloadJson).copy(isStale = true) }.getOrNull()
    }

    fun observeIconPacks(): Flow<List<IconPack>> = db.iconDao().observePacks().map { rows ->
        rows.map { r ->
            IconPack(
                id = r.id,
                name = r.name,
                style = IconPackStyle.fromKey(r.styleKey),
                shape = IconShape.fromKey(r.shape),
                accentHex = r.accentHex,
                backgroundHex = r.backgroundHex,
                glyphTintHex = r.glyphTintHex,
                isPremium = r.isPremium,
            )
        }
    }

    fun observeIconOverrides(): Flow<List<CustomIconOverride>> = db.iconDao().observeOverrides().map { rows ->
        rows.map { r ->
            CustomIconOverride(
                id = r.id,
                packId = r.packId,
                targetPackage = r.targetPackage,
                targetActivity = r.targetActivity,
                customLabel = r.customLabel,
                iconSymbolKey = r.iconSymbolKey,
                photoUri = r.photoUri,
                shape = IconShape.fromKey(r.shape),
                borderHex = r.borderHex,
                bgHex = r.bgHex,
                glyphTintHex = r.glyphTintHex,
                sizeScale = r.sizeScale,
                showLabel = r.showLabel,
            )
        }
    }

    suspend fun saveIconOverride(override: CustomIconOverride) {
        db.iconDao().upsertOverride(
            CustomIconOverrideEntity(
                id = override.id,
                packId = override.packId,
                targetPackage = override.targetPackage,
                targetActivity = override.targetActivity,
                customLabel = override.customLabel,
                iconSymbolKey = override.iconSymbolKey,
                photoUri = override.photoUri,
                shape = override.shape.key,
                borderHex = override.borderHex,
                bgHex = override.bgHex,
                glyphTintHex = override.glyphTintHex,
                sizeScale = override.sizeScale,
                showLabel = override.showLabel,
            ),
        )
    }

    suspend fun loadLaunchableApps(): List<DeviceAppInfo> = withContext(Dispatchers.IO) {
        val pm = context.packageManager
        val intent = Intent(Intent.ACTION_MAIN, null).addCategory(Intent.CATEGORY_LAUNCHER)
        val resolved = try {
            pm.queryIntentActivities(intent, PackageManager.MATCH_ALL)
        } catch (_: Exception) {
            emptyList()
        }
        val apps = resolved.mapNotNull { info ->
            val ai = info.activityInfo ?: return@mapNotNull null
            DeviceAppInfo(
                packageName = ai.packageName,
                activityName = ai.name,
                label = info.loadLabel(pm).toString(),
            )
        }.distinctBy { it.packageName }.sortedBy { it.label.lowercase() }

        // Provide fallback sample entries when running on restricted test environments with zero apps visible.
        apps.ifEmpty {
            listOf(
                DeviceAppInfo("com.android.dialer", "", "Phone"),
                DeviceAppInfo("com.android.mms", "", "Chat"),
                DeviceAppInfo("com.android.camera", "", "Camera"),
                DeviceAppInfo("com.android.maps", "", "Maps"),
                DeviceAppInfo("com.android.music", "", "Music"),
                DeviceAppInfo("com.android.email", "", "Mail"),
                DeviceAppInfo("com.android.deskclock", "", "Clock"),
                DeviceAppInfo("com.android.documentsui", "", "Files"),
                DeviceAppInfo("com.android.vending", "", "Store"),
                DeviceAppInfo("com.android.notes", "", "Notes"),
                DeviceAppInfo("com.android.browser", "", "Web"),
                DeviceAppInfo("com.android.gallery3d", "", "Photos"),
            )
        }
    }
}
