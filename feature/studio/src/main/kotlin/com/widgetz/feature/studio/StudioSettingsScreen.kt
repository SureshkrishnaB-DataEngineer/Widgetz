package com.widgetz.feature.studio

import android.content.Intent
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.material.icons.rounded.Backup
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.HelpOutline
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.widgetz.core.data.LocalBackupManager
import com.widgetz.core.data.NotificationAccessBridge
import com.widgetz.core.database.WidgetzDatabase
import com.widgetz.core.datastore.Phase2Preferences
import com.widgetz.core.datastore.Phase2PreferencesStore
import com.widgetz.core.datastore.Phase3Preferences
import com.widgetz.core.datastore.Phase3PreferencesStore
import com.widgetz.core.datastore.UserPreferencesStore
import com.widgetz.core.designsystem.components.LiquidGlassSurface
import com.widgetz.core.designsystem.theme.WidgetzColors
import com.widgetz.core.designsystem.theme.WidgetzSpacing
import com.widgetz.core.designsystem.theme.widgetzTokens
import com.widgetz.core.glass.GlassEffectConfig
import com.widgetz.core.glass.GlassPreset
import com.widgetz.core.glass.GlassTierResolver
import com.widgetz.core.glass.LiquidGlassPanel
import com.widgetz.core.model.ThemeMode
import com.widgetz.core.model.UserPreferences
import com.widgetz.core.model.WeatherUnit
import com.widgetz.core.permissions.PermissionHelper
import com.widgetz.core.restore.RestoreManager
import com.widgetz.feature.ai.AiThemeGeneratorSection
import com.widgetz.feature.community.CommunityAndBillingSection
import com.widgetz.feature.launcher.WidgetzLauncherActivity
import com.widgetz.feature.launcher.createDefaultHomeRoleIntent
import com.widgetz.feature.navbar.NavBarStudioSection
import com.widgetz.feature.navbar.Phase3OverlaysSection
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * FR-004, FR-005, FR-701 (Phase 1) + Phase 2 & Phase 3 Studio Hub.
 */
@Composable
fun StudioSettingsScreen(
    preferencesStore: UserPreferencesStore,
    phase2Store: Phase2PreferencesStore,
    phase3Store: Phase3PreferencesStore,
    database: WidgetzDatabase,
    restoreManager: RestoreManager,
    onShowMessage: (String) -> Unit,
) {
    val context = LocalContext.current
    val tokens = MaterialTheme.widgetzTokens
    val scope = rememberCoroutineScope()
    val prefs by preferencesStore.preferencesFlow.collectAsStateWithLifecycle(initialValue = UserPreferences())
    val p2 by phase2Store.flow.collectAsStateWithLifecycle(initialValue = Phase2Preferences())
    val p3 by phase3Store.flow.collectAsStateWithLifecycle(initialValue = Phase3Preferences())
    val snapshots by restoreManager.observeSnapshots().collectAsStateWithLifecycle(initialValue = emptyList())
    val permissions = remember(prefs) { PermissionHelper.readPhase1Statuses(context) }
    val glassTier = remember(prefs.reduceTransparency) { GlassTierResolver.detectCurrent(context, prefs.reduceTransparency) }
    val backupManager = remember(database, preferencesStore, phase2Store, phase3Store) {
        LocalBackupManager(database, preferencesStore, phase2Store, phase3Store)
    }

    var restoreConfirmOpen by remember { mutableStateOf(false) }
    var helpDialogOpen by remember { mutableStateOf(false) }

    val exportLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
        if (uri != null) {
            scope.launch {
                runCatching {
                    val json = backupManager.exportJson()
                    withContext(Dispatchers.IO) {
                        context.contentResolver.openOutputStream(uri)?.use { it.write(json.toByteArray()) }
                    }
                }.onSuccess { onShowMessage("Setup backup exported successfully!") }
                    .onFailure { onShowMessage("Export failed: ${it.message}") }
            }
        }
    }

    val importLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            scope.launch {
                runCatching {
                    val raw = withContext(Dispatchers.IO) {
                        context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() } ?: ""
                    }
                    backupManager.importJson(raw).getOrThrow()
                }.onSuccess { count -> onShowMessage("Imported settings & $count widget preset(s)!") }
                    .onFailure { onShowMessage("Import failed: ${it.message}") }
            }
        }
    }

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

        // Phase 2: Custom Built-in Launcher (FR-501, FR-502)
        LiquidGlassSurface(cornerRadius = 24.dp) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Home, contentDescription = null, tint = WidgetzColors.Aqua)
                    Spacer(Modifier.width(8.dp))
                    Text("Built-in Launcher", style = MaterialTheme.typography.titleMedium, color = tokens.onBackdrop)
                }
                Text(
                    "Grid ${p2.launcherGridCols}×${p2.launcherGridRows}, folders, A–Z drawer, swipe-up & double-tap gestures.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = tokens.onBackdropMuted,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(4 to 5, 4 to 6, 5 to 6, 6 to 8).forEach { (c, r) ->
                        FilterChip(
                            selected = p2.launcherGridCols == c && p2.launcherGridRows == r,
                            onClick = { scope.launch { phase2Store.updateLauncherGrid(c, r) } },
                            label = { Text("${c}×${r}", style = MaterialTheme.typography.labelMedium) },
                        )
                    }
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Lock home layout", style = MaterialTheme.typography.bodyMedium, color = tokens.onBackdrop)
                    Switch(checked = p2.launcherLocked, onCheckedChange = { v -> scope.launch { phase2Store.setLauncherLocked(v) } })
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Notification dots", style = MaterialTheme.typography.bodyMedium, color = tokens.onBackdrop)
                    Switch(checked = p2.launcherNotificationDots, onCheckedChange = { v -> scope.launch { phase2Store.setLauncherDots(v) } })
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Smart folders (auto-group)", style = MaterialTheme.typography.bodyMedium, color = tokens.onBackdrop)
                    Switch(checked = p3.launcherSmartFolders, onCheckedChange = { v -> scope.launch { phase3Store.setSmartFolders(v) } })
                }
                Text("Page transition", style = MaterialTheme.typography.labelMedium, color = tokens.onBackdropMuted)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("slide" to "Slide", "depth" to "Depth", "scale" to "Scale").forEach { (key, label) ->
                        FilterChip(
                            selected = p3.launcherTransitionKey == key,
                            onClick = { scope.launch { phase3Store.setLauncherTransition(key) } },
                            label = { Text(label, style = MaterialTheme.typography.labelMedium) },
                        )
                    }
                }
                if (p2.launcherHiddenPackages.isNotEmpty()) {
                    TextButton(onClick = {
                        scope.launch { phase2Store.setHiddenPackages(emptySet()) }
                        onShowMessage("All hidden apps restored to drawer.")
                    }) {
                        Text("Unhide ${p2.launcherHiddenPackages.size} hidden app(s)", color = WidgetzColors.Aqua)
                    }
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = {
                            runCatching { context.startActivity(createDefaultHomeRoleIntent(context)) }
                                .onFailure { onShowMessage("Open Settings → Default apps → Home app.") }
                        },
                        modifier = Modifier.weight(1f).height(WidgetzSpacing.MinTouchTarget),
                        colors = ButtonDefaults.buttonColors(containerColor = WidgetzColors.Violet, contentColor = Color.White),
                    ) { Text("Use as launcher") }
                    OutlinedButton(
                        onClick = {
                            context.startActivity(Intent(context, WidgetzLauncherActivity::class.java))
                        },
                        modifier = Modifier.weight(1f).height(WidgetzSpacing.MinTouchTarget),
                    ) { Text("Preview", color = tokens.onBackdrop) }
                }
            }
        }

        // Phase 2: Liquid Glass Engine (FR-402)
        LiquidGlassSurface(cornerRadius = 24.dp) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = WidgetzColors.Aqua)
                    Spacer(Modifier.width(8.dp))
                    Text("Liquid Glass Engine", style = MaterialTheme.typography.titleMedium, color = tokens.onBackdrop)
                }
                Text("Active tier: ${glassTier.label}", style = MaterialTheme.typography.labelMedium, color = tokens.onBackdropMuted)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    GlassPreset.entries.forEach { preset ->
                        FilterChip(
                            selected = p2.glassPresetKey == preset.key,
                            onClick = {
                                scope.launch {
                                    phase2Store.updateGlass(
                                        presetKey = preset.key,
                                        blur = preset.blurRadiusPx / 32f,
                                        transparency = preset.tintAlpha,
                                        edgeHighlight = preset.edgeHighlightAlpha,
                                        refraction = preset.refractionStrength,
                                        depth = preset.depthElevationDp / 8f,
                                        motionShine = preset.motionShineEnabled,
                                    )
                                }
                            },
                            label = { Text(preset.label) },
                        )
                    }
                }
                LiquidGlassPanel(
                    config = GlassEffectConfig(
                        preset = GlassPreset.fromKey(p2.glassPresetKey),
                        blurStrength = p2.glassBlurStrength,
                        transparency = p2.glassTransparency,
                        edgeHighlight = p2.glassEdgeHighlight,
                        refraction = p2.glassRefraction,
                        depth = p2.glassDepth,
                        motionShine = p2.glassMotionShine,
                    ),
                    reduceTransparency = prefs.reduceTransparency,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        "Live glass preview • Blur ${(p2.glassBlurStrength * 100).toInt()}% • Edge ${(p2.glassEdgeHighlight * 100).toInt()}%",
                        style = MaterialTheme.typography.bodyMedium,
                        color = tokens.onBackdrop,
                        modifier = Modifier.padding(14.dp),
                    )
                }
                Slider(
                    value = p2.glassBlurStrength,
                    onValueChange = { b ->
                        scope.launch {
                            phase2Store.updateGlass(p2.glassPresetKey, b, p2.glassTransparency, p2.glassEdgeHighlight, p2.glassRefraction, p2.glassDepth, p2.glassMotionShine)
                        }
                    },
                    valueRange = 0f..1f,
                )
            }
        }

        // Phase 2: Optional Nav Bar Studio (FR-401)
        NavBarStudioSection(phase2Store = phase2Store, onShowMessage = onShowMessage)

        // Phase 3: Optional Status Pill, Edge Lighting & Charging Animation (FR-403)
        Phase3OverlaysSection(phase3Store = phase3Store, onShowMessage = onShowMessage)

        // Phase 2: Notification Access shortcut for Music Widget & Launcher dots (FR-109, FR-502)
        val notifGranted = remember(prefs) { NotificationAccessBridge.isEnabledInSettings(context) }
        LiquidGlassSurface(cornerRadius = 24.dp) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Icon(Icons.Rounded.MusicNote, contentDescription = null, tint = WidgetzColors.Aqua)
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text("Music & Notification Dots", style = MaterialTheme.typography.titleMedium, color = tokens.onBackdrop)
                        Text(
                            if (notifGranted) "Notification access granted" else "Optional — never stores message text",
                            style = MaterialTheme.typography.labelMedium,
                            color = tokens.onBackdropMuted,
                        )
                    }
                }
                TextButton(onClick = {
                    runCatching {
                        context.startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                    }.onFailure { onShowMessage("Open Settings → Notification access.") }
                }) { Text(if (notifGranted) "Manage" else "Enable", color = WidgetzColors.Aqua) }
            }
        }

        // Phase 2/3: AI Theme, Wallpaper & Icon Studio (FR-601, FR-602 — zero API keys in APK)
        AiThemeGeneratorSection(
            phase2Store = phase2Store,
            phase3Store = phase3Store,
            restoreManager = restoreManager,
            onShowMessage = onShowMessage,
        )

        // Phase 3: Community Showcase, Moderation & Widgetz Plus Preview (FR-703, FR-704)
        CommunityAndBillingSection(phase3Store = phase3Store, onShowMessage = onShowMessage)

        // Phase 2: Offline Export / Import Setup Backup (FR-702)
        LiquidGlassSurface(cornerRadius = 24.dp) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Backup, contentDescription = null, tint = WidgetzColors.Aqua)
                    Spacer(Modifier.width(8.dp))
                    Text("Backup & Share Setups (Offline)", style = MaterialTheme.typography.titleMedium, color = tokens.onBackdrop)
                }
                Text(
                    "Export or import themes, glass settings & custom widget presets as JSON with zero account required.",
                    style = MaterialTheme.typography.labelMedium,
                    color = tokens.onBackdropMuted,
                )
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = { exportLauncher.launch("widgetz-setup-backup.json") },
                        modifier = Modifier.weight(1f).height(WidgetzSpacing.MinTouchTarget),
                        colors = ButtonDefaults.buttonColors(containerColor = WidgetzColors.Violet, contentColor = Color.White),
                    ) { Text("Export JSON") }
                    OutlinedButton(
                        onClick = { importLauncher.launch(arrayOf("application/json", "text/*")) },
                        modifier = Modifier.weight(1f).height(WidgetzSpacing.MinTouchTarget),
                    ) { Text("Import JSON", color = tokens.onBackdrop) }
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
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("Reduce transparency", style = MaterialTheme.typography.bodyMedium, color = tokens.onBackdrop)
                        Text("Turns frosted glass into solid panels", style = MaterialTheme.typography.labelMedium, color = tokens.onBackdropMuted)
                    }
                    Switch(checked = prefs.reduceTransparency, onCheckedChange = { v -> scope.launch { preferencesStore.setReduceTransparency(v) } })
                }
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("Follow Material You", style = MaterialTheme.typography.bodyMedium, color = tokens.onBackdrop)
                            Text("Use your wallpaper colours on Android 12+", style = MaterialTheme.typography.labelMedium, color = tokens.onBackdropMuted)
                        }
                        Switch(checked = prefs.useMaterialYou, onCheckedChange = { v -> scope.launch { preferencesStore.setUseMaterialYou(v) } })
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
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.SpaceBetween) {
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
                }) { Text("Open Android app permissions", color = WidgetzColors.Aqua) }
            }
        }

        // Help & Feedback
        LiquidGlassSurface(cornerRadius = 24.dp) {
            Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Icon(Icons.Rounded.HelpOutline, contentDescription = null, tint = tokens.onBackdrop)
                    Spacer(Modifier.width(8.dp))
                    Text("Help, limits & privacy notes", style = MaterialTheme.typography.titleMedium, color = tokens.onBackdrop)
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
            dismissButton = { TextButton(onClick = { restoreConfirmOpen = false }) { Text("Cancel") } },
        )
    }

    if (helpDialogOpen) {
        AlertDialog(
            onDismissRequest = { helpDialogOpen = false },
            title = { Text("About Widgetz (Phase 3)") },
            text = {
                Text(
                    "Widgetz works strictly within unrooted Android limits:\n\n" +
                        "• Custom Launcher, Nav Bar & Overlays are 100% optional and off by default.\n" +
                        "• AccessibilityService sets canRetrieveWindowContent=false and collects zero personal data.\n" +
                        "• AI Theme Studio stores zero API keys inside the APK and enforces safety filters & daily quotas.\n" +
                        "• Community Showcase runs offline with moderation & reporting; Play Billing is in preview mode.\n\n" +
                        "Issues & feedback: github.com/SureshkrishnaB-DataEngineer/Widgetz",
                )
            },
            confirmButton = { TextButton(onClick = { helpDialogOpen = false }) { Text("Close") } },
        )
    }
}
