package com.widgetz.feature.studio

import android.os.Build
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.HelpOutline
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.SmartButton
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.widgetz.core.datastore.UserPreferencesStore
import com.widgetz.core.designsystem.components.LiquidGlassSurface
import com.widgetz.core.designsystem.theme.WidgetzColors
import com.widgetz.core.designsystem.theme.WidgetzSpacing
import com.widgetz.core.designsystem.theme.widgetzTokens
import com.widgetz.core.model.ThemeMode
import com.widgetz.core.model.UserPreferences
import com.widgetz.core.model.WeatherUnit
import com.widgetz.core.permissions.PermissionHelper
import com.widgetz.core.restore.RestoreManager
import kotlinx.coroutines.launch

/**
 * FR-004, FR-005, FR-701: Studio hub, Appearance modes, Reduce transparency,
 * one-tap "Restore my original look", live Permission Manager, Language, Help & Feedback,
 * plus honest Phase 2 roadmap preview cards (no unimplemented fake switches).
 */
@Composable
fun StudioSettingsScreen(
    preferencesStore: UserPreferencesStore,
    restoreManager: RestoreManager,
    onShowMessage: (String) -> Unit,
) {
    val context = LocalContext.current
    val tokens = MaterialTheme.widgetzTokens
    val scope = rememberCoroutineScope()
    val prefs by preferencesStore.preferencesFlow.collectAsStateWithLifecycle(initialValue = UserPreferences())
    val snapshots by restoreManager.observeSnapshots().collectAsStateWithLifecycle(initialValue = emptyList())
    val permissions = remember(prefs) { PermissionHelper.readPhase1Statuses(context) }

    var restoreConfirmOpen by remember { mutableStateOf(false) }
    var helpDialogOpen by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = WidgetzSpacing.Grid2)
            .padding(top = WidgetzSpacing.Grid2, bottom = 112.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Text("Studio", style = MaterialTheme.typography.displaySmall, color = tokens.onBackdrop)

        // One-tap Restore Original Look (FR-004)
        LiquidGlassSurface(cornerRadius = 24.dp, strong = true) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Restore, contentDescription = null, tint = WidgetzColors.Aqua)
                    Spacer(Modifier.width(8.dp))
                    Text("Restore my original look", style = MaterialTheme.typography.titleMedium, color = tokens.onBackdrop)
                }
                Text(
                    text = if (snapshots.isNotEmpty()) {
                        "${snapshots.size} saved snapshot(s). Latest: ${snapshots.first().label}"
                    } else {
                        "Reset app appearance and preferences anytime. Snapshots are created automatically when you apply wallpapers or themes."
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = tokens.onBackdropMuted,
                )
                Button(
                    onClick = { restoreConfirmOpen = true },
                    modifier = Modifier.fillMaxWidth().height(WidgetzSpacing.MinTouchTarget),
                    shape = RoundedCornerShape(22.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = WidgetzColors.Violet, contentColor = Color.White),
                ) {
                    Text("Restore my original look")
                }
            }
        }

        // Appearance & Readability (FR-005)
        LiquidGlassSurface(cornerRadius = 24.dp) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Appearance & Readability", style = MaterialTheme.typography.titleMedium, color = tokens.onBackdrop)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ThemeMode.entries.take(2).forEach { mode ->
                        FilterChip(
                            selected = prefs.themeMode == mode,
                            onClick = { scope.launch { preferencesStore.setThemeMode(mode) } },
                            label = { Text(mode.label, style = MaterialTheme.typography.labelMedium) },
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ThemeMode.entries.drop(2).forEach { mode ->
                        FilterChip(
                            selected = prefs.themeMode == mode,
                            onClick = { scope.launch { preferencesStore.setThemeMode(mode) } },
                            label = { Text(mode.label, style = MaterialTheme.typography.labelMedium) },
                        )
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(Modifier.weight(1f)) {
                        Text("Reduce transparency", style = MaterialTheme.typography.bodyMedium, color = tokens.onBackdrop)
                        Text("Turns frosted glass into solid panels", style = MaterialTheme.typography.labelMedium, color = tokens.onBackdropMuted)
                    }
                    Switch(
                        checked = prefs.reduceTransparency,
                        onCheckedChange = { v -> scope.launch { preferencesStore.setReduceTransparency(v) } },
                    )
                }
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text("Follow Material You", style = MaterialTheme.typography.bodyMedium, color = tokens.onBackdrop)
                            Text("Use your wallpaper colours on Android 12+", style = MaterialTheme.typography.labelMedium, color = tokens.onBackdropMuted)
                        }
                        Switch(
                            checked = prefs.useMaterialYou,
                            onCheckedChange = { v -> scope.launch { preferencesStore.setUseMaterialYou(v) } },
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    WeatherUnit.entries.forEach { unit ->
                        FilterChip(
                            selected = prefs.weatherUnit == unit,
                            onClick = { scope.launch { preferencesStore.setWeatherUnit(unit) } },
                            label = { Text("Weather: ${unit.symbol}") },
                        )
                    }
                }
                Text(
                    "Language: English (Phase 1 baseline — all strings ready for translation)",
                    style = MaterialTheme.typography.labelMedium,
                    color = tokens.onBackdropMuted,
                )
            }
        }

        // Permission Manager (FR-701)
        LiquidGlassSurface(cornerRadius = 24.dp) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Security, contentDescription = null, tint = WidgetzColors.Aqua)
                    Spacer(Modifier.width(8.dp))
                    Text("Permission Manager", style = MaterialTheme.typography.titleMedium, color = tokens.onBackdrop)
                }
                permissions.forEach { perm ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(perm.title, style = MaterialTheme.typography.labelLarge, color = tokens.onBackdrop)
                            Text(perm.rationale, style = MaterialTheme.typography.labelMedium, color = tokens.onBackdropMuted)
                        }
                        Spacer(Modifier.width(8.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = null,
                                tint = if (perm.isGranted) WidgetzColors.SuccessGreen else tokens.onBackdropMuted.copy(alpha = 0.45f),
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = if (perm.isGranted) "On" else "Off",
                                style = MaterialTheme.typography.labelMedium,
                                color = if (perm.isGranted) WidgetzColors.SuccessGreen else tokens.onBackdropMuted,
                            )
                        }
                    }
                }
                TextButton(onClick = {
                    runCatching { context.startActivity(PermissionHelper.openAppSettingsIntent(context)) }
                }) {
                    Text("Open Android app permissions", color = WidgetzColors.Aqua)
                }
            }
        }

        // Honest Phase 2 roadmap previews
        Text("Coming in Phase 2", style = MaterialTheme.typography.titleMedium, color = tokens.onBackdrop)
        RoadmapCard(Icons.Rounded.Home, "Built-in Launcher", "4×5 to 6×8 grid, folders, A–Z drawer & full icon packs.")
        RoadmapCard(Icons.Rounded.SmartButton, "Nav Bar Studio (Optional)", "Off by default with explicit disclosure & consent.")
        RoadmapCard(Icons.Rounded.AutoAwesome, "Liquid Glass Engine & AI Themes", "API-tiered shaders & server-proxied theme generation.")

        // Help & Feedback
        LiquidGlassSurface(cornerRadius = 24.dp) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Icon(Icons.Rounded.HelpOutline, contentDescription = null, tint = tokens.onBackdrop)
                    Spacer(Modifier.width(8.dp))
                    Text("Help, limits & feedback", style = MaterialTheme.typography.titleMedium, color = tokens.onBackdrop)
                }
                TextButton(onClick = { helpDialogOpen = true }) { Text("View", color = WidgetzColors.Aqua) }
            }
        }
    }

    if (restoreConfirmOpen) {
        AlertDialog(
            onDismissRequest = { restoreConfirmOpen = false },
            title = { Text("Restore my original look?") },
            text = {
                Text("This resets Widgetz appearance settings and attempts to restore your backed-up home-screen wallpaper. OS-protected lock wallpaper and pinned widgets/shortcuts may need manual removal.")
            },
            confirmButton = {
                TextButton(onClick = {
                    restoreConfirmOpen = false
                    scope.launch {
                        restoreManager.restoreLatest()
                            .onSuccess { onShowMessage(it.note) }
                            .onFailure { onShowMessage("Restore failed: ${it.message}") }
                    }
                }) { Text("Restore") }
            },
            dismissButton = {
                TextButton(onClick = { restoreConfirmOpen = false }) { Text("Cancel") }
            },
        )
    }

    if (helpDialogOpen) {
        AlertDialog(
            onDismissRequest = { helpDialogOpen = false },
            title = { Text("About Widgetz (Phase 1)") },
            text = {
                Text(
                    "Widgetz works strictly within unrooted Android limits:\n\n" +
                        "• Widgets cannot render live blur; they simulate frosted glass.\n" +
                        "• Outside our Phase 2 launcher, icons are added as shortcuts.\n" +
                        "• System fonts, Quick Settings, boot animations, and lock screen layout are controlled by Android/OEMs.\n\n" +
                        "Feedback & issue reports: github.com/SureshkrishnaB-DataEngineer/Widgetz",
                )
            },
            confirmButton = { TextButton(onClick = { helpDialogOpen = false }) { Text("Close") } },
        )
    }
}

@Composable
private fun RoadmapCard(icon: ImageVector, title: String, subtitle: String) {
    val tokens = MaterialTheme.widgetzTokens
    LiquidGlassSurface(cornerRadius = 20.dp) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(icon, contentDescription = null, tint = tokens.onBackdropMuted)
            Spacer(Modifier.width(12.dp))
            Column {
                Text(title, style = MaterialTheme.typography.titleMedium, color = tokens.onBackdrop)
                Text(subtitle, style = MaterialTheme.typography.labelMedium, color = tokens.onBackdropMuted)
            }
        }
    }
}
