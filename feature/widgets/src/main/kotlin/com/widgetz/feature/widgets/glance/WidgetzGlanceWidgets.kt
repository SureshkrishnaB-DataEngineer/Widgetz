package com.widgetz.feature.widgets.glance

import android.Manifest
import android.appwidget.AppWidgetManager
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.BatteryManager
import android.os.Environment
import android.os.StatFs
import android.provider.CalendarContract
import android.widget.RemoteViews
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.appwidget.AndroidRemoteViews
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.appwidget.updateAll
import androidx.glance.action.ActionParameters
import androidx.glance.action.clickable
import androidx.glance.appwidget.action.ActionCallback
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.widgetz.core.data.WidgetzMath
import com.widgetz.core.database.BundledSeedCatalog
import com.widgetz.core.database.WidgetzDatabase
import com.widgetz.core.datastore.UserPreferencesStore
import com.widgetz.core.model.NoteItemType
import com.widgetz.core.network.OpenMeteoWeatherDataSource
import com.widgetz.feature.widgets.R
import kotlinx.coroutines.flow.first
import kotlinx.serialization.json.Json
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit

private val DefaultGlassBg = Color(0xCC231E4F)
private val DefaultTextWhite = Color(0xFFFFFFFF)
private val DefaultTextMuted = Color(0xFFD8D5F2)
private val AccentAqua = Color(0xFF19B5C9)

class RefreshWidgetsAction : ActionCallback {
    override suspend fun onAction(context: Context, glanceId: GlanceId, parameters: ActionParameters) {
        WidgetRefreshScheduler.updateAllWidgets(context)
    }
}

object WidgetRefreshScheduler {
    private const val WORK_NAME = "widgetz_periodic_refresh"

    fun schedule(context: Context) {
        val request = PeriodicWorkRequestBuilder<WidgetRefreshWorker>(30, TimeUnit.MINUTES)
            .build()
        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            WORK_NAME,
            ExistingPeriodicWorkPolicy.KEEP,
            request,
        )
    }

    suspend fun updateAllWidgets(context: Context) {
        runCatching { ClockGlanceWidget().updateAll(context) }
        runCatching { CalendarGlanceWidget().updateAll(context) }
        runCatching { WeatherGlanceWidget().updateAll(context) }
        runCatching { BatteryGlanceWidget().updateAll(context) }
        runCatching { PhotosGlanceWidget().updateAll(context) }
        runCatching { NotesGlanceWidget().updateAll(context) }
        runCatching { QuickControlsGlanceWidget().updateAll(context) }
        runCatching { MusicGlanceWidget().updateAll(context) }
        runCatching { HabitsGlanceWidget().updateAll(context) }
        runCatching { SearchContactsGlanceWidget().updateAll(context) }
    }
}

class WidgetRefreshWorker(
    appContext: Context,
    params: WorkerParameters,
) : CoroutineWorker(appContext, params) {
    override suspend fun doWork(): Result {
        return try {
            val db = WidgetzDatabase.getInstance(applicationContext)
            BundledSeedCatalog.seedIfNeeded(db)
            val prefs = UserPreferencesStore(applicationContext).current()
            // Best-effort weather cache refresh without failing other widgets offline
            OpenMeteoWeatherDataSource().fetchByCity(prefs.defaultWeatherCity).onSuccess { forecast ->
                db.weatherCacheDao().upsert(
                    com.widgetz.core.database.WeatherCacheEntity(
                        locationKey = forecast.locationKey,
                        displayName = forecast.displayName,
                        payloadJson = Json { encodeDefaults = true }.encodeToString(
                            com.widgetz.core.model.WeatherForecast.serializer(),
                            forecast,
                        ),
                        fetchedAtEpochMs = forecast.fetchedAtEpochMs,
                    ),
                )
            }
            WidgetRefreshScheduler.updateAllWidgets(applicationContext)
            Result.success()
        } catch (_: Exception) {
            Result.retry()
        }
    }
}

// 1. Clock / World Clock Widget (uses native Android TextClock so time updates with zero polling!)
class ClockGlanceWidget : GlanceAppWidget() {
    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val dateText = SimpleDateFormat("EEE, d MMM", Locale.getDefault()).format(Date())
        provideContent {
            Box(
                modifier = GlanceModifier
                    .fillMaxSize()
                    .background(DefaultGlassBg)
                    .cornerRadius(24.dp)
                    .padding(16.dp)
                    .clickable(actionRunCallback<RefreshWidgetsAction>()),
                contentAlignment = Alignment.Center,
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    val remoteViews = RemoteViews(context.packageName, R.layout.widget_system_clock)
                    AndroidRemoteViews(remoteViews = remoteViews, modifier = GlanceModifier.fillMaxWidth())
                    Spacer(GlanceModifier.height(4.dp))
                    Text(
                        text = dateText,
                        style = TextStyle(color = ColorProvider(DefaultTextMuted), fontSize = 14.sp),
                    )
                }
            }
        }
    }
}

class ClockWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = ClockGlanceWidget()
}

// 2. Date / Calendar Widget (degrades cleanly to date-only mode if READ_CALENDAR denied)
class CalendarGlanceWidget : GlanceAppWidget() {
    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val dayName = SimpleDateFormat("EEEE", Locale.getDefault()).format(Date())
        val dayNum = SimpleDateFormat("d MMM yyyy", Locale.getDefault()).format(Date())
        val nextEvent = readNextCalendarEvent(context)

        provideContent {
            Column(
                modifier = GlanceModifier
                    .fillMaxSize()
                    .background(DefaultGlassBg)
                    .cornerRadius(24.dp)
                    .padding(16.dp)
                    .clickable(actionRunCallback<RefreshWidgetsAction>()),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = dayName.uppercase(Locale.getDefault()),
                    style = TextStyle(color = ColorProvider(AccentAqua), fontSize = 12.sp, fontWeight = FontWeight.Bold),
                )
                Text(
                    text = dayNum,
                    style = TextStyle(color = ColorProvider(DefaultTextWhite), fontSize = 22.sp, fontWeight = FontWeight.Bold),
                )
                Spacer(GlanceModifier.height(8.dp))
                Text(
                    text = nextEvent ?: "No upcoming event (or grant Calendar in app)",
                    style = TextStyle(color = ColorProvider(DefaultTextMuted), fontSize = 12.sp),
                    maxLines = 2,
                )
            }
        }
    }

    private fun readNextCalendarEvent(context: Context): String? {
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.READ_CALENDAR) != PackageManager.PERMISSION_GRANTED) {
            return null
        }
        return try {
            val now = System.currentTimeMillis()
            val projection = arrayOf(CalendarContract.Events.TITLE, CalendarContract.Events.DTSTART)
            val selection = "${CalendarContract.Events.DTSTART} >= ?"
            context.contentResolver.query(
                CalendarContract.Events.CONTENT_URI,
                projection,
                selection,
                arrayOf(now.toString()),
                "${CalendarContract.Events.DTSTART} ASC",
            )?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val title = cursor.getString(0) ?: "Event"
                    val time = SimpleDateFormat("EEE HH:mm", Locale.getDefault()).format(Date(cursor.getLong(1)))
                    "$title • $time"
                } else null
            }
        } catch (_: Exception) {
            null
        }
    }
}

class CalendarWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = CalendarGlanceWidget()
}

// 3. Weather Widget (reads offline Room cache populated via Open-Meteo)
class WeatherGlanceWidget : GlanceAppWidget() {
    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val db = WidgetzDatabase.getInstance(context)
        val prefs = UserPreferencesStore(context).current()
        val cached = db.weatherCacheDao().getLatest()?.let { entity ->
            runCatching {
                Json { ignoreUnknownKeys = true }.decodeFromString(
                    com.widgetz.core.model.WeatherForecast.serializer(),
                    entity.payloadJson,
                )
            }.getOrNull()
        }
        val useCelsius = prefs.weatherUnit == com.widgetz.core.model.WeatherUnit.CELSIUS

        provideContent {
            Column(
                modifier = GlanceModifier
                    .fillMaxSize()
                    .background(DefaultGlassBg)
                    .cornerRadius(24.dp)
                    .padding(16.dp)
                    .clickable(actionRunCallback<RefreshWidgetsAction>()),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = cached?.displayName ?: prefs.defaultWeatherCity,
                    style = TextStyle(color = ColorProvider(AccentAqua), fontSize = 12.sp, fontWeight = FontWeight.Bold),
                )
                Spacer(GlanceModifier.height(4.dp))
                Text(
                    text = if (cached != null) WidgetzMath.formatTemperature(cached.currentTempC, useCelsius) else "--°",
                    style = TextStyle(color = ColorProvider(DefaultTextWhite), fontSize = 28.sp, fontWeight = FontWeight.Bold),
                )
                Text(
                    text = cached?.conditionLabel ?: "Tap to refresh weather",
                    style = TextStyle(color = ColorProvider(DefaultTextMuted), fontSize = 14.sp),
                )
            }
        }
    }
}

class WeatherWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = WeatherGlanceWidget()
}

// 4. Battery & Storage Widget (zero permissions needed)
class BatteryGlanceWidget : GlanceAppWidget() {
    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val batteryIntent = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        val level = batteryIntent?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
        val scale = batteryIntent?.getIntExtra(BatteryManager.EXTRA_SCALE, 100) ?: 100
        val pct = if (level >= 0 && scale > 0) (level * 100) / scale else 0
        val status = batteryIntent?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
        val charging = status == BatteryManager.BATTERY_STATUS_CHARGING || status == BatteryManager.BATTERY_STATUS_FULL
        val stat = StatFs(Environment.getDataDirectory().path)
        val freeGb = (stat.availableBlocksLong * stat.blockSizeLong) / (1024L * 1024L * 1024L)

        provideContent {
            Column(
                modifier = GlanceModifier
                    .fillMaxSize()
                    .background(DefaultGlassBg)
                    .cornerRadius(24.dp)
                    .padding(14.dp)
                    .clickable(actionRunCallback<RefreshWidgetsAction>()),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = if (charging) "CHARGING" else "BATTERY",
                    style = TextStyle(color = ColorProvider(AccentAqua), fontSize = 11.sp, fontWeight = FontWeight.Bold),
                )
                Text(
                    text = "$pct%",
                    style = TextStyle(color = ColorProvider(DefaultTextWhite), fontSize = 28.sp, fontWeight = FontWeight.Bold),
                )
                Spacer(GlanceModifier.height(6.dp))
                Text(
                    text = "${freeGb} GB free",
                    style = TextStyle(color = ColorProvider(DefaultTextMuted), fontSize = 12.sp),
                )
            }
        }
    }
}

class BatteryWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = BatteryGlanceWidget()
}

// 5. Photos Widget (uses Android Photo Picker URI stored safely in Room)
class PhotosGlanceWidget : GlanceAppWidget() {
    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val db = WidgetzDatabase.getInstance(context)
        val latestPhotoUri = db.widgetPresetDao().observeAll().first()
            .firstOrNull { it.widgetType == "photos" }
            ?.let {
                runCatching {
                    Json { ignoreUnknownKeys = true }.decodeFromString(
                        com.widgetz.core.model.WidgetConfig.serializer(),
                        it.configJson,
                    ).photoUris.firstOrNull()
                }.getOrNull()
            }
        val bitmap = latestPhotoUri?.let { uriStr ->
            runCatching {
                context.contentResolver.openInputStream(Uri.parse(uriStr))?.use { stream ->
                    BitmapFactory.decodeStream(stream)
                }
            }.getOrNull()
        }

        provideContent {
            Box(
                modifier = GlanceModifier
                    .fillMaxSize()
                    .background(DefaultGlassBg)
                    .cornerRadius(24.dp)
                    .padding(8.dp)
                    .clickable(actionRunCallback<RefreshWidgetsAction>()),
                contentAlignment = Alignment.Center,
            ) {
                if (bitmap != null) {
                    Image(
                        provider = ImageProvider(bitmap),
                        contentDescription = "Selected photo",
                        modifier = GlanceModifier.fillMaxSize().cornerRadius(18.dp),
                    )
                } else {
                    Text(
                        text = "Pick a photo in Widget Studio",
                        style = TextStyle(color = ColorProvider(DefaultTextMuted), fontSize = 12.sp),
                    )
                }
            }
        }
    }
}

class PhotosWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = PhotosGlanceWidget()
}

// 6. Notes, To-Do, Quotes & Countdown Widget (100% offline Room storage)
class NotesGlanceWidget : GlanceAppWidget() {
    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val db = WidgetzDatabase.getInstance(context)
        BundledSeedCatalog.seedIfNeeded(db)
        val items = db.noteTodoDao().observeAll().first()
        val countdown = items.firstOrNull { it.itemType == NoteItemType.COUNTDOWN.key && it.targetDateEpochMs != null }
        val todos = items.filter { it.itemType == NoteItemType.TODO.key }.take(3)
        val quote = items.firstOrNull { it.itemType == NoteItemType.QUOTE.key }

        provideContent {
            Column(
                modifier = GlanceModifier
                    .fillMaxSize()
                    .background(DefaultGlassBg)
                    .cornerRadius(24.dp)
                    .padding(14.dp)
                    .clickable(actionRunCallback<RefreshWidgetsAction>()),
                verticalAlignment = Alignment.Top,
            ) {
                Row(modifier = GlanceModifier.fillMaxWidth()) {
                    Text(
                        text = countdown?.let { "${it.title}: ${WidgetzMath.daysUntil(it.targetDateEpochMs!!)}d" } ?: "NOTES & TO-DO",
                        style = TextStyle(color = ColorProvider(AccentAqua), fontSize = 12.sp, fontWeight = FontWeight.Bold),
                    )
                }
                Spacer(GlanceModifier.height(6.dp))
                todos.forEach { todo ->
                    val prefix = if (todo.isChecked) "✓ " else "○ "
                    Text(
                        text = "$prefix${todo.title}",
                        style = TextStyle(color = ColorProvider(DefaultTextWhite), fontSize = 13.sp),
                        maxLines = 1,
                    )
                }
                if (todos.isEmpty() && quote != null) {
                    Text(
                        text = "\"${quote.title}\"",
                        style = TextStyle(color = ColorProvider(DefaultTextMuted), fontSize = 12.sp),
                        maxLines = 3,
                    )
                }
            }
        }
    }
}

class NotesWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = NotesGlanceWidget()
}

fun pinWidgetToHomeScreen(context: Context, widgetTypeKey: String): Boolean {
    val manager = AppWidgetManager.getInstance(context)
    if (!manager.isRequestPinAppWidgetSupported) return false
    val receiverClass = when (widgetTypeKey) {
        "clock" -> ClockWidgetReceiver::class.java
        "calendar" -> CalendarWidgetReceiver::class.java
        "weather" -> WeatherWidgetReceiver::class.java
        "battery" -> BatteryWidgetReceiver::class.java
        "photos" -> PhotosWidgetReceiver::class.java
        "notes" -> NotesWidgetReceiver::class.java
        else -> ClockWidgetReceiver::class.java
    }
    return manager.requestPinAppWidget(android.content.ComponentName(context, receiverClass), null, null)
}
