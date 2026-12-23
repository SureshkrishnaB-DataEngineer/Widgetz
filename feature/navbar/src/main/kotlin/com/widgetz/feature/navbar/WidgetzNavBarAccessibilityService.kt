package com.widgetz.feature.navbar

import android.accessibilityservice.AccessibilityService
import android.content.Context
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.drawable.GradientDrawable
import android.provider.Settings
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import android.view.accessibility.AccessibilityEvent
import com.widgetz.core.datastore.Phase2Preferences
import com.widgetz.core.datastore.Phase2PreferencesStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

/**
 * FR-401: STRICTLY OPTIONAL AccessibilityService that draws a styled bar over the bottom edge.
 *
 * Privacy guarantee (canRetrieveWindowContent="false"):
 * - Never reads event text, node hierarchies, keystrokes, passwords, or personal data.
 * - Never transmits any data over the network.
 * - Master switch is strictly OFF by default; requires explicit in-app disclosure + user consent.
 * - Automatically removes overlay immediately when disabled or destroyed.
 */
class WidgetzNavBarAccessibilityService : AccessibilityService() {

    private var overlayView: View? = null
    private var windowManager: WindowManager? = null
    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    override fun onServiceConnected() {
        super.onServiceConnected()
        windowManager = getSystemService(Context.WINDOW_SERVICE) as? WindowManager
        val store = Phase2PreferencesStore(applicationContext)
        serviceScope.launch {
            store.flow.collectLatest { prefs ->
                if (prefs.navBarEnabled && prefs.navBarConsentAccepted) {
                    showOrUpdateOverlay(prefs)
                } else {
                    removeOverlay()
                }
            }
        }
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        // Deliberately do NOT read event.text, source nodes, or personal content.
        // Only used for optional auto-hide state checks if expanded later.
    }

    override fun onInterrupt() {
        removeOverlay()
    }

    override fun onDestroy() {
        removeOverlay()
        serviceScope.cancel()
        super.onDestroy()
    }

    private fun showOrUpdateOverlay(prefs: Phase2Preferences) {
        val wm = windowManager ?: return
        val density = resources.displayMetrics.density
        val widthPx = ((resources.displayMetrics.widthPixels * prefs.navBarWidthPct) / 100).coerceAtLeast((80 * density).toInt())
        val heightPx = (prefs.navBarHeightDp * density).toInt().coerceAtLeast((6 * density).toInt())

        val color = when (prefs.navBarStyleKey) {
            "neon_line" -> Color.parseColor("#19B5C9")
            "glass_dock" -> Color.parseColor("#FFFFFF")
            "gradient_wave" -> Color.parseColor("#F472B6")
            "animated_dots" -> Color.parseColor("#A855F7")
            else -> Color.parseColor("#5B4BE1")
        }
        val alpha = (prefs.navBarTransparency.coerceIn(0.2f, 1f) * 255).toInt()
        val withAlpha = (color and 0x00FFFFFF) or (alpha shl 24)
        val drawable = GradientDrawable().apply {
            shape = GradientDrawable.RECTANGLE
            cornerRadius = heightPx / 2f
            setColor(withAlpha)
            setStroke((1 * density).toInt().coerceAtLeast(1), Color.argb(90, 255, 255, 255))
        }

        val params = WindowManager.LayoutParams(
            widthPx,
            heightPx,
            WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT,
        ).apply {
            gravity = Gravity.BOTTOM or Gravity.CENTER_HORIZONTAL
            y = (10 * density).toInt()
        }

        val existing = overlayView
        if (existing == null) {
            val view = View(this).apply { background = drawable }
            runCatching {
                wm.addView(view, params)
                overlayView = view
            }
        } else {
            existing.background = drawable
            runCatching { wm.updateViewLayout(existing, params) }
        }
    }

    private fun removeOverlay() {
        val view = overlayView ?: return
        runCatching { windowManager?.removeView(view) }
        overlayView = null
    }

    companion object {
        fun isAccessibilityServiceEnabled(context: Context): Boolean {
            val enabled = Settings.Secure.getString(
                context.contentResolver,
                Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES,
            ) ?: return false
            return enabled.contains(context.packageName)
        }
    }
}
