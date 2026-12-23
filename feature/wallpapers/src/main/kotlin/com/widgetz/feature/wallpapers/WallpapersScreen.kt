package com.widgetz.feature.wallpapers

import androidx.compose.foundation.background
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
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.widgetz.core.data.WidgetzRepository
import com.widgetz.core.datastore.UserPreferencesStore
import com.widgetz.core.designsystem.components.EmptyStateView
import com.widgetz.core.designsystem.components.LoadingStateView
import com.widgetz.core.designsystem.theme.WidgetzColors
import com.widgetz.core.designsystem.theme.WidgetzSpacing
import com.widgetz.core.designsystem.theme.widgetzTokens
import com.widgetz.core.model.ThemePreset
import com.widgetz.core.model.WallpaperItem
import com.widgetz.core.restore.ProceduralWallpaperRenderer
import com.widgetz.core.restore.RestoreManager
import com.widgetz.core.restore.WallpaperTarget
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * FR-301: Static wallpapers gallery (categories, favourites, preview, apply Home/Lock/Both).
 * All Phase 1 wallpapers are original procedurally-rendered zero-cost artwork.
 */
@Composable
fun WallpapersScreen(
    repository: WidgetzRepository,
    preferencesStore: UserPreferencesStore,
    phase2Store: com.widgetz.core.datastore.Phase2PreferencesStore,
    restoreManager: RestoreManager,
    onShowMessage: (String) -> Unit,
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val tokens = MaterialTheme.widgetzTokens
    val scope = rememberCoroutineScope()
    val wallpapers by repository.observeWallpapers().collectAsStateWithLifecycle(initialValue = null)
    val p2 by phase2Store.flow.collectAsStateWithLifecycle(initialValue = com.widgetz.core.datastore.Phase2Preferences())

    var selectedCategory by remember { mutableStateOf("All") }
    var previewItem by remember { mutableStateOf<WallpaperItem?>(null) }
    var isApplying by remember { mutableStateOf(false) }
    val categories = listOf("All", "Glass", "Minimal", "Pastel", "Neon", "Nature", "Saved")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding(),
    ) {
        Text(
            text = "Walls",
            style = MaterialTheme.typography.displaySmall,
            color = tokens.onBackdrop,
            modifier = Modifier.padding(horizontal = WidgetzSpacing.Grid2, vertical = WidgetzSpacing.Grid2),
        )

        // Phase 2: Live Parallax & Auto-Changing Wallpapers (FR-303, FR-304)
        com.widgetz.core.designsystem.components.LiquidGlassSurface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = WidgetzSpacing.Grid2)
                .padding(bottom = 10.dp),
            cornerRadius = 20.dp,
        ) {
            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(Modifier.weight(1f)) {
                        Text("Aurora Parallax (Live)", style = MaterialTheme.typography.titleMedium, color = tokens.onBackdrop)
                        Text("Reacts gently to tilt; pauses when hidden", style = MaterialTheme.typography.labelMedium, color = tokens.onBackdropMuted)
                    }
                    TextButton(onClick = {
                        runCatching { context.startActivity(WidgetzLiveWallpaperService.openLiveWallpaperPickerIntent(context)) }
                            .onFailure { onShowMessage("Live wallpaper picker not supported on this device.") }
                    }) { Text("Set live", color = WidgetzColors.Aqua) }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(Modifier.weight(1f)) {
                        Text("Auto-change wallpaper", style = MaterialTheme.typography.bodyMedium, color = tokens.onBackdrop)
                        Text("Rotates by time of day (every ${p2.autoWallpaperIntervalHours}h)", style = MaterialTheme.typography.labelMedium, color = tokens.onBackdropMuted)
                    }
                    androidx.compose.material3.Switch(
                        checked = p2.autoWallpaperEnabled,
                        onCheckedChange = { enabled ->
                            scope.launch { phase2Store.setAutoWallpaper(enabled, p2.autoWallpaperIntervalHours) }
                            AutoWallpaperWorker.updateSchedule(context, enabled, p2.autoWallpaperIntervalHours)
                            onShowMessage(if (enabled) "Auto-changing wallpaper enabled." else "Auto-changing wallpaper paused.")
                        },
                    )
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = WidgetzSpacing.Grid2),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            categories.forEach { cat ->
                val selected = cat == selectedCategory
                FilterChip(
                    selected = selected,
                    onClick = { selectedCategory = cat },
                    label = { Text(cat, style = MaterialTheme.typography.labelMedium) },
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

        val loaded = wallpapers
        if (loaded == null) {
            LoadingStateView("Loading wallpapers...")
        } else {
            val filtered = loaded.filter { item ->
                when (selectedCategory) {
                    "All" -> true
                    "Saved" -> item.isFavourite
                    else -> item.category.equals(selectedCategory, ignoreCase = true)
                }
            }
            if (filtered.isEmpty()) {
                Box(Modifier.padding(WidgetzSpacing.Grid2)) {
                    EmptyStateView(
                        title = "No saved wallpapers",
                        subtitle = "Tap the heart icon on any wallpaper to keep it here.",
                        actionLabel = "Show all",
                        onAction = { selectedCategory = "All" },
                    )
                }
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    contentPadding = PaddingValues(start = WidgetzSpacing.Grid2, end = WidgetzSpacing.Grid2, top = 12.dp, bottom = 104.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    items(filtered, key = { it.id }) { item ->
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(220.dp)
                                .clip(RoundedCornerShape(24.dp))
                                .background(Brush.verticalGradient(item.gradientColors.map { Color(it) }))
                                .clickable { previewItem = item }
                                .padding(12.dp),
                        ) {
                            IconButton(
                                onClick = {
                                    scope.launch { repository.setWallpaperFavourite(item.id, !item.isFavourite) }
                                },
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(Color.Black.copy(alpha = 0.25f)),
                            ) {
                                Icon(
                                    imageVector = if (item.isFavourite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                    contentDescription = "Save wallpaper",
                                    tint = Color.White,
                                )
                            }
                            Column(modifier = Modifier.align(Alignment.BottomStart)) {
                                Text(item.title, style = MaterialTheme.typography.titleMedium, color = Color.White)
                                Text(item.category, style = MaterialTheme.typography.labelMedium, color = Color.White.copy(alpha = 0.85f))
                            }
                        }
                    }
                }
            }
        }
    }

    previewItem?.let { item ->
        AlertDialog(
            onDismissRequest = { if (!isApplying) previewItem = null },
            title = { Text("Apply ${item.title}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(160.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .background(Brush.verticalGradient(item.gradientColors.map { Color(it) })),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text("10:24", style = MaterialTheme.typography.displaySmall, color = Color.White)
                    }
                    Text(
                        "Your current appearance & accessible wallpaper are backed up first so you can undo anytime.",
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    WallpaperTarget.entries.forEach { target ->
                        Button(
                            enabled = !isApplying,
                            onClick = {
                                isApplying = true
                                scope.launch {
                                    restoreManager.captureSnapshot("Before ${item.title}", listOf("wallpaper"))
                                    val bmp = withContext(Dispatchers.Default) {
                                        ProceduralWallpaperRenderer.renderBitmap(item)
                                    }
                                    val res = restoreManager.applyBitmapWallpaper(bmp, target)
                                    bmp.recycle()
                                    if (res.isSuccess) {
                                        preferencesStore.setActiveWallpaperId(item.id)
                                        onShowMessage("${item.title} applied to ${target.label}.")
                                    } else {
                                        onShowMessage("Could not set wallpaper: ${res.exceptionOrNull()?.message}")
                                    }
                                    isApplying = false
                                    previewItem = null
                                }
                            },
                            modifier = Modifier.fillMaxWidth().height(WidgetzSpacing.MinTouchTarget),
                            colors = ButtonDefaults.buttonColors(containerColor = WidgetzColors.Violet, contentColor = Color.White),
                        ) {
                            Text("Set for ${target.label}")
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(enabled = !isApplying, onClick = { previewItem = null }) { Text("Cancel") }
            },
        )
    }
}

/**
 * FR-302: One-Tap Bundled Theme guided apply checklist dialog.
 * Android requires explicit user confirmation for widgets & shortcuts, so we walk users cleanly through each step.
 */
@Composable
fun ThemeApplyChecklistDialog(
    theme: ThemePreset,
    wallpapers: List<WallpaperItem>,
    preferencesStore: UserPreferencesStore,
    restoreManager: RestoreManager,
    onDismiss: () -> Unit,
    onGoToWidgets: () -> Unit,
    onGoToIcons: () -> Unit,
    onShowMessage: (String) -> Unit,
) {
    val scope = rememberCoroutineScope()
    var wallpaperDone by remember { mutableStateOf(false) }
    var busy by remember { mutableStateOf(false) }
    val matchingWall = wallpapers.firstOrNull { it.id == theme.wallpaperId } ?: wallpapers.firstOrNull()

    AlertDialog(
        onDismissRequest = { if (!busy) onDismiss() },
        title = { Text("Apply ${theme.name}") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    "Android asks you to confirm home-screen widgets and icon shortcuts. Follow this quick checklist:",
                    style = MaterialTheme.typography.bodyMedium,
                )
                ChecklistRow(
                    done = wallpaperDone,
                    title = "1. Apply matching wallpaper",
                    actionLabel = if (busy) "Applying..." else if (wallpaperDone) "Done" else "Apply",
                    enabled = !busy && matchingWall != null,
                    onClick = {
                        val wall = matchingWall ?: return@ChecklistRow
                        busy = true
                        scope.launch {
                            restoreManager.captureSnapshot("Before ${theme.name}", listOf("theme", "wallpaper"))
                            val bmp = withContext(Dispatchers.Default) { ProceduralWallpaperRenderer.renderBitmap(wall) }
                            val result = restoreManager.applyBitmapWallpaper(bmp, WallpaperTarget.BOTH)
                            bmp.recycle()
                            preferencesStore.setActiveTheme(theme.id)
                            preferencesStore.setActiveWallpaperId(wall.id)
                            wallpaperDone = result.isSuccess
                            busy = false
                            onShowMessage(
                                if (result.isSuccess) "${theme.name} wallpaper applied!"
                                else "Theme saved; wallpaper failed: ${result.exceptionOrNull()?.message}",
                            )
                        }
                    },
                )
                ChecklistRow(
                    done = false,
                    title = "2. Pin matching widgets",
                    actionLabel = "Open",
                    enabled = true,
                    onClick = {
                        onDismiss()
                        onGoToWidgets()
                    },
                )
                ChecklistRow(
                    done = false,
                    title = "3. Style app icon shortcuts",
                    actionLabel = "Open",
                    enabled = true,
                    onClick = {
                        onDismiss()
                        onGoToIcons()
                    },
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Done") }
        },
    )
}

@Composable
private fun ChecklistRow(
    done: Boolean,
    title: String,
    actionLabel: String,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
            Icon(
                imageVector = if (done) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                contentDescription = null,
                tint = if (done) WidgetzColors.SuccessGreen else WidgetzColors.Violet,
            )
            Spacer(Modifier.width(8.dp))
            Text(title, style = MaterialTheme.typography.bodyMedium)
        }
        TextButton(enabled = enabled, onClick = onClick) { Text(actionLabel) }
    }
}
