package com.widgetz.feature.wallpapers

import android.app.WallpaperManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RadialGradient
import android.graphics.Shader
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Handler
import android.os.Looper
import android.service.wallpaper.WallpaperService
import android.view.SurfaceHolder
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.widgetz.core.database.BundledSeedCatalog
import com.widgetz.core.database.WidgetzDatabase
import com.widgetz.core.datastore.Phase2PreferencesStore
import com.widgetz.core.datastore.UserPreferencesStore
import com.widgetz.core.model.WallpaperItem
import com.widgetz.core.restore.ProceduralWallpaperRenderer
import kotlinx.coroutines.flow.first
import kotlinx.serialization.json.Json
import java.util.Calendar
import java.util.concurrent.TimeUnit
import kotlin.math.sin

/**
 * FR-303: Smooth, battery-friendly procedural live/parallax wallpaper service.
 * Pauses frame loop and sensor updates immediately when hidden or screen off.
 */
class WidgetzLiveWallpaperService : WallpaperService() {
    override fun onCreateEngine(): Engine = AuroraParallaxEngine()

    private inner class AuroraParallaxEngine : Engine(), SensorEventListener {
        private val handler = Handler(Looper.getMainLooper())
        private var visible = false
        private var tiltX = 0f
        private var tiltY = 0f
        private var phase = 0f
        private var sensorManager: SensorManager? = null
        private val drawRunnable = object : Runnable {
            override fun run() {
                drawFrame()
                if (visible) {
                    phase += 0.015f
                    handler.postDelayed(this, 33L) // ~30 fps cap to conserve battery
                }
            }
        }

        override fun onVisibilityChanged(visible: Boolean) {
            this.visible = visible
            if (visible) {
                registerSensor()
                handler.post(drawRunnable)
            } else {
                unregisterSensor()
                handler.removeCallbacks(drawRunnable)
            }
        }

        override fun onSurfaceDestroyed(holder: SurfaceHolder) {
            visible = false
            unregisterSensor()
            handler.removeCallbacks(drawRunnable)
            super.onSurfaceDestroyed(holder)
        }

        override fun onSensorChanged(event: SensorEvent?) {
            if (event == null) return
            tiltX = (event.values.getOrNull(0) ?: 0f).coerceIn(-1f, 1f)
            tiltY = (event.values.getOrNull(1) ?: 0f).coerceIn(-1f, 1f)
        }

        override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit

        private fun registerSensor() {
            val sm = sensorManager ?: (getSystemService(Context.SENSOR_SERVICE) as? SensorManager).also { sensorManager = it }
            val sensor = sm?.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR) ?: sm?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
            if (sensor != null) sm?.registerListener(this, sensor, SensorManager.SENSOR_DELAY_UI)
        }

        private fun unregisterSensor() {
            sensorManager?.unregisterListener(this)
        }

        private fun drawFrame() {
            val holder = surfaceHolder
            var canvas: Canvas? = null
            try {
                canvas = holder.lockCanvas() ?: return
                val w = canvas.width.toFloat()
                val h = canvas.height.toFloat()
                val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    shader = LinearGradient(
                        0f, 0f, w, h,
                        intArrayOf(0xFF282068.toInt(), 0xFF17152F.toInt(), 0xFF0E5266.toInt()),
                        null, Shader.TileMode.CLAMP,
                    )
                }
                canvas.drawRect(0f, 0f, w, h, bgPaint)

                val cx1 = w * (0.28f + 0.08f * sin(phase) + tiltX * 0.06f)
                val cy1 = h * (0.26f + 0.05f * sin(phase * 0.7f) + tiltY * 0.05f)
                val orb1 = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    shader = RadialGradient(
                        cx1, cy1, w * 0.65f,
                        intArrayOf(0x885B4BE1.toInt(), 0x005B4BE1),
                        null, Shader.TileMode.CLAMP,
                    )
                }
                canvas.drawCircle(cx1, cy1, w * 0.65f, orb1)

                val cx2 = w * (0.76f + 0.07f * sin(phase * 0.8f + 1.5f) - tiltX * 0.06f)
                val cy2 = h * (0.74f + 0.05f * sin(phase * 0.6f + 2.0f) - tiltY * 0.05f)
                val orb2 = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    shader = RadialGradient(
                        cx2, cy2, w * 0.72f,
                        intArrayOf(0x8819B5C9.toInt(), 0x0019B5C9),
                        null, Shader.TileMode.CLAMP,
                    )
                }
                canvas.drawCircle(cx2, cy2, w * 0.72f, orb2)
            } catch (_: Exception) {
                // Ignore transient surface errors while transitioning
            } finally {
                if (canvas != null) {
                    runCatching { holder.unlockCanvasAndPost(canvas) }
                }
            }
        }
    }

    companion object {
        fun openLiveWallpaperPickerIntent(context: Context): Intent =
            Intent(WallpaperManager.ACTION_CHANGE_LIVE_WALLPAPER).apply {
                putExtra(
                    WallpaperManager.EXTRA_LIVE_WALLPAPER_COMPONENT,
                    ComponentName(context, WidgetzLiveWallpaperService::class.java),
                )
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
    }
}

/**
 * FR-304: Auto-changing wallpaper worker rotating bundled wallpapers by time of day.
 */
class AutoWallpaperWorker(
    appContext: Context,
    params: WorkerParameters,
) : CoroutineWorker(appContext, params) {
    override suspend fun doWork(): Result {
        val p2 = Phase2PreferencesStore(applicationContext).current()
        if (!p2.autoWallpaperEnabled) return Result.success()

        val db = WidgetzDatabase.getInstance(applicationContext)
        BundledSeedCatalog.seedIfNeeded(db)
        val rows = db.wallpaperDao().observeAll().first()
        if (rows.isEmpty()) return Result.success()

        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        val targetIndex = when {
            hour in 5..11 -> 0
            hour in 12..17 -> 1
            hour in 18..21 -> 2
            else -> 4
        } % rows.size
        val row = rows[targetIndex]
        val json = Json { ignoreUnknownKeys = true }
        val item = WallpaperItem(
            id = row.id,
            title = row.title,
            category = row.category,
            gradientColors = runCatching { json.decodeFromString<List<Long>>(row.gradientColorsJson) }.getOrDefault(listOf(0xFF2B216E, 0xFF17152F)),
            accentOrbColors = runCatching { json.decodeFromString<List<Long>>(row.orbColorsJson) }.getOrDefault(listOf(0xFF5B4BE1, 0xFF19B5C9)),
        )
        return runCatching {
            val bmp = ProceduralWallpaperRenderer.renderBitmap(item)
            WallpaperManager.getInstance(applicationContext).setBitmap(bmp, null, true, WallpaperManager.FLAG_SYSTEM)
            bmp.recycle()
            UserPreferencesStore(applicationContext).setActiveWallpaperId(item.id)
            Result.success()
        }.getOrElse { Result.retry() }
    }

    companion object {
        private const val WORK_NAME = "widgetz_auto_wallpaper"

        fun updateSchedule(context: Context, enabled: Boolean, intervalHours: Int) {
            val wm = WorkManager.getInstance(context)
            if (!enabled) {
                wm.cancelUniqueWork(WORK_NAME)
            } else {
                val request = PeriodicWorkRequestBuilder<AutoWallpaperWorker>(
                    intervalHours.coerceIn(1, 24).toLong(),
                    TimeUnit.HOURS,
                ).build()
                wm.enqueueUniquePeriodicWork(WORK_NAME, ExistingPeriodicWorkPolicy.UPDATE, request)
            }
        }
    }
}
