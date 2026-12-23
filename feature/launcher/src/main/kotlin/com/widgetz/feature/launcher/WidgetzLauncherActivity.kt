package com.widgetz.feature.launcher

import android.app.role.RoleManager
import android.content.Context
import android.content.Intent
import android.os.BatteryManager
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.widgetz.core.data.AppContainer
import com.widgetz.core.data.NotificationAccessBridge
import com.widgetz.core.data.WidgetzMath
import com.widgetz.core.datastore.Phase2Preferences
import com.widgetz.core.datastore.Phase3Preferences
import com.widgetz.core.designsystem.components.WidgetzBackdrop
import com.widgetz.core.designsystem.theme.WidgetzColors
import com.widgetz.core.designsystem.theme.WidgetzSpacing
import com.widgetz.core.designsystem.theme.WidgetzTheme
import com.widgetz.core.designsystem.theme.widgetzTokens
import com.widgetz.core.glass.GlassEffectConfig
import com.widgetz.core.glass.GlassPreset
import com.widgetz.core.glass.LiquidGlassPanel
import com.widgetz.core.model.DeviceAppInfo
import com.widgetz.core.model.UserPreferences
import com.widgetz.core.model.WeatherForecast
import com.widgetz.core.model.WeatherUnit
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** Builds an intent asking Android to set Widgetz as the default Home app (only when user taps). */
fun createDefaultHomeRoleIntent(context: Context): Intent {
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
        val rm = context.getSystemService(RoleManager::class.java)
        if (rm != null && rm.isRoleAvailable(RoleManager.ROLE_HOME) && !rm.isRoleHeld(RoleManager.ROLE_HOME)) {
            rm.createRequestRoleIntent(RoleManager.ROLE_HOME)
        } else {
            Intent(Settings.ACTION_HOME_SETTINGS)
        }
    } else {
        Intent(Settings.ACTION_HOME_SETTINGS)
    }
}

class WidgetzLauncherActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val container = AppContainer(applicationContext)

        setContent {
            val prefs by container.preferencesStore.preferencesFlow.collectAsStateWithLifecycle(initialValue = UserPreferences())
            val p2 by container.phase2PreferencesStore.flow.collectAsStateWithLifecycle(initialValue = Phase2Preferences())
            val p3 by container.phase3PreferencesStore.flow.collectAsStateWithLifecycle(initialValue = Phase3Preferences())
            WidgetzTheme(
                themeMode = prefs.themeMode,
                useMaterialYou = prefs.useMaterialYou,
                reduceTransparency = prefs.reduceTransparency,
            ) {
                WidgetzLauncherHomeScreen(
                    container = container,
                    prefs = prefs,
                    phase2Prefs = p2,
                    phase3Prefs = p3,
                )
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun WidgetzLauncherHomeScreen(
    container: AppContainer,
    prefs: UserPreferences,
    phase2Prefs: Phase2Preferences,
    phase3Prefs: Phase3Preferences = Phase3Preferences(),
) {
    val context = LocalContext.current
    val tokens = MaterialTheme.widgetzTokens
    val scope = rememberCoroutineScope()
    val dotCounts by NotificationAccessBridge.dotCounts.collectAsStateWithLifecycle()
    val nowPlaying by NotificationAccessBridge.nowPlaying.collectAsStateWithLifecycle()
    val wallpapers by container.repository.observeWallpapers().collectAsStateWithLifecycle(initialValue = emptyList())
    val activeWall = wallpapers.firstOrNull { it.id == prefs.activeWallpaperId }

    var allApps by remember { mutableStateOf<List<DeviceAppInfo>>(emptyList()) }
    var weather by remember { mutableStateOf<WeatherForecast?>(null) }
    var drawerOpen by remember { mutableStateOf(false) }
    var drawerQuery by remember { mutableStateOf("") }
    var folderDialog by remember { mutableStateOf<Pair<String, List<DeviceAppInfo>>?>(null) }
    var longPressedApp by remember { mutableStateOf<DeviceAppInfo?>(null) }

    val glassConfig = remember(phase2Prefs) {
        GlassEffectConfig(
            preset = GlassPreset.fromKey(phase2Prefs.glassPresetKey),
            blurStrength = phase2Prefs.glassBlurStrength,
            transparency = phase2Prefs.glassTransparency,
            edgeHighlight = phase2Prefs.glassEdgeHighlight,
            refraction = phase2Prefs.glassRefraction,
            depth = phase2Prefs.glassDepth,
            motionShine = phase2Prefs.glassMotionShine,
        )
    }

    LaunchedEffect(Unit) {
        container.ensureSeeded()
        allApps = container.repository.loadLaunchableApps()
        weather = container.repository.getLatestCachedWeather()
    }

    val visibleApps = allApps.filterNot { it.packageName in phase2Prefs.launcherHiddenPackages }
    val dockApps = visibleApps.take(4)
    val folderGroup = visibleApps.drop(4).take(4)
    val smartFolders = remember(visibleApps, phase3Prefs.launcherSmartFolders) {
        if (phase3Prefs.launcherSmartFolders) {
            SmartFolderCategorizer.categorize(visibleApps).filterValues { it.isNotEmpty() }
        } else {
            emptyMap()
        }
    }
    val gridCols = phase2Prefs.launcherGridCols.coerceIn(4, 6)
    val pageApps = visibleApps.drop(8)
    val pageCount = ((pageApps.size.coerceAtLeast(1) - 1) / (gridCols * 2) + 1).coerceIn(1, 3)
    val pagerState = rememberPagerState(pageCount = { pageCount })

    val batteryPct = remember {
        val intent = context.registerReceiver(null, android.content.IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        val level = intent?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
        val scale = intent?.getIntExtra(BatteryManager.EXTRA_SCALE, 100) ?: 100
        if (level >= 0 && scale > 0) (level * 100) / scale else 0
    }
    val timeStr = SimpleDateFormat(if (prefs.timeFormat.key == "24h") "HH:mm" else "h:mm", Locale.getDefault()).format(Date())
    val dateStr = SimpleDateFormat("EEEE, d MMMM", Locale.getDefault()).format(Date())

    WidgetzBackdrop(gradientOverride = activeWall?.gradientColors) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(Unit) {
                    detectVerticalDragGestures { _, dragAmount ->
                        if (dragAmount < -35f) drawerOpen = true
                    }
                }
                .combinedClickable(
                    onClick = {},
                    onDoubleClick = { drawerOpen = !drawerOpen },
                ),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .padding(horizontal = WidgetzSpacing.Grid2, vertical = WidgetzSpacing.Grid2),
                verticalArrangement = Arrangement.SpaceBetween,
            ) {
                // Top hero clock + weather + battery + now playing (matching widgets.pdf p.5)
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text(timeStr, style = MaterialTheme.typography.displaySmall.copy(fontSize = MaterialTheme.typography.displaySmall.fontSize * 1.45f), color = Color.White, fontWeight = FontWeight.Bold)
                        Text(dateStr, style = MaterialTheme.typography.bodyLarge, color = Color.White.copy(alpha = 0.88f))
                    }

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        LiquidGlassPanel(config = glassConfig, reduceTransparency = prefs.reduceTransparency, modifier = Modifier.weight(1f)) {
                            Column(Modifier.padding(14.dp)) {
                                Text(
                                    text = weather?.let { WidgetzMath.formatTemperature(it.currentTempC, prefs.weatherUnit == WeatherUnit.CELSIUS) } ?: "26°",
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = Color.White,
                                )
                                Text(weather?.conditionLabel ?: "Tap app for weather", style = MaterialTheme.typography.labelMedium, color = Color.White.copy(alpha = 0.85f))
                            }
                        }
                        LiquidGlassPanel(config = glassConfig, reduceTransparency = prefs.reduceTransparency, modifier = Modifier.weight(1f)) {
                            Column(Modifier.padding(14.dp)) {
                                Text("$batteryPct%", style = MaterialTheme.typography.headlineSmall, color = Color.White)
                                Text("Battery", style = MaterialTheme.typography.labelMedium, color = Color.White.copy(alpha = 0.85f))
                            }
                        }
                    }

                    // Music bar powered by optional NotificationListenerService
                    LiquidGlassPanel(config = glassConfig, reduceTransparency = prefs.reduceTransparency, modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Column(Modifier.weight(1f)) {
                                Text(nowPlaying.title, style = MaterialTheme.typography.labelLarge, color = Color.White, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(nowPlaying.artist, style = MaterialTheme.typography.labelMedium, color = Color.White.copy(alpha = 0.80f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                            Row {
                                IconButton(onClick = { NotificationAccessBridge.sendMediaCommand(context, "prev") }) {
                                    Icon(Icons.Rounded.SkipPrevious, contentDescription = "Previous", tint = Color.White)
                                }
                                IconButton(onClick = { NotificationAccessBridge.sendMediaCommand(context, "play_pause") }) {
                                    Icon(if (nowPlaying.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow, contentDescription = "Play or pause", tint = Color.White)
                                }
                                IconButton(onClick = { NotificationAccessBridge.sendMediaCommand(context, "next") }) {
                                    Icon(Icons.Rounded.SkipNext, contentDescription = "Next", tint = Color.White)
                                }
                            }
                        }
                    }
                }

                // Multi-page app grid + smart/essentials folders
                HorizontalPager(state = pagerState, modifier = Modifier.weight(1f).fillMaxWidth()) { page ->
                    val chunkStart = page * (gridCols * 2)
                    val itemsOnPage = pageApps.drop(chunkStart).take(gridCols * 2)
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(gridCols),
                        contentPadding = PaddingValues(vertical = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.graphicsLayer {
                            val pageOffset = (pagerState.currentPage - page) + pagerState.currentPageOffsetFraction
                            val t = LauncherPageTransition.compute(
                                transitionKey = phase3Prefs.launcherTransitionKey,
                                pageOffset = pageOffset,
                                reducedMotion = tokens.reducedMotion,
                            )
                            scaleX = t.scale
                            scaleY = t.scale
                            alpha = t.alpha
                            translationX = size.width * t.translationXFactor
                        },
                    ) {
                        if (page == 0 && smartFolders.isNotEmpty()) {
                            items(smartFolders.entries.toList(), key = { "smart_folder_${it.key}" }) { (folderName, apps) ->
                                LauncherFolderTile(
                                    name = folderName,
                                    count = apps.size,
                                    onClick = { folderDialog = folderName to apps },
                                )
                            }
                        } else if (page == 0 && folderGroup.isNotEmpty()) {
                            item(key = "folder_essentials") {
                                LauncherFolderTile(
                                    name = "Essentials",
                                    count = folderGroup.size,
                                    onClick = { folderDialog = "Essentials" to folderGroup },
                                )
                            }
                        }
                        items(itemsOnPage, key = { it.packageName }) { app ->
                            LauncherAppTile(
                                app = app,
                                dotCount = if (phase2Prefs.launcherNotificationDots) dotCounts[app.packageName] ?: 0 else 0,
                                onClick = { launchApp(context, app.packageName) },
                                onLongClick = { if (!phase2Prefs.launcherLocked) longPressedApp = app },
                            )
                        }
                    }
                }

                // Bottom frosted dock + app drawer button
                LiquidGlassPanel(config = glassConfig, reduceTransparency = prefs.reduceTransparency, cornerRadius = 28.dp) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        dockApps.forEach { app ->
                            LauncherAppTile(
                                app = app,
                                dotCount = if (phase2Prefs.launcherNotificationDots) dotCounts[app.packageName] ?: 0 else 0,
                                showLabel = false,
                                onClick = { launchApp(context, app.packageName) },
                                onLongClick = { if (!phase2Prefs.launcherLocked) longPressedApp = app },
                            )
                        }
                        Box(
                            modifier = Modifier
                                .size(52.dp)
                                .clip(RoundedCornerShape(18.dp))
                                .background(WidgetzColors.Violet.copy(alpha = 0.72f))
                                .clickable { drawerOpen = true },
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(Icons.Rounded.Apps, contentDescription = "Open app drawer", tint = Color.White)
                        }
                    }
                }
            }

            // Lock indicator badge if layout locked
            if (phase2Prefs.launcherLocked) {
                Icon(
                    Icons.Rounded.Lock,
                    contentDescription = "Layout locked",
                    tint = Color.White.copy(alpha = 0.7f),
                    modifier = Modifier.align(Alignment.TopEnd).statusBarsPadding().padding(16.dp).size(18.dp),
                )
            }

            // A–Z searchable App Drawer overlay
            if (drawerOpen) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color(0xE8100E24))
                        .statusBarsPadding()
                        .navigationBarsPadding()
                        .padding(16.dp),
                ) {
                    Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("All apps", style = MaterialTheme.typography.headlineSmall, color = Color.White)
                            IconButton(onClick = { drawerOpen = false; drawerQuery = "" }) {
                                Icon(Icons.Rounded.Close, contentDescription = "Close drawer", tint = Color.White)
                            }
                        }
                        OutlinedTextField(
                            value = drawerQuery,
                            onValueChange = { drawerQuery = it },
                            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = Color.White) },
                            placeholder = { Text("Search A–Z apps", color = Color.White.copy(alpha = 0.7f)) },
                            singleLine = true,
                            shape = RoundedCornerShape(20.dp),
                            modifier = Modifier.fillMaxWidth(),
                        )
                        val drawerItems = visibleApps
                            .filter { drawerQuery.isBlank() || it.label.contains(drawerQuery.trim(), ignoreCase = true) }
                            .sortedBy { it.label.lowercase() }
                        LazyVerticalGrid(
                            columns = GridCells.Fixed(gridCols),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp),
                            modifier = Modifier.weight(1f),
                        ) {
                            items(drawerItems, key = { it.packageName }) { app ->
                                LauncherAppTile(
                                    app = app,
                                    dotCount = if (phase2Prefs.launcherNotificationDots) dotCounts[app.packageName] ?: 0 else 0,
                                    onClick = {
                                        launchApp(context, app.packageName)
                                        drawerOpen = false
                                    },
                                    onLongClick = { if (!phase2Prefs.launcherLocked) longPressedApp = app },
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    folderDialog?.let { (folderName, apps) ->
        AlertDialog(
            onDismissRequest = { folderDialog = null },
            title = { Text("$folderName (${apps.size})") },
            text = {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(3),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.height(92.dp * ((apps.size + 2) / 3).coerceIn(1, 3)),
                ) {
                    items(apps, key = { it.packageName }) { app ->
                        LauncherAppTile(
                            app = app,
                            dotCount = if (phase2Prefs.launcherNotificationDots) dotCounts[app.packageName] ?: 0 else 0,
                            onClick = { launchApp(context, app.packageName); folderDialog = null },
                            onLongClick = { if (!phase2Prefs.launcherLocked) longPressedApp = app },
                        )
                    }
                }
            },
            confirmButton = { TextButton(onClick = { folderDialog = null }) { Text("Close") } },
        )
    }

    longPressedApp?.let { target ->
        AlertDialog(
            onDismissRequest = { longPressedApp = null },
            title = { Text(target.label) },
            text = { Text("Hide this app from the launcher drawer? You can unhide it anytime in Studio → Launcher.") },
            confirmButton = {
                TextButton(onClick = {
                    val updated = phase2Prefs.launcherHiddenPackages + target.packageName
                    scope.launch { container.phase2PreferencesStore.setHiddenPackages(updated) }
                    longPressedApp = null
                }) {
                    Icon(Icons.Rounded.VisibilityOff, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Hide app")
                }
            },
            dismissButton = { TextButton(onClick = { longPressedApp = null }) { Text("Cancel") } },
        )
    }
}

@Composable
private fun LauncherFolderTile(
    name: String,
    count: Int,
    onClick: () -> Unit,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clickable(onClick = onClick)
            .padding(2.dp),
    ) {
        Box(
            modifier = Modifier
                .size(54.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(Color.White.copy(alpha = 0.18f))
                .border(1.dp, Color.White.copy(alpha = 0.30f), RoundedCornerShape(18.dp)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                Icons.Rounded.Folder,
                contentDescription = "$name folder with $count apps",
                tint = Color.White,
            )
        }
        Spacer(Modifier.height(4.dp))
        Text(
            text = name,
            style = MaterialTheme.typography.labelMedium,
            color = Color.White,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun LauncherAppTile(
    app: DeviceAppInfo,
    dotCount: Int,
    showLabel: Boolean = true,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .combinedClickable(onClick = onClick, onLongClick = onLongClick)
            .padding(2.dp),
    ) {
        Box(modifier = Modifier.size(54.dp)) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(18.dp))
                    .background(Color.White.copy(alpha = 0.20f))
                    .border(1.dp, Color.White.copy(alpha = 0.30f), RoundedCornerShape(18.dp)),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = app.label.firstOrNull()?.uppercase() ?: "A",
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                )
            }
            if (dotCount > 0) {
                Box(
                    modifier = Modifier
                        .size(12.dp)
                        .clip(CircleShape)
                        .background(WidgetzColors.Aqua)
                        .border(1.5.dp, Color.White, CircleShape)
                        .align(Alignment.TopEnd),
                )
            }
        }
        if (showLabel) {
            Spacer(Modifier.height(4.dp))
            Text(
                text = app.label,
                style = MaterialTheme.typography.labelMedium,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
            )
        }
    }
}

private fun launchApp(context: Context, packageName: String) {
    runCatching {
        context.packageManager.getLaunchIntentForPackage(packageName)?.let { context.startActivity(it) }
    }
}
