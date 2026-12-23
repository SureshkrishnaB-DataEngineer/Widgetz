package com.widgetz.feature.widgets.glance

import android.content.Context
import android.content.Intent
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import android.provider.ContactsContract
import android.provider.Settings
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.action.ActionParameters
import androidx.glance.action.actionParametersOf
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.action.ActionCallback
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.appwidget.updateAll
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.width
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.widgetz.core.data.NotificationAccessBridge
import com.widgetz.core.database.BundledSeedCatalog
import com.widgetz.core.database.WidgetzDatabase

private val GlassBg = Color(0xCC231E4F)
private val TextWhite = Color(0xFFFFFFFF)
private val TextMuted = Color(0xFFD8D5F2)
private val Aqua = Color(0xFF19B5C9)

private val TorchStateKey = ActionParameters.Key<Boolean>("torch_on")
private val MediaCmdKey = ActionParameters.Key<String>("media_cmd")

class ToggleTorchAction : ActionCallback {
    companion object {
        @Volatile
        private var torchEnabled = false
    }

    override suspend fun onAction(context: Context, glanceId: GlanceId, parameters: ActionParameters) {
        runCatching {
            val cm = context.getSystemService(Context.CAMERA_SERVICE) as? CameraManager ?: return
            val cameraId = cm.cameraIdList.firstOrNull { id ->
                cm.getCameraCharacteristics(id).get(CameraCharacteristics.FLASH_INFO_AVAILABLE) == true
            } ?: return
            torchEnabled = !torchEnabled
            cm.setTorchMode(cameraId, torchEnabled)
        }
        QuickControlsGlanceWidget().updateAll(context)
    }
}

class MediaCommandAction : ActionCallback {
    override suspend fun onAction(context: Context, glanceId: GlanceId, parameters: ActionParameters) {
        val cmd = parameters[MediaCmdKey] ?: "play_pause"
        NotificationAccessBridge.sendMediaCommand(context, cmd)
        MusicGlanceWidget().updateAll(context)
    }
}

class IncrementHabitAction : ActionCallback {
    override suspend fun onAction(context: Context, glanceId: GlanceId, parameters: ActionParameters) {
        val db = WidgetzDatabase.getInstance(context)
        val first = db.habitDao().getAll().firstOrNull()
        if (first != null) {
            val next = (first.currentCount + 1).coerceAtMost(first.dailyGoal)
            db.habitDao().upsert(first.copy(currentCount = next))
        }
        HabitsGlanceWidget().updateAll(context)
    }
}

// 7. Quick Controls Widget (FR-108)
class QuickControlsGlanceWidget : GlanceAppWidget() {
    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val wifiIntent = Intent(Settings.Panel.ACTION_WIFI).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        val btIntent = Intent(Settings.ACTION_BLUETOOTH_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        val soundIntent = Intent(Settings.Panel.ACTION_VOLUME).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)

        provideContent {
            Row(
                modifier = GlanceModifier
                    .fillMaxSize()
                    .background(GlassBg)
                    .cornerRadius(24.dp)
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                QuickPill("Torch", GlanceModifier.defaultWeight().clickable(actionRunCallback<ToggleTorchAction>(actionParametersOf(TorchStateKey to true))))
                Spacer(GlanceModifier.width(6.dp))
                QuickPill("Wi-Fi", GlanceModifier.defaultWeight().clickable(actionStartActivity(wifiIntent)))
                Spacer(GlanceModifier.width(6.dp))
                QuickPill("BT", GlanceModifier.defaultWeight().clickable(actionStartActivity(btIntent)))
                Spacer(GlanceModifier.width(6.dp))
                QuickPill("Sound", GlanceModifier.defaultWeight().clickable(actionStartActivity(soundIntent)))
            }
        }
    }

    @androidx.compose.runtime.Composable
    private fun QuickPill(label: String, modifier: GlanceModifier) {
        Column(
            modifier = modifier
                .background(Color(0x33FFFFFF))
                .cornerRadius(14.dp)
                .padding(vertical = 10.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(label, style = TextStyle(color = ColorProvider(TextWhite), fontSize = 12.sp, fontWeight = FontWeight.Bold))
        }
    }
}

class QuickControlsWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = QuickControlsGlanceWidget()
}

// 8. Music Widget (FR-109 — uses optional NotificationListenerService)
class MusicGlanceWidget : GlanceAppWidget() {
    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val state = NotificationAccessBridge.nowPlaying.value
        val granted = NotificationAccessBridge.isEnabledInSettings(context)

        provideContent {
            Column(
                modifier = GlanceModifier
                    .fillMaxSize()
                    .background(GlassBg)
                    .cornerRadius(24.dp)
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = if (granted) state.title else "Music Widget",
                    style = TextStyle(color = ColorProvider(TextWhite), fontSize = 16.sp, fontWeight = FontWeight.Bold),
                    maxLines = 1,
                )
                Text(
                    text = if (granted) state.artist else "Enable Notification access in Studio",
                    style = TextStyle(color = ColorProvider(TextMuted), fontSize = 12.sp),
                    maxLines = 1,
                )
                Spacer(GlanceModifier.height(10.dp))
                Row(modifier = GlanceModifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        "⏮",
                        style = TextStyle(color = ColorProvider(TextWhite), fontSize = 18.sp),
                        modifier = GlanceModifier.padding(horizontal = 14.dp)
                            .clickable(actionRunCallback<MediaCommandAction>(actionParametersOf(MediaCmdKey to "prev"))),
                    )
                    Text(
                        if (state.isPlaying) "⏸" else "▶",
                        style = TextStyle(color = ColorProvider(Aqua), fontSize = 20.sp, fontWeight = FontWeight.Bold),
                        modifier = GlanceModifier.padding(horizontal = 14.dp)
                            .clickable(actionRunCallback<MediaCommandAction>(actionParametersOf(MediaCmdKey to "play_pause"))),
                    )
                    Text(
                        "⏭",
                        style = TextStyle(color = ColorProvider(TextWhite), fontSize = 18.sp),
                        modifier = GlanceModifier.padding(horizontal = 14.dp)
                            .clickable(actionRunCallback<MediaCommandAction>(actionParametersOf(MediaCmdKey to "next"))),
                    )
                }
            }
        }
    }
}

class MusicWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = MusicGlanceWidget()
}

// 9. Steps / Habits Widget (FR-110 — offline Room habits + streaks)
class HabitsGlanceWidget : GlanceAppWidget() {
    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val db = WidgetzDatabase.getInstance(context)
        BundledSeedCatalog.seedIfNeeded(db)
        val habit = db.habitDao().getAll().firstOrNull()

        provideContent {
            Column(
                modifier = GlanceModifier
                    .fillMaxSize()
                    .background(GlassBg)
                    .cornerRadius(24.dp)
                    .padding(14.dp)
                    .clickable(actionRunCallback<IncrementHabitAction>()),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = habit?.let { "${it.streakDays}d streak" } ?: "HABITS",
                    style = TextStyle(color = ColorProvider(Aqua), fontSize = 12.sp, fontWeight = FontWeight.Bold),
                )
                Text(
                    text = habit?.let { "${it.currentCount}/${it.dailyGoal}" } ?: "0/8",
                    style = TextStyle(color = ColorProvider(TextWhite), fontSize = 26.sp, fontWeight = FontWeight.Bold),
                )
                Text(
                    text = habit?.title ?: "Tap +1 to log",
                    style = TextStyle(color = ColorProvider(TextMuted), fontSize = 12.sp),
                    maxLines = 1,
                )
            }
        }
    }
}

class HabitsWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = HabitsGlanceWidget()
}

// 10. Search, Apps & Contacts Widget (FR-111 — uses system intents, zero READ_CONTACTS permission)
class SearchContactsGlanceWidget : GlanceAppWidget() {
    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val searchIntent = Intent(Intent.ACTION_WEB_SEARCH).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        val contactsIntent = Intent(Intent.ACTION_VIEW, ContactsContract.Contacts.CONTENT_URI).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        val dialerIntent = Intent(Intent.ACTION_DIAL).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)

        provideContent {
            Row(
                modifier = GlanceModifier
                    .fillMaxSize()
                    .background(GlassBg)
                    .cornerRadius(24.dp)
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Search...",
                    style = TextStyle(color = ColorProvider(TextMuted), fontSize = 14.sp),
                    modifier = GlanceModifier.defaultWeight().clickable(actionStartActivity(searchIntent)),
                )
                Text(
                    text = "Call",
                    style = TextStyle(color = ColorProvider(Aqua), fontSize = 12.sp, fontWeight = FontWeight.Bold),
                    modifier = GlanceModifier.padding(horizontal = 10.dp).clickable(actionStartActivity(dialerIntent)),
                )
                Text(
                    text = "Contacts",
                    style = TextStyle(color = ColorProvider(TextWhite), fontSize = 12.sp, fontWeight = FontWeight.Bold),
                    modifier = GlanceModifier.clickable(actionStartActivity(contactsIntent)),
                )
            }
        }
    }
}

class SearchContactsWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = SearchContactsGlanceWidget()
}
