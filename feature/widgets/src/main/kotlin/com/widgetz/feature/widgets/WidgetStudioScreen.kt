package com.widgetz.feature.widgets

import android.Manifest
import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Redo
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.BookmarkAdd
import androidx.compose.material.icons.rounded.CheckBox
import androidx.compose.material.icons.rounded.CheckBoxOutlineBlank
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.widgetz.core.data.UndoRedoStack
import com.widgetz.core.data.WidgetzMath
import com.widgetz.core.data.WidgetzRepository
import com.widgetz.core.datastore.UserPreferencesStore
import com.widgetz.core.designsystem.components.LiquidGlassSurface
import com.widgetz.core.designsystem.theme.WidgetzColors
import com.widgetz.core.designsystem.theme.WidgetzSpacing
import com.widgetz.core.designsystem.theme.widgetzTokens
import com.widgetz.core.model.ClockStyle
import com.widgetz.core.model.NoteItemType
import com.widgetz.core.model.PhotoFrameShape
import com.widgetz.core.model.WeatherForecast
import com.widgetz.core.model.WidgetBackgroundStyle
import com.widgetz.core.model.WidgetConfig
import com.widgetz.core.model.WidgetSizePreset
import com.widgetz.core.model.WidgetType
import com.widgetz.core.permissions.PermissionHelper
import com.widgetz.feature.widgets.glance.WidgetRefreshScheduler
import com.widgetz.feature.widgets.glance.pinWidgetToHomeScreen
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val AccentSwatches = listOf(
    0xFFFFFFFF,
    0xFF19B5C9,
    0xFFF472B6,
    0xFFFBBF24,
    0xFF34D399,
    0xFF5B4BE1,
    0xFF17152F,
)

/**
 * FR-101 to FR-107: Widget Gallery & Widget Studio editor.
 * Matches widgets.pdf p.4: live preview on wallpaper, Style/Colour/Font/Actions tabs,
 * Blur/Opacity/Corner radius sliders, undo/redo/reset/save preset, Add to home screen.
 */
@Composable
fun WidgetStudioScreen(
    repository: WidgetzRepository,
    preferencesStore: UserPreferencesStore,
    onShowMessage: (String) -> Unit,
) {
    val context = LocalContext.current
    val tokens = MaterialTheme.widgetzTokens
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()

    val presets by repository.observeWidgetPresets().collectAsStateWithLifecycle(initialValue = emptyList())
    val notes by repository.observeNotesAndTodos().collectAsStateWithLifecycle(initialValue = emptyList())
    val prefs by preferencesStore.preferencesFlow.collectAsStateWithLifecycle(initialValue = com.widgetz.core.model.UserPreferences())

    val defaultConfig = remember { WidgetConfig() }
    val history = remember { UndoRedoStack(defaultConfig) }
    var config by remember { mutableStateOf(defaultConfig) }
    var historyTick by remember { mutableIntStateOf(0) } // trigger recomposition for canUndo/canRedo

    var selectedTab by remember { mutableStateOf("Style") }
    val editorTabs = listOf("Style", "Colour", "Font", "Actions")

    var weatherForecast by remember { mutableStateOf<WeatherForecast?>(null) }
    var weatherLoading by remember { mutableStateOf(false) }
    var weatherError by remember { mutableStateOf<String?>(null) }
    var cityInput by remember { mutableStateOf(prefs.defaultWeatherCity) }
    var newTodoInput by remember { mutableStateOf("") }
    var saveDialogOpen by remember { mutableStateOf(false) }
    var presetNameInput by remember { mutableStateOf("") }
    var pinFallbackDialog by remember { mutableStateOf(false) }
    var permissionRationale by remember { mutableStateOf<Pair<String, String>?>(null) }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { granted ->
        onShowMessage(if (granted) "Permission granted!" else "Permission skipped — widget still works in basic mode.")
    }

    val photoPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            val updated = config.copy(photoUris = listOf(uri.toString()))
            history.push(updated)
            config = updated
            historyTick++
            scope.launch {
                repository.saveUserWidgetPreset("Photo Widget", updated)
                WidgetRefreshScheduler.updateAllWidgets(context)
            }
            onShowMessage("Photo updated for Photos widget!")
        }
    }

    fun updateConfig(transform: (WidgetConfig) -> WidgetConfig) {
        val next = transform(config)
        history.push(next)
        config = next
        historyTick++
    }

    fun fetchWeather(force: Boolean) {
        scope.launch {
            weatherLoading = true
            weatherError = null
            repository.getWeatherByCity(cityInput.ifBlank { prefs.defaultWeatherCity }, forceRefresh = force)
                .onSuccess {
                    weatherForecast = it
                    preferencesStore.setDefaultWeatherCity(cityInput.ifBlank { prefs.defaultWeatherCity })
                    WidgetRefreshScheduler.updateAllWidgets(context)
                }
                .onFailure {
                    weatherError = it.message ?: "Could not load weather. Check connection."
                }
            weatherLoading = false
        }
    }

    LaunchedEffect(Unit) {
        weatherForecast = repository.getLatestCachedWeather()
        WidgetRefreshScheduler.schedule(context)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = WidgetzSpacing.Grid2)
            .padding(top = WidgetzSpacing.Grid2, bottom = 112.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // Header + Undo / Redo / Reset / Save
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text("Widget Studio", style = MaterialTheme.typography.headlineSmall, color = tokens.onBackdrop)
            Row(verticalAlignment = Alignment.CenterVertically) {
                @Suppress("UNUSED_EXPRESSION") historyTick
                IconButton(
                    onClick = { config = history.undo(); historyTick++ },
                    enabled = history.canUndo,
                    modifier = Modifier.size(WidgetzSpacing.MinTouchTarget),
                ) {
                    Icon(
                        Icons.AutoMirrored.Rounded.Undo,
                        contentDescription = "Undo",
                        tint = if (history.canUndo) tokens.onBackdrop else tokens.onBackdropMuted.copy(alpha = 0.4f),
                    )
                }
                IconButton(
                    onClick = { config = history.redo(); historyTick++ },
                    enabled = history.canRedo,
                    modifier = Modifier.size(WidgetzSpacing.MinTouchTarget),
                ) {
                    Icon(
                        Icons.AutoMirrored.Rounded.Redo,
                        contentDescription = "Redo",
                        tint = if (history.canRedo) tokens.onBackdrop else tokens.onBackdropMuted.copy(alpha = 0.4f),
                    )
                }
                IconButton(
                    onClick = {
                        val resetCfg = defaultConfig.copy(widgetTypeKey = config.widgetTypeKey)
                        history.resetTo(resetCfg)
                        config = resetCfg
                        historyTick++
                    },
                    modifier = Modifier.size(WidgetzSpacing.MinTouchTarget),
                ) {
                    Icon(Icons.Rounded.RestartAlt, contentDescription = "Reset", tint = tokens.onBackdrop)
                }
                IconButton(
                    onClick = { saveDialogOpen = true },
                    modifier = Modifier.size(WidgetzSpacing.MinTouchTarget),
                ) {
                    Icon(Icons.Rounded.BookmarkAdd, contentDescription = "Save preset", tint = tokens.onBackdrop)
                }
            }
        }

        // Widget type gallery strip
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            WidgetType.entries.forEach { type ->
                val selected = config.widgetType == type
                FilterChip(
                    selected = selected,
                    onClick = { updateConfig { it.copy(widgetTypeKey = type.key) } },
                    label = { Text(type.label, style = MaterialTheme.typography.labelMedium) },
                    colors = FilterChipDefaults.filterChipColors(
                        containerColor = tokens.glassFill,
                        labelColor = tokens.onBackdropMuted,
                        selectedContainerColor = WidgetzColors.Violet,
                        selectedLabelColor = Color.White,
                    ),
                    border = FilterChipDefaults.filterChipBorder(
                        enabled = true,
                        selected = selected,
                        borderColor = tokens.glassBorder,
                        selectedBorderColor = Color.Transparent,
                    ),
                )
            }
        }

        // Live preview card over wallpaper
        WidgetLivePreview(
            config = config,
            weather = weatherForecast,
            notes = notes,
            reduceTransparency = prefs.reduceTransparency,
        )

        // Contextual quick controls based on selected widget type
        when (config.widgetType) {
            WidgetType.WEATHER -> {
                LiquidGlassSurface(cornerRadius = 20.dp) {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Weather source (Open-Meteo, free)", style = MaterialTheme.typography.labelMedium, color = tokens.onBackdropMuted)
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = cityInput,
                                onValueChange = { cityInput = it },
                                label = { Text("City") },
                                singleLine = true,
                                modifier = Modifier.weight(1f),
                            )
                            IconButton(onClick = { fetchWeather(true) }, modifier = Modifier.size(WidgetzSpacing.MinTouchTarget)) {
                                Icon(Icons.Rounded.Refresh, contentDescription = "Refresh weather", tint = WidgetzColors.Aqua)
                            }
                        }
                        if (weatherLoading) Text("Fetching forecast...", style = MaterialTheme.typography.labelMedium, color = tokens.onBackdropMuted)
                        weatherError?.let { Text(it, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.error) }
                        if (!PermissionHelper.hasPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION)) {
                            TextButton(onClick = {
                                permissionRationale = Manifest.permission.ACCESS_COARSE_LOCATION to
                                    "Approximate location lets the Weather widget update automatically as you travel. Typing a city always works without this."
                            }) {
                                Text("Use approximate location (optional)", color = WidgetzColors.Aqua)
                            }
                        }
                    }
                }
            }
            WidgetType.CALENDAR -> {
                if (!PermissionHelper.hasPermission(context, Manifest.permission.READ_CALENDAR)) {
                    LiquidGlassSurface(cornerRadius = 20.dp) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text("Grant Calendar to show next events", style = MaterialTheme.typography.bodyMedium, color = tokens.onBackdrop, modifier = Modifier.weight(1f))
                            TextButton(onClick = {
                                permissionRationale = Manifest.permission.READ_CALENDAR to
                                    "Calendar access displays your upcoming event title and time inside the Date & Calendar widget."
                            }) {
                                Text("Allow", color = WidgetzColors.Aqua)
                            }
                        }
                    }
                }
            }
            WidgetType.PHOTOS -> {
                OutlinedButton(
                    onClick = { photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                    modifier = Modifier.fillMaxWidth().height(WidgetzSpacing.MinTouchTarget),
                    border = BorderStroke(1.dp, tokens.glassBorder),
                ) {
                    Icon(Icons.Rounded.PhotoLibrary, contentDescription = null, tint = tokens.onBackdrop)
                    Spacer(Modifier.width(8.dp))
                    Text("Choose photo (Photo Picker)", color = tokens.onBackdrop)
                }
            }
            WidgetType.NOTES -> {
                LiquidGlassSurface(cornerRadius = 20.dp) {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Checklist items", style = MaterialTheme.typography.labelMedium, color = tokens.onBackdropMuted)
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = newTodoInput,
                                onValueChange = { newTodoInput = it },
                                placeholder = { Text("Add to-do item") },
                                singleLine = true,
                                modifier = Modifier.weight(1f),
                            )
                            IconButton(
                                onClick = {
                                    val text = newTodoInput.trim()
                                    if (text.isNotEmpty()) {
                                        scope.launch {
                                            repository.addNoteTodoItem(NoteItemType.TODO, text)
                                            WidgetRefreshScheduler.updateAllWidgets(context)
                                        }
                                        newTodoInput = ""
                                    }
                                },
                                modifier = Modifier.size(WidgetzSpacing.MinTouchTarget),
                            ) {
                                Icon(Icons.Rounded.Add, contentDescription = "Add item", tint = WidgetzColors.Aqua)
                            }
                        }
                        notes.filter { it.itemType == NoteItemType.TODO }.take(4).forEach { item ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Row(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clickable {
                                            scope.launch {
                                                repository.toggleTodoChecked(item.id, !item.isChecked)
                                                WidgetRefreshScheduler.updateAllWidgets(context)
                                            }
                                        },
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Icon(
                                        imageVector = if (item.isChecked) Icons.Rounded.CheckBox else Icons.Rounded.CheckBoxOutlineBlank,
                                        contentDescription = null,
                                        tint = if (item.isChecked) WidgetzColors.Aqua else tokens.onBackdropMuted,
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        text = item.title,
                                        style = MaterialTheme.typography.bodyMedium,
                                        textDecoration = if (item.isChecked) TextDecoration.LineThrough else TextDecoration.None,
                                        color = tokens.onBackdrop,
                                    )
                                }
                                IconButton(onClick = {
                                    scope.launch {
                                        repository.deleteNoteTodoItem(item.id)
                                        WidgetRefreshScheduler.updateAllWidgets(context)
                                    }
                                }) {
                                    Icon(Icons.Rounded.Delete, contentDescription = "Delete", tint = tokens.onBackdropMuted, modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }
                }
            }
            else -> Unit
        }

        // Bottom-sheet-style editor panel (Style / Colour / Font / Actions)
        LiquidGlassSurface(cornerRadius = 24.dp, strong = true) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                    editorTabs.forEach { tab ->
                        val active = selectedTab == tab
                        Column(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { selectedTab = tab }
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Text(
                                text = tab,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (active) tokens.onBackdrop else tokens.onBackdropMuted,
                                fontWeight = if (active) FontWeight.Bold else FontWeight.Normal,
                            )
                            if (active) {
                                Spacer(Modifier.height(4.dp))
                                Box(Modifier.width(24.dp).height(3.dp).clip(CircleShape).background(WidgetzColors.Aqua))
                            }
                        }
                    }
                }

                when (selectedTab) {
                    "Style" -> {
                        Text("Size preset", style = MaterialTheme.typography.labelMedium, color = tokens.onBackdropMuted)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.horizontalScroll(rememberScrollState())) {
                            WidgetSizePreset.entries.forEach { size ->
                                FilterChip(
                                    selected = config.sizePreset == size,
                                    onClick = { updateConfig { it.copy(sizeKey = size.key) } },
                                    label = { Text(size.label) },
                                )
                            }
                        }
                        if (config.widgetType == WidgetType.CLOCK) {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                ClockStyle.entries.forEach { style ->
                                    FilterChip(
                                        selected = config.clockStyle == style,
                                        onClick = { updateConfig { it.copy(clockStyle = style) } },
                                        label = { Text(style.label) },
                                    )
                                }
                            }
                        }
                        if (config.widgetType == WidgetType.PHOTOS) {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.horizontalScroll(rememberScrollState())) {
                                PhotoFrameShape.entries.forEach { frame ->
                                    FilterChip(
                                        selected = config.photoFrameShape == frame,
                                        onClick = { updateConfig { it.copy(photoFrameShape = frame) } },
                                        label = { Text(frame.label) },
                                    )
                                }
                            }
                        }
                        LabeledSlider("Blur (simulated in widgets)", config.blurStrength, 0f..1f) { v ->
                            updateConfig { it.copy(blurStrength = v) }
                        }
                        LabeledSlider("Opacity", config.opacity, 0.2f..1f) { v ->
                            updateConfig { it.copy(opacity = v) }
                        }
                        LabeledSlider("Corner radius (${config.cornerRadiusDp} dp)", config.cornerRadiusDp.toFloat(), 12f..32f) { v ->
                            updateConfig { it.copy(cornerRadiusDp = v.toInt()) }
                        }
                    }
                    "Colour" -> {
                        Text("Background mode", style = MaterialTheme.typography.labelMedium, color = tokens.onBackdropMuted)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.horizontalScroll(rememberScrollState())) {
                            WidgetBackgroundStyle.entries.forEach { bg ->
                                FilterChip(
                                    selected = config.backgroundStyle == bg,
                                    onClick = { updateConfig { it.copy(backgroundStyle = bg) } },
                                    label = { Text(bg.label) },
                                )
                            }
                        }
                        Text("Accent colour", style = MaterialTheme.typography.labelMedium, color = tokens.onBackdropMuted)
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.horizontalScroll(rememberScrollState())) {
                            AccentSwatches.forEach { hex ->
                                val selected = config.accentColorHex == hex
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(CircleShape)
                                        .background(Color(hex))
                                        .border(if (selected) 3.dp else 1.dp, if (selected) Color.White else Color.White.copy(alpha = 0.3f), CircleShape)
                                        .clickable { updateConfig { it.copy(accentColorHex = hex) } },
                                )
                            }
                        }
                    }
                    "Font" -> {
                        val families = listOf("sans" to "Clean Sans", "serif" to "Editorial", "mono" to "Mono")
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            families.forEach { (key, label) ->
                                FilterChip(
                                    selected = config.fontFamily == key,
                                    onClick = { updateConfig { it.copy(fontFamily = key) } },
                                    label = { Text(label) },
                                )
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text("24-hour clock format", style = MaterialTheme.typography.bodyMedium, color = tokens.onBackdrop)
                            Switch(checked = config.use24Hour, onCheckedChange = { v -> updateConfig { it.copy(use24Hour = v) } })
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text("Use Celsius (°C)", style = MaterialTheme.typography.bodyMedium, color = tokens.onBackdrop)
                            Switch(checked = config.useCelsius, onCheckedChange = { v -> updateConfig { it.copy(useCelsius = v) } })
                        }
                    }
                    "Actions" -> {
                        val actions = listOf("open_app" to "Open Widgetz", "refresh" to "Refresh data")
                        actions.forEach { (key, label) ->
                            FilterChip(
                                selected = config.tapAction == key,
                                onClick = { updateConfig { it.copy(tapAction = key) } },
                                label = { Text("Tap action: $label") },
                            )
                        }
                        Text(
                            text = "Note: Android updates background widgets every ~15–60 min depending on battery optimization.",
                            style = MaterialTheme.typography.labelMedium,
                            color = tokens.onBackdropMuted,
                        )
                    }
                }

                Spacer(Modifier.height(4.dp))
                Button(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        scope.launch {
                            repository.saveUserWidgetPreset("Active ${config.widgetType.label}", config)
                            WidgetRefreshScheduler.updateAllWidgets(context)
                        }
                        val requested = pinWidgetToHomeScreen(context, config.widgetTypeKey)
                        if (requested) {
                            onShowMessage("Confirm placement on your home screen.")
                        } else {
                            pinFallbackDialog = true
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(WidgetzSpacing.MinTouchTarget + 4.dp),
                    shape = RoundedCornerShape(24.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = WidgetzColors.Ink),
                ) {
                    Text("Add to home screen", style = MaterialTheme.typography.titleMedium)
                }
            }
        }

        // Saved presets strip
        if (presets.isNotEmpty()) {
            Text("Presets", style = MaterialTheme.typography.titleMedium, color = tokens.onBackdrop)
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                presets.take(10).forEach { preset ->
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = tokens.glassFill,
                        border = BorderStroke(1.dp, tokens.glassBorder),
                        modifier = Modifier.clickable {
                            history.push(preset.config)
                            config = preset.config
                            historyTick++
                        },
                    ) {
                        Column(Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                            Text(preset.name, style = MaterialTheme.typography.labelLarge, color = tokens.onBackdrop)
                            Text("${preset.widgetType.label} • ${preset.sizePreset.label}", style = MaterialTheme.typography.labelMedium, color = tokens.onBackdropMuted)
                        }
                    }
                }
            }
        }
    }

    if (saveDialogOpen) {
        AlertDialog(
            onDismissRequest = { saveDialogOpen = false },
            title = { Text("Save widget preset") },
            text = {
                OutlinedTextField(
                    value = presetNameInput,
                    onValueChange = { presetNameInput = it },
                    placeholder = { Text("e.g., Violet Morning Clock") },
                    singleLine = true,
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    scope.launch {
                        repository.saveUserWidgetPreset(presetNameInput, config)
                        onShowMessage("Preset saved!")
                    }
                    presetNameInput = ""
                    saveDialogOpen = false
                }) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { saveDialogOpen = false }) { Text("Cancel") }
            },
        )
    }

    if (pinFallbackDialog) {
        AlertDialog(
            onDismissRequest = { pinFallbackDialog = false },
            title = { Text("Add widget manually") },
            text = { Text("Your launcher doesn't support one-tap pinning. Long-press your home screen → Widgets → Widgetz → pick ${config.widgetType.label}.") },
            confirmButton = { TextButton(onClick = { pinFallbackDialog = false }) { Text("Got it") } },
        )
    }

    permissionRationale?.let { (perm, rationale) ->
        AlertDialog(
            onDismissRequest = { permissionRationale = null },
            title = { Text("Why we ask for this") },
            text = { Text(rationale) },
            confirmButton = {
                TextButton(onClick = {
                    permissionRationale = null
                    permissionLauncher.launch(perm)
                }) { Text("Continue") }
            },
            dismissButton = {
                TextButton(onClick = { permissionRationale = null }) { Text("Not now") }
            },
        )
    }
}

@Composable
private fun WidgetLivePreview(
    config: WidgetConfig,
    weather: WeatherForecast?,
    notes: List<com.widgetz.core.model.NoteTodoItem>,
    reduceTransparency: Boolean,
) {
    val alpha = if (reduceTransparency) 1f else config.opacity.coerceIn(0.25f, 1f)
    val bgBrush = when (config.backgroundStyle) {
        WidgetBackgroundStyle.SOLID -> Brush.linearGradient(listOf(Color(config.backgroundHex), Color(config.backgroundHex)))
        WidgetBackgroundStyle.GRADIENT -> Brush.linearGradient(listOf(Color(config.accentColorHex).copy(alpha = alpha), Color(config.gradientEndHex).copy(alpha = alpha)))
        WidgetBackgroundStyle.SIMULATED_GLASS, WidgetBackgroundStyle.PHOTO ->
            Brush.linearGradient(listOf(Color.White.copy(alpha = 0.22f * alpha), Color(config.accentColorHex).copy(alpha = 0.45f * alpha)))
    }
    val fontFamily = when (config.fontFamily) {
        "serif" -> FontFamily.Serif
        "mono" -> FontFamily.Monospace
        else -> FontFamily.SansSerif
    }
    val nowTime = SimpleDateFormat(if (config.use24Hour) "HH:mm" else "h:mm", Locale.getDefault()).format(Date())
    val nowDate = SimpleDateFormat("EEE, d MMM", Locale.getDefault()).format(Date())

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(168.dp)
            .clip(RoundedCornerShape(config.cornerRadiusDp.dp))
            .background(bgBrush)
            .border(1.dp, Color.White.copy(alpha = 0.32f), RoundedCornerShape(config.cornerRadiusDp.dp))
            .padding(config.paddingDp.dp),
        contentAlignment = Alignment.Center,
    ) {
        when (config.widgetType) {
            WidgetType.CLOCK -> {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = if (config.clockStyle == ClockStyle.ANALOG) "◯  $nowTime" else nowTime,
                        style = MaterialTheme.typography.displaySmall.copy(fontFamily = fontFamily),
                        color = Color.White,
                    )
                    Text(
                        text = "$nowDate • Live preview",
                        style = MaterialTheme.typography.labelMedium.copy(fontFamily = fontFamily),
                        color = Color.White.copy(alpha = 0.85f),
                    )
                }
            }
            WidgetType.CALENDAR -> {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(SimpleDateFormat("EEEE", Locale.getDefault()).format(Date()).uppercase(), style = MaterialTheme.typography.labelMedium, color = WidgetzColors.Aqua)
                    Text(SimpleDateFormat("d MMMM yyyy", Locale.getDefault()).format(Date()), style = MaterialTheme.typography.headlineSmall.copy(fontFamily = fontFamily), color = Color.White)
                    Text("Live preview • events appear when permitted", style = MaterialTheme.typography.labelMedium, color = Color.White.copy(alpha = 0.82f))
                }
            }
            WidgetType.WEATHER -> {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(weather?.displayName ?: config.cityQuery, style = MaterialTheme.typography.labelMedium, color = WidgetzColors.Aqua)
                    Text(
                        text = weather?.let { WidgetzMath.formatTemperature(it.currentTempC, config.useCelsius) } ?: "26°${if (config.useCelsius) "C" else "F"}",
                        style = MaterialTheme.typography.displaySmall.copy(fontFamily = fontFamily),
                        color = Color.White,
                    )
                    Text(
                        text = weather?.conditionLabel ?: "Tap refresh to fetch Open-Meteo",
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White.copy(alpha = 0.85f),
                    )
                }
            }
            WidgetType.BATTERY -> {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("BATTERY & STORAGE", style = MaterialTheme.typography.labelMedium, color = WidgetzColors.Aqua)
                    Text("78%  •  42 GB", style = MaterialTheme.typography.headlineSmall.copy(fontFamily = fontFamily), color = Color.White)
                    Text("Live reading shown on home screen", style = MaterialTheme.typography.labelMedium, color = Color.White.copy(alpha = 0.82f))
                }
            }
            WidgetType.PHOTOS -> {
                val uri = config.photoUris.firstOrNull()
                if (uri != null) {
                    AsyncImage(
                        model = uri,
                        contentDescription = "Chosen photo preview",
                        modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(if (config.photoFrameShape == PhotoFrameShape.CIRCLE) 999.dp else 18.dp)),
                    )
                } else {
                    Text("Choose a photo to preview your ${config.photoFrameShape.label} frame", color = Color.White, style = MaterialTheme.typography.bodyMedium)
                }
            }
            WidgetType.NOTES -> {
                Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    val countdown = notes.firstOrNull { it.itemType == NoteItemType.COUNTDOWN && it.targetDateEpochMs != null }
                    Text(
                        text = countdown?.let { "${it.title}: ${WidgetzMath.daysUntil(it.targetDateEpochMs!!)} days left" } ?: "Notes & To-Do",
                        style = MaterialTheme.typography.labelMedium,
                        color = WidgetzColors.Aqua,
                    )
                    notes.filter { it.itemType == NoteItemType.TODO }.take(3).forEach {
                        Text("${if (it.isChecked) "✓" else "○"} ${it.title}", color = Color.White, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }
    }
}

@Composable
private fun LabeledSlider(
    label: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    onValueChange: (Float) -> Unit,
) {
    val tokens = MaterialTheme.widgetzTokens
    Column {
        Text(label, style = MaterialTheme.typography.labelMedium, color = tokens.onBackdropMuted)
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = range,
            colors = SliderDefaults.colors(
                thumbColor = Color.White,
                activeTrackColor = WidgetzColors.Aqua,
                inactiveTrackColor = Color.White.copy(alpha = 0.25f),
            ),
        )
    }
}
