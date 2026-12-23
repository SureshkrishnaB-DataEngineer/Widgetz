package com.widgetz.core.permissions

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.content.ContextCompat

data class PermissionStatusItem(
    val id: String,
    val title: String,
    val rationale: String,
    val isGranted: Boolean,
    val isOptionalSpecial: Boolean = false,
    val runtimePermission: String? = null,
    val phaseLabel: String = "Phase 1",
)

object PermissionHelper {
    fun hasPermission(context: Context, permission: String): Boolean =
        ContextCompat.checkSelfPermission(context, permission) == PackageManager.PERMISSION_GRANTED

    fun readPhase1Statuses(context: Context): List<PermissionStatusItem> {
        val notificationsGranted = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            hasPermission(context, Manifest.permission.POST_NOTIFICATIONS)
        } else {
            true
        }
        return listOf(
            PermissionStatusItem(
                id = "wallpaper",
                title = "Set wallpaper",
                rationale = "Used to apply your chosen or theme wallpapers. Granted at install.",
                isGranted = hasPermission(context, Manifest.permission.SET_WALLPAPER),
                runtimePermission = null,
            ),
            PermissionStatusItem(
                id = "notifications",
                title = "Notifications",
                rationale = "Optional reminders and new theme updates. Asked only after a useful action.",
                isGranted = notificationsGranted,
                runtimePermission = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    Manifest.permission.POST_NOTIFICATIONS
                } else null,
            ),
            PermissionStatusItem(
                id = "location",
                title = "Approximate location",
                rationale = "Used for local Weather widget forecasts. You can always type a city instead.",
                isGranted = hasPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION),
                runtimePermission = Manifest.permission.ACCESS_COARSE_LOCATION,
            ),
            PermissionStatusItem(
                id = "calendar",
                title = "Calendar",
                rationale = "Shows upcoming events inside the Date & Calendar widget.",
                isGranted = hasPermission(context, Manifest.permission.READ_CALENDAR),
                runtimePermission = Manifest.permission.READ_CALENDAR,
            ),
            PermissionStatusItem(
                id = "photo_picker",
                title = "Photos & media",
                rationale = "Uses the Android Photo Picker — no broad storage permission required.",
                isGranted = true,
                runtimePermission = null,
            ),
        )
    }

    fun openAppSettingsIntent(context: Context): Intent =
        Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
            data = Uri.fromParts("package", context.packageName, null)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
}
