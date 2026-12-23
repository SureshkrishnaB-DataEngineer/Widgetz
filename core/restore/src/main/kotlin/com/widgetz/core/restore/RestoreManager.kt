package com.widgetz.core.restore

import android.app.WallpaperManager
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RadialGradient
import android.graphics.Shader
import com.widgetz.core.database.RestoreSnapshotEntity
import com.widgetz.core.database.WidgetzDatabase
import com.widgetz.core.datastore.UserPreferencesStore
import com.widgetz.core.model.RestoreSnapshot
import com.widgetz.core.model.ThemeMode
import com.widgetz.core.model.WallpaperItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.File
import java.io.FileOutputStream
import java.util.UUID

enum class WallpaperTarget(val label: String) {
    HOME("Home screen"),
    LOCK("Lock screen"),
    BOTH("Home & Lock"),
}

@Serializable
private data class SettingsSnapshotPayload(
    val themeModeKey: String = "system",
    val reduceTransparency: Boolean = false,
    val useMaterialYou: Boolean = false,
    val activeWallpaperId: String = "aurora_glass",
)

data class RestoreResult(
    val restoredSnapshotLabel: String,
    val wallpaperRestored: Boolean,
    val note: String,
)

/** Procedural high-resolution original wallpaper renderer (zero-cost, offline-ready). */
object ProceduralWallpaperRenderer {
    fun renderBitmap(item: WallpaperItem, width: Int = 1080, height: Int = 2400): Bitmap {
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val gradColors = if (item.gradientColors.size >= 2) {
            item.gradientColors.map { it.toInt() }.toIntArray()
        } else {
            intArrayOf(0xFF2B216E.toInt(), 0xFF17152F.toInt(), 0xFF0E6E82.toInt())
        }
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                0f, 0f, width.toFloat(), height.toFloat(),
                gradColors, null, Shader.TileMode.CLAMP,
            )
        }
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), paint)

        val orb1Color = (item.accentOrbColors.getOrNull(0) ?: 0xFF5B4BE1).toInt()
        val orb2Color = (item.accentOrbColors.getOrNull(1) ?: 0xFF19B5C9).toInt()

        val orb1 = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = RadialGradient(
                width * 0.22f, height * 0.24f, width * 0.72f,
                intArrayOf(withAlpha(orb1Color, 150), withAlpha(orb1Color, 0)),
                null, Shader.TileMode.CLAMP,
            )
        }
        canvas.drawCircle(width * 0.22f, height * 0.24f, width * 0.72f, orb1)

        val orb2 = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = RadialGradient(
                width * 0.82f, height * 0.76f, width * 0.82f,
                intArrayOf(withAlpha(orb2Color, 140), withAlpha(orb2Color, 0)),
                null, Shader.TileMode.CLAMP,
            )
        }
        canvas.drawCircle(width * 0.82f, height * 0.76f, width * 0.82f, orb2)

        // Subtle glass arc ribbons for depth
        val ribbonPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 3f
            color = 0x26FFFFFF
        }
        canvas.drawCircle(width * 0.5f, height * 0.52f, width * 0.65f, ribbonPaint)
        canvas.drawCircle(width * 0.5f, height * 0.52f, width * 0.90f, ribbonPaint)
        return bitmap
    }

    private fun withAlpha(color: Int, alpha: Int): Int = (color and 0x00FFFFFF) or ((alpha and 0xFF) shl 24)
}

/** Handles reversible wallpaper/settings snapshots and one-tap "Restore my original look". */
class RestoreManager(
    private val context: Context,
    private val database: WidgetzDatabase,
    private val prefsStore: UserPreferencesStore,
) {
    private val json = Json { ignoreUnknownKeys = true; encodeDefaults = true }

    fun observeSnapshots(): Flow<List<RestoreSnapshot>> =
        database.restoreSnapshotDao().observeAll().map { rows ->
            rows.map { row ->
                val settings = runCatching { json.decodeFromString<SettingsSnapshotPayload>(row.previousSettingsJson) }
                    .getOrDefault(SettingsSnapshotPayload())
                val components = runCatching { json.decodeFromString<List<String>>(row.appliedComponentsJson) }
                    .getOrDefault(emptyList())
                RestoreSnapshot(
                    id = row.id,
                    createdAtEpochMs = row.createdAtEpochMs,
                    label = row.label,
                    previousThemeId = row.previousThemeId,
                    previousWallpaperPath = row.previousWallpaperPath,
                    previousThemeModeKey = settings.themeModeKey,
                    previousReduceTransparency = settings.reduceTransparency,
                    previousUseMaterialYou = settings.useMaterialYou,
                    previousActiveWallpaperId = settings.activeWallpaperId,
                    appliedComponents = components,
                )
            }
        }

    suspend fun captureSnapshot(label: String, appliedComponents: List<String>): RestoreSnapshot = withContext(Dispatchers.IO) {
        val currentPrefs = prefsStore.current()
        val id = UUID.randomUUID().toString()
        val backupPath = tryBackupCurrentHomeWallpaper(id)
        val settingsPayload = SettingsSnapshotPayload(
            themeModeKey = currentPrefs.themeMode.key,
            reduceTransparency = currentPrefs.reduceTransparency,
            useMaterialYou = currentPrefs.useMaterialYou,
            activeWallpaperId = currentPrefs.activeWallpaperId,
        )
        val entity = RestoreSnapshotEntity(
            id = id,
            createdAtEpochMs = System.currentTimeMillis(),
            label = label,
            previousThemeId = currentPrefs.activeThemeId,
            previousWallpaperPath = backupPath,
            previousSettingsJson = json.encodeToString(settingsPayload),
            appliedComponentsJson = json.encodeToString(appliedComponents),
        )
        database.restoreSnapshotDao().upsert(entity)
        RestoreSnapshot(
            id = id,
            createdAtEpochMs = entity.createdAtEpochMs,
            label = label,
            previousThemeId = entity.previousThemeId,
            previousWallpaperPath = backupPath,
            previousThemeModeKey = settingsPayload.themeModeKey,
            previousReduceTransparency = settingsPayload.reduceTransparency,
            previousUseMaterialYou = settingsPayload.useMaterialYou,
            previousActiveWallpaperId = settingsPayload.activeWallpaperId,
            appliedComponents = appliedComponents,
        )
    }

    suspend fun restoreLatest(): Result<RestoreResult> = withContext(Dispatchers.IO) {
        runCatching {
            val latest = database.restoreSnapshotDao().getLatest()
            if (latest == null) {
                prefsStore.setActiveTheme(null)
                prefsStore.setThemeMode(ThemeMode.SYSTEM)
                prefsStore.setReduceTransparency(false)
                prefsStore.setUseMaterialYou(false)
                prefsStore.setActiveWallpaperId("aurora_glass")
                return@runCatching RestoreResult(
                    restoredSnapshotLabel = "Default appearance",
                    wallpaperRestored = false,
                    note = "App appearance reset to defaults. Remove any pinned home-screen widgets or shortcuts manually from your launcher if desired.",
                )
            }

            val settings = runCatching { json.decodeFromString<SettingsSnapshotPayload>(latest.previousSettingsJson) }
                .getOrDefault(SettingsSnapshotPayload())
            prefsStore.setActiveTheme(latest.previousThemeId)
            prefsStore.setThemeMode(ThemeMode.fromKey(settings.themeModeKey))
            prefsStore.setReduceTransparency(settings.reduceTransparency)
            prefsStore.setUseMaterialYou(settings.useMaterialYou)
            prefsStore.setActiveWallpaperId(settings.activeWallpaperId)

            var wallpaperRestored = false
            val path = latest.previousWallpaperPath
            if (!path.isNullOrBlank()) {
                val file = File(path)
                if (file.exists()) {
                    val bmp = BitmapFactory.decodeFile(file.absolutePath)
                    if (bmp != null) {
                        runCatching {
                            WallpaperManager.getInstance(context).setBitmap(bmp, null, true, WallpaperManager.FLAG_SYSTEM)
                            wallpaperRestored = true
                        }
                        bmp.recycle()
                    }
                }
            }

            RestoreResult(
                restoredSnapshotLabel = latest.label,
                wallpaperRestored = wallpaperRestored,
                note = if (wallpaperRestored) {
                    "App settings and previous home wallpaper restored. Android protects lock-screen wallpaper and third-party launcher widgets/shortcuts — remove those directly from your home screen if needed."
                } else {
                    "App settings restored. Your previous system wallpaper could not be read on this Android version; you can re-apply any wallpaper in Walls or system settings."
                },
            )
        }
    }

    suspend fun applyBitmapWallpaper(bitmap: Bitmap, target: WallpaperTarget): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val wm = WallpaperManager.getInstance(context)
            when (target) {
                WallpaperTarget.HOME -> wm.setBitmap(bitmap, null, true, WallpaperManager.FLAG_SYSTEM)
                WallpaperTarget.LOCK -> wm.setBitmap(bitmap, null, true, WallpaperManager.FLAG_LOCK)
                WallpaperTarget.BOTH -> {
                    wm.setBitmap(bitmap, null, true, WallpaperManager.FLAG_SYSTEM)
                    wm.setBitmap(bitmap, null, true, WallpaperManager.FLAG_LOCK)
                }
            }
            Unit
        }
    }

    private fun tryBackupCurrentHomeWallpaper(snapshotId: String): String? {
        return try {
            val wm = WallpaperManager.getInstance(context)
            val drawable = wm.drawable ?: return null
            val width = drawable.intrinsicWidth.coerceIn(1, 1080)
            val height = drawable.intrinsicHeight.coerceIn(1, 2400)
            val bmp = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(bmp)
            drawable.setBounds(0, 0, canvas.width, canvas.height)
            drawable.draw(canvas)
            val dir = File(context.filesDir, "restore_snapshots").apply { mkdirs() }
            val outFile = File(dir, "wall_$snapshotId.jpg")
            FileOutputStream(outFile).use { stream ->
                bmp.compress(Bitmap.CompressFormat.JPEG, 85, stream)
            }
            bmp.recycle()
            outFile.absolutePath
        } catch (_: SecurityException) {
            // Android 13+ may block reading system wallpaper without special permission.
            null
        } catch (_: Exception) {
            null
        }
    }
}
