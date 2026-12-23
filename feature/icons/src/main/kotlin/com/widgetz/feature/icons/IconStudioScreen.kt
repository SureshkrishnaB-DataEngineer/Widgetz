package com.widgetz.feature.icons

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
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
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.ChatBubble
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.automirrored.rounded.StickyNote2
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.pm.ShortcutInfoCompat
import androidx.core.content.pm.ShortcutManagerCompat
import androidx.core.graphics.drawable.IconCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.widgetz.core.data.WidgetzRepository
import com.widgetz.core.designsystem.components.EmptyStateView
import com.widgetz.core.designsystem.components.LiquidGlassSurface
import com.widgetz.core.designsystem.theme.WidgetzColors
import com.widgetz.core.designsystem.theme.WidgetzSpacing
import com.widgetz.core.designsystem.theme.widgetzTokens
import com.widgetz.core.model.CustomIconOverride
import com.widgetz.core.model.DeviceAppInfo
import com.widgetz.core.model.IconPack
import com.widgetz.core.model.IconShape
import kotlinx.coroutines.launch
import java.util.UUID

private val IconColorChoices = listOf(0xFF5B4BE1, 0xFF19B5C9, 0xFFEC4899, 0xFFF59E0B, 0xFF10B981, 0xFF1E293B, 0xFFEDE9FE)

private fun symbolForKey(key: String): ImageVector = when {
    key.contains("phone", true) || key.contains("dial", true) -> Icons.Rounded.Phone
    key.contains("chat", true) || key.contains("mms", true) || key.contains("msg", true) -> Icons.Rounded.ChatBubble
    key.contains("cam", true) -> Icons.Rounded.CameraAlt
    key.contains("map", true) -> Icons.Rounded.Map
    key.contains("music", true) || key.contains("audio", true) -> Icons.Rounded.MusicNote
    key.contains("mail", true) -> Icons.Rounded.Email
    key.contains("clock", true) -> Icons.Rounded.Schedule
    key.contains("file", true) || key.contains("doc", true) -> Icons.Rounded.Folder
    key.contains("store", true) || key.contains("vend", true) -> Icons.Rounded.ShoppingBag
    key.contains("note", true) -> Icons.AutoMirrored.Rounded.StickyNote2
    key.contains("web", true) || key.contains("browser", true) || key.contains("chrome", true) -> Icons.Rounded.Language
    key.contains("photo", true) || key.contains("gallery", true) -> Icons.Rounded.Image
    else -> Icons.Rounded.Apps
}

/**
 * FR-201 to FR-203: Icon Studio, 6 ready-made packs, per-app override,
 * Custom Icon Maker, and shortcut apply flow with clear OS-limit disclosure.
 */
@Composable
fun IconStudioScreen(
    repository: WidgetzRepository,
    onShowMessage: (String) -> Unit,
) {
    val context = LocalContext.current
    val tokens = MaterialTheme.widgetzTokens
    val scope = rememberCoroutineScope()

    val packs by repository.observeIconPacks().collectAsStateWithLifecycle(initialValue = emptyList())
    val overrides by repository.observeIconOverrides().collectAsStateWithLifecycle(initialValue = emptyList())
    var apps by remember { mutableStateOf<List<DeviceAppInfo>>(emptyList()) }
    var searchQuery by remember { mutableStateOf("") }
    var selectedPack by remember { mutableStateOf<IconPack?>(null) }
    var globalShape by remember { mutableStateOf(IconShape.SQUIRCLE) }
    var globalScale by remember { mutableFloatStateOf(1.0f) }
    var showLabels by remember { mutableStateOf(true) }

    var editingApp by remember { mutableStateOf<DeviceAppInfo?>(null) }
    var applyDisclosureOpen by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        apps = repository.loadLaunchableApps()
    }
    LaunchedEffect(packs) {
        if (selectedPack == null && packs.isNotEmpty()) {
            selectedPack = packs.first()
            globalShape = packs.first().shape
        }
    }

    val filteredApps = apps.filter {
        searchQuery.isBlank() || it.label.contains(searchQuery.trim(), ignoreCase = true)
    }
    val overrideMap = overrides.associateBy { it.targetPackage }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(horizontal = WidgetzSpacing.Grid2)
            .padding(top = WidgetzSpacing.Grid2),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text("Icon Studio", style = MaterialTheme.typography.headlineSmall, color = tokens.onBackdrop)

        // Style chips switch the whole pack instantly
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            packs.forEach { pack ->
                val isSelected = selectedPack?.id == pack.id
                FilterChip(
                    selected = isSelected,
                    onClick = {
                        selectedPack = pack
                        globalShape = pack.shape
                    },
                    label = { Text(pack.style.label, style = MaterialTheme.typography.labelMedium) },
                    colors = FilterChipDefaults.filterChipColors(
                        containerColor = tokens.glassFill,
                        labelColor = tokens.onBackdropMuted,
                        selectedContainerColor = WidgetzColors.Violet,
                        selectedLabelColor = Color.White,
                    ),
                    border = FilterChipDefaults.filterChipBorder(
                        enabled = true,
                        selected = isSelected,
                        borderColor = tokens.glassBorder,
                        selectedBorderColor = Color.Transparent,
                    ),
                )
            }
        }

        // Search bar
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = { Text("Search apps & icons") },
            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
            singleLine = true,
            shape = RoundedCornerShape(20.dp),
            modifier = Modifier.fillMaxWidth(),
        )

        // Icon Grid (4 columns matching widgets.pdf p.4)
        Box(modifier = Modifier.weight(1f)) {
            if (filteredApps.isEmpty()) {
                EmptyStateView(
                    title = "No matching apps",
                    subtitle = "Clear your search to customize icons.",
                    actionLabel = "Clear search",
                    onAction = { searchQuery = "" },
                )
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(4),
                    contentPadding = PaddingValues(vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    items(filteredApps.take(40), key = { it.packageName }) { app ->
                        val custom = overrideMap[app.packageName]
                        val bg = Color(custom?.bgHex ?: selectedPack?.backgroundHex ?: 0xFF5B4BE1)
                        val tint = Color(custom?.glyphTintHex ?: selectedPack?.glyphTintHex ?: 0xFFFFFFFF)
                        val shape = custom?.shape ?: globalShape
                        val radius = when (shape) {
                            IconShape.CIRCLE -> 999.dp
                            IconShape.SQUIRCLE -> 18.dp
                            IconShape.ROUNDED_SQUARE -> 12.dp
                            IconShape.PEBBLE -> 22.dp
                        }
                        val labelText = custom?.customLabel ?: app.label
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.clickable { editingApp = app },
                        ) {
                            Box(
                                modifier = Modifier
                                    .size((56 * (custom?.sizeScale ?: globalScale).coerceIn(0.75f, 1.15f)).dp)
                                    .clip(RoundedCornerShape(radius))
                                    .background(bg)
                                    .border(
                                        width = if (custom != null) 2.dp else 1.dp,
                                        color = if (custom != null) WidgetzColors.Aqua else Color.White.copy(alpha = 0.28f),
                                        shape = RoundedCornerShape(radius),
                                    ),
                                contentAlignment = Alignment.Center,
                            ) {
                                if (custom?.photoUri != null) {
                                    AsyncImage(
                                        model = custom.photoUri,
                                        contentDescription = labelText,
                                        modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(radius)),
                                    )
                                } else {
                                    Icon(
                                        imageVector = symbolForKey(custom?.iconSymbolKey ?: app.label),
                                        contentDescription = labelText,
                                        tint = tint,
                                        modifier = Modifier.size(26.dp),
                                    )
                                }
                            }
                            if (showLabels) {
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = labelText,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = tokens.onBackdrop,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    textAlign = TextAlign.Center,
                                )
                            }
                        }
                    }
                }
            }
        }

        // Pack controls + Apply CTA (bottom card above tab bar)
        LiquidGlassSurface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 96.dp),
            cornerRadius = 24.dp,
            strong = true,
        ) {
            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("Shape: ${globalShape.label}", style = MaterialTheme.typography.labelLarge, color = tokens.onBackdrop)
                    Text("Size: ${(globalScale * 100).toInt()}%", style = MaterialTheme.typography.labelLarge, color = tokens.onBackdropMuted)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.horizontalScroll(rememberScrollState())) {
                    IconShape.entries.forEach { shape ->
                        FilterChip(
                            selected = globalShape == shape,
                            onClick = { globalShape = shape },
                            label = { Text(shape.label, style = MaterialTheme.typography.labelMedium) },
                        )
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text("Show labels", style = MaterialTheme.typography.bodyMedium, color = tokens.onBackdrop)
                    Switch(checked = showLabels, onCheckedChange = { showLabels = it })
                }
                Text(
                    text = "Method: Shortcut apply (launcher icon pack arrives in Phase 2)",
                    style = MaterialTheme.typography.labelMedium,
                    color = WidgetzColors.Aqua,
                )
                Button(
                    onClick = { applyDisclosureOpen = true },
                    modifier = Modifier.fillMaxWidth().height(WidgetzSpacing.MinTouchTarget),
                    shape = RoundedCornerShape(22.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = WidgetzColors.Ink),
                ) {
                    Text("Apply icon pack", style = MaterialTheme.typography.titleMedium)
                }
            }
        }
    }

    // Per-app Custom Icon Maker dialog (FR-203)
    editingApp?.let { target ->
        CustomIconMakerDialog(
            app = target,
            existing = overrideMap[target.packageName],
            defaultBgHex = selectedPack?.backgroundHex ?: 0xFF5B4BE1,
            defaultShape = globalShape,
            onDismiss = { editingApp = null },
            onSaveAndPin = { override, shouldPin ->
                scope.launch {
                    repository.saveIconOverride(override)
                    if (shouldPin) {
                        val ok = pinThemedShortcut(context, target, override)
                        onShowMessage(
                            if (ok) "Confirm shortcut placement on your home screen."
                            else "Saved custom icon (launcher does not allow shortcut pinning here).",
                        )
                    } else {
                        onShowMessage("Custom icon saved for ${override.customLabel}!")
                    }
                }
                editingApp = null
            },
        )
    }

    if (applyDisclosureOpen) {
        AlertDialog(
            onDismissRequest = { applyDisclosureOpen = false },
            title = { Text("Before you apply (Shortcut method)") },
            text = {
                Text(
                    "In Phase 1, Widgetz uses Android's shortcut method to style icons on your current launcher:\n\n" +
                        "• Shortcuts are added one by one (tap any icon to customize & pin).\n" +
                        "• Your original app icon stays intact.\n" +
                        "• Some phones add a small Widgetz badge on shortcuts.\n\n" +
                        "Full icon pack support inside our built-in launcher arrives in Phase 2.",
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    applyDisclosureOpen = false
                    val first = filteredApps.firstOrNull()
                    if (first != null) {
                        val ok = pinThemedShortcut(
                            context = context,
                            app = first,
                            override = overrideMap[first.packageName] ?: CustomIconOverride(
                                id = UUID.randomUUID().toString(),
                                packId = selectedPack?.id,
                                targetPackage = first.packageName,
                                targetActivity = first.activityName,
                                customLabel = first.label,
                                shape = globalShape,
                                bgHex = selectedPack?.backgroundHex ?: 0xFF5B4BE1,
                                glyphTintHex = selectedPack?.glyphTintHex ?: 0xFFFFFFFF,
                                sizeScale = globalScale,
                                showLabel = showLabels,
                            ),
                        )
                        onShowMessage(
                            if (ok) "Shortcut requested for ${first.label}. Tap any other icon to pin it too!"
                            else "Your launcher blocked shortcut pinning. Tap icons to design & save overrides.",
                        )
                    }
                }) { Text("Pin first icon") }
            },
            dismissButton = {
                TextButton(onClick = { applyDisclosureOpen = false }) { Text("Cancel") }
            },
        )
    }
}

@Composable
private fun CustomIconMakerDialog(
    app: DeviceAppInfo,
    existing: CustomIconOverride?,
    defaultBgHex: Long,
    defaultShape: IconShape,
    onDismiss: () -> Unit,
    onSaveAndPin: (CustomIconOverride, Boolean) -> Unit,
) {
    val context = LocalContext.current
    var label by remember { mutableStateOf(existing?.customLabel ?: app.label) }
    var bgHex by remember { mutableStateOf(existing?.bgHex ?: defaultBgHex) }
    var shape by remember { mutableStateOf(existing?.shape ?: defaultShape) }
    var scale by remember { mutableFloatStateOf(existing?.sizeScale ?: 1.0f) }
    var photoUri by remember { mutableStateOf(existing?.photoUri) }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            runCatching { context.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION) }
            photoUri = uri.toString()
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Customize ${app.label}") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = label,
                    onValueChange = { label = it },
                    label = { Text("Icon label") },
                    singleLine = true,
                )
                Text("Background colour", style = MaterialTheme.typography.labelMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.horizontalScroll(rememberScrollState())) {
                    IconColorChoices.forEach { hex ->
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(Color(hex))
                                .border(if (bgHex == hex) 3.dp else 1.dp, if (bgHex == hex) WidgetzColors.Aqua else Color.Gray, CircleShape)
                                .clickable { bgHex = hex },
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.horizontalScroll(rememberScrollState())) {
                    IconShape.entries.forEach { s ->
                        FilterChip(selected = shape == s, onClick = { shape = s }, label = { Text(s.label) })
                    }
                }
                Text("Size (${(scale * 100).toInt()}%)", style = MaterialTheme.typography.labelMedium)
                Slider(value = scale, onValueChange = { scale = it }, valueRange = 0.75f..1.15f)
                TextButton(onClick = { picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) }) {
                    Text(if (photoUri != null) "Change photo" else "Use custom photo")
                }
            }
        },
        confirmButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                TextButton(onClick = {
                    onSaveAndPin(
                        CustomIconOverride(
                            id = existing?.id ?: UUID.randomUUID().toString(),
                            targetPackage = app.packageName,
                            targetActivity = app.activityName,
                            customLabel = label.trim().ifBlank { app.label },
                            iconSymbolKey = app.label,
                            photoUri = photoUri,
                            shape = shape,
                            bgHex = bgHex,
                            sizeScale = scale,
                        ),
                        true,
                    )
                }) { Text("Save & pin") }
                TextButton(onClick = {
                    onSaveAndPin(
                        CustomIconOverride(
                            id = existing?.id ?: UUID.randomUUID().toString(),
                            targetPackage = app.packageName,
                            targetActivity = app.activityName,
                            customLabel = label.trim().ifBlank { app.label },
                            iconSymbolKey = app.label,
                            photoUri = photoUri,
                            shape = shape,
                            bgHex = bgHex,
                            sizeScale = scale,
                        ),
                        false,
                    )
                }) { Text("Save") }
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
    )
}

private fun pinThemedShortcut(
    context: Context,
    app: DeviceAppInfo,
    override: CustomIconOverride,
): Boolean {
    if (!ShortcutManagerCompat.isRequestPinShortcutSupported(context)) return false
    val launchIntent = context.packageManager.getLaunchIntentForPackage(app.packageName) ?: return false
    launchIntent.action = Intent.ACTION_VIEW
    val bitmap = renderShortcutBitmap(override)
    val shortcut = ShortcutInfoCompat.Builder(context, "widgetz_${app.packageName}")
        .setShortLabel(override.customLabel.take(24))
        .setLongLabel(override.customLabel)
        .setIcon(IconCompat.createWithBitmap(bitmap))
        .setIntent(launchIntent)
        .build()
    return ShortcutManagerCompat.requestPinShortcut(context, shortcut, null)
}

private fun renderShortcutBitmap(override: CustomIconOverride): Bitmap {
    val size = 192
    val bmp = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bmp)
    val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = override.bgHex.toInt() }
    val radius = when (override.shape) {
        IconShape.CIRCLE -> size / 2f
        IconShape.SQUIRCLE -> size * 0.28f
        IconShape.ROUNDED_SQUARE -> size * 0.18f
        IconShape.PEBBLE -> size * 0.36f
    }
    canvas.drawRoundRect(RectF(8f, 8f, size - 8f, size - 8f), radius, radius, bgPaint)
    val letterPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = override.glyphTintHex.toInt()
        textSize = 78f
        textAlign = Paint.Align.CENTER
        isFakeBoldText = true
    }
    val initial = override.customLabel.firstOrNull()?.uppercase() ?: "W"
    val y = size / 2f - (letterPaint.descent() + letterPaint.ascent()) / 2f
    canvas.drawText(initial, size / 2f, y, letterPaint)
    return bmp
}
