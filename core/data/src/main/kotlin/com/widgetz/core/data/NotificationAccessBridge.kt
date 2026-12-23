package com.widgetz.core.data

import android.content.Context
import android.media.MediaMetadata
import android.media.session.MediaController
import android.media.session.MediaSessionManager
import android.media.session.PlaybackState
import android.content.ComponentName
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class NowPlayingState(
    val packageName: String? = null,
    val title: String = "Nothing playing",
    val artist: String = "Play music in any app",
    val isPlaying: Boolean = false,
)

/**
 * Shared in-memory bridge populated ONLY if the user explicitly grants Notification Access.
 * Never persists notification text, messages, or personal content to disk or network.
 */
object NotificationAccessBridge {
    private val _dotCounts = MutableStateFlow<Map<String, Int>>(emptyMap())
    val dotCounts: StateFlow<Map<String, Int>> = _dotCounts.asStateFlow()

    private val _nowPlaying = MutableStateFlow(NowPlayingState())
    val nowPlaying: StateFlow<NowPlayingState> = _nowPlaying.asStateFlow()

    private val _isConnected = MutableStateFlow(false)
    val isConnected: StateFlow<Boolean> = _isConnected.asStateFlow()

    internal fun setConnected(connected: Boolean) {
        _isConnected.value = connected
        if (!connected) {
            _dotCounts.value = emptyMap()
            _nowPlaying.value = NowPlayingState()
        }
    }

    internal fun updateCounts(counts: Map<String, Int>) {
        _dotCounts.value = counts
    }

    internal fun updateNowPlaying(state: NowPlayingState) {
        _nowPlaying.value = state
    }

    fun isEnabledInSettings(context: Context): Boolean {
        val flat = android.provider.Settings.Secure.getString(
            context.contentResolver,
            "enabled_notification_listeners",
        ) ?: return false
        return flat.contains(context.packageName)
    }

    fun sendMediaCommand(context: Context, command: String) {
        runCatching {
            val mgr = context.getSystemService(Context.MEDIA_SESSION_SERVICE) as? MediaSessionManager ?: return
            val comp = ComponentName(context, WidgetzNotificationListenerService::class.java)
            val controller = mgr.getActiveSessions(comp).firstOrNull() ?: return
            when (command) {
                "play_pause" -> {
                    val state = controller.playbackState?.state
                    if (state == PlaybackState.STATE_PLAYING) controller.transportControls.pause()
                    else controller.transportControls.play()
                }
                "next" -> controller.transportControls.skipToNext()
                "prev" -> controller.transportControls.skipToPrevious()
            }
        }
    }
}

/**
 * Optional NotificationListenerService powering:
 * - Phase 2 Music Widget (FR-109)
 * - Phase 2 Launcher notification dots (FR-502)
 * Never reads or uploads notification message text.
 */
class WidgetzNotificationListenerService : NotificationListenerService() {
    override fun onListenerConnected() {
        NotificationAccessBridge.setConnected(true)
        refreshState()
    }

    override fun onListenerDisconnected() {
        NotificationAccessBridge.setConnected(false)
    }

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        refreshState()
    }

    override fun onNotificationRemoved(sbn: StatusBarNotification?) {
        refreshState()
    }

    private fun refreshState() {
        runCatching {
            val counts = mutableMapOf<String, Int>()
            activeNotifications?.forEach { n ->
                if (!n.isOngoing) {
                    counts[n.packageName] = (counts[n.packageName] ?: 0) + 1
                }
            }
            NotificationAccessBridge.updateCounts(counts)
        }
        runCatching {
            val mgr = getSystemService(Context.MEDIA_SESSION_SERVICE) as? MediaSessionManager ?: return
            val comp = ComponentName(this, WidgetzNotificationListenerService::class.java)
            val active: MediaController? = mgr.getActiveSessions(comp).firstOrNull()
            if (active != null) {
                val meta = active.metadata
                val title = meta?.getString(MediaMetadata.METADATA_KEY_TITLE) ?: "Playing"
                val artist = meta?.getString(MediaMetadata.METADATA_KEY_ARTIST) ?: active.packageName
                val playing = active.playbackState?.state == PlaybackState.STATE_PLAYING
                NotificationAccessBridge.updateNowPlaying(
                    NowPlayingState(active.packageName, title, artist, playing),
                )
            } else {
                NotificationAccessBridge.updateNowPlaying(NowPlayingState())
            }
        }
    }
}
