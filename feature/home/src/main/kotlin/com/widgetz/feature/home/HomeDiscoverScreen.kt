package com.widgetz.feature.home

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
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
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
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
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.widgetz.core.data.WidgetzRepository
import com.widgetz.core.designsystem.components.EmptyStateView
import com.widgetz.core.designsystem.components.LiquidGlassSurface
import com.widgetz.core.designsystem.components.LoadingStateView
import com.widgetz.core.designsystem.theme.WidgetzColors
import com.widgetz.core.designsystem.theme.WidgetzSpacing
import com.widgetz.core.designsystem.theme.widgetzTokens
import com.widgetz.core.model.ThemePreset
import kotlinx.coroutines.launch

/**
 * FR-003: Home / Discover screen.
 * Large title, Profile/Settings action, search bar, hero card with direct Apply,
 * filter chips, 2-column grid with long-press to save.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun HomeDiscoverScreen(
    repository: WidgetzRepository,
    onApplyTheme: (ThemePreset) -> Unit,
    onOpenSettings: () -> Unit,
    onSearchHintWidgets: () -> Unit,
) {
    val tokens = MaterialTheme.widgetzTokens
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val themes by repository.observeThemes().collectAsStateWithLifecycle(initialValue = null)

    var query by remember { mutableStateOf("") }
    var selectedFilter by remember { mutableStateOf("All") }
    val filters = listOf("All", "Glass", "Neon", "Minimal", "Pastel", "Saved")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding(),
    ) {
        // Header + Profile/Settings button (top right of Home per spec)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = WidgetzSpacing.Grid2, end = 8.dp, top = WidgetzSpacing.Grid2),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "Discover",
                style = MaterialTheme.typography.displaySmall,
                color = tokens.onBackdrop,
            )
            IconButton(
                onClick = onOpenSettings,
                modifier = Modifier
                    .size(WidgetzSpacing.MinTouchTarget)
                    .semantics { contentDescription = "Profile and settings" },
            ) {
                Icon(Icons.Rounded.Settings, contentDescription = null, tint = tokens.onBackdrop)
            }
        }

        // Search bar
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            placeholder = {
                Text("Search themes, widgets, icons", color = tokens.onBackdropMuted, style = MaterialTheme.typography.bodyMedium)
            },
            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = tokens.onBackdropMuted) },
            trailingIcon = {
                if (query.isNotEmpty()) {
                    IconButton(onClick = { query = "" }) {
                        Icon(Icons.Rounded.Close, contentDescription = "Clear search", tint = tokens.onBackdropMuted)
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(24.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = tokens.glassFillStrong,
                unfocusedContainerColor = tokens.glassFill,
                focusedBorderColor = tokens.glassBorder,
                unfocusedBorderColor = tokens.glassBorder,
                focusedTextColor = tokens.onBackdrop,
                unfocusedTextColor = tokens.onBackdrop,
                cursorColor = WidgetzColors.Aqua,
            ),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = WidgetzSpacing.Grid2, vertical = 12.dp),
        )

        // Filter chips
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = WidgetzSpacing.Grid2),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            filters.forEach { chip ->
                val isSelected = chip == selectedFilter
                FilterChip(
                    selected = isSelected,
                    onClick = { selectedFilter = chip },
                    label = { Text(chip, style = MaterialTheme.typography.labelMedium) },
                    shape = RoundedCornerShape(20.dp),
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
                    modifier = Modifier.height(WidgetzSpacing.MinTouchTarget - 4.dp),
                )
            }
        }

        Spacer(Modifier.height(8.dp))

        val loaded = themes
        if (loaded == null) {
            LoadingStateView("Loading themes...")
        } else {
            val hero = loaded.firstOrNull { it.isHero } ?: loaded.firstOrNull()
            val filtered = loaded.filter { theme ->
                val matchesFilter = when (selectedFilter) {
                    "All" -> true
                    "Saved" -> theme.isFavourite
                    else -> theme.category.equals(selectedFilter, ignoreCase = true)
                }
                val q = query.trim()
                val matchesQuery = q.isEmpty() ||
                    theme.name.contains(q, ignoreCase = true) ||
                    theme.category.contains(q, ignoreCase = true) ||
                    theme.description.contains(q, ignoreCase = true)
                matchesFilter && matchesQuery
            }
            val gridItems = if (selectedFilter == "All" && query.isBlank() && hero != null) {
                filtered.filterNot { it.id == hero.id }
            } else {
                filtered
            }

            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                contentPadding = PaddingValues(start = WidgetzSpacing.Grid2, end = WidgetzSpacing.Grid2, top = 8.dp, bottom = 104.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize(),
            ) {
                if (selectedFilter == "All" && query.isBlank() && hero != null) {
                    item(span = { GridItemSpan(2) }) {
                        HeroThemeCard(
                            theme = hero,
                            onApply = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onApplyTheme(hero)
                            },
                            onToggleFavourite = {
                                scope.launch { repository.setThemeFavourite(hero.id, !hero.isFavourite) }
                            },
                        )
                    }
                }

                if (gridItems.isEmpty()) {
                    item(span = { GridItemSpan(2) }) {
                        EmptyStateView(
                            title = if (selectedFilter == "Saved") "No saved themes yet" else "No matching themes",
                            subtitle = if (selectedFilter == "Saved") {
                                "Long-press any theme card to save it here."
                            } else {
                                "Try another filter or browse Widgets Studio."
                            },
                            actionLabel = if (selectedFilter == "Saved") "Show all" else "Explore widgets",
                            onAction = {
                                if (selectedFilter == "Saved") selectedFilter = "All" else onSearchHintWidgets()
                            },
                        )
                    }
                } else {
                    items(gridItems, key = { it.id }) { theme ->
                        ThemePreviewCard(
                            theme = theme,
                            onClick = { onApplyTheme(theme) },
                            onLongPress = {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                scope.launch { repository.setThemeFavourite(theme.id, !theme.isFavourite) }
                            },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HeroThemeCard(
    theme: ThemePreset,
    onApply: () -> Unit,
    onToggleFavourite: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(184.dp)
            .clip(RoundedCornerShape(28.dp))
            .background(
                Brush.linearGradient(
                    listOf(Color(theme.accentVioletHex), Color(theme.accentAquaHex)),
                ),
            )
            .padding(WidgetzSpacing.Grid3),
    ) {
        Column(modifier = Modifier.align(Alignment.TopEnd)) {
            IconButton(
                onClick = onToggleFavourite,
                modifier = Modifier
                    .size(WidgetzSpacing.MinTouchTarget)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.2f)),
            ) {
                Icon(
                    imageVector = if (theme.isFavourite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                    contentDescription = if (theme.isFavourite) "Remove from saved" else "Save theme",
                    tint = Color.White,
                )
            }
        }
        Column(modifier = Modifier.align(Alignment.BottomStart)) {
            Text(
                text = "Theme of the day",
                style = MaterialTheme.typography.labelMedium,
                color = Color.White.copy(alpha = 0.9f),
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = theme.name,
                style = MaterialTheme.typography.displaySmall,
                color = Color.White,
            )
            Spacer(Modifier.height(12.dp))
            Button(
                onClick = onApply,
                shape = RoundedCornerShape(20.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = WidgetzColors.Ink),
                modifier = Modifier.height(WidgetzSpacing.MinTouchTarget - 4.dp),
            ) {
                Text("Apply", style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun ThemePreviewCard(
    theme: ThemePreset,
    onClick: () -> Unit,
    onLongPress: () -> Unit,
) {
    LiquidGlassSurface(
        modifier = Modifier
            .fillMaxWidth()
            .height(172.dp)
            .combinedClickable(
                onClick = onClick,
                onLongClick = onLongPress,
                onLongClickLabel = if (theme.isFavourite) "Unsave theme" else "Save theme",
            ),
        cornerRadius = 24.dp,
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            Color(theme.accentVioletHex).copy(alpha = 0.42f),
                            Color(theme.surfaceHex).copy(alpha = 0.85f),
                        ),
                    ),
                )
                .padding(16.dp),
        ) {
            if (theme.isFavourite) {
                Icon(
                    imageVector = Icons.Rounded.Favorite,
                    contentDescription = "Saved",
                    tint = Color.White,
                    modifier = Modifier
                        .size(20.dp)
                        .align(Alignment.TopEnd),
                )
            }
            // Mini clock preview inside card
            Text(
                text = "10:24",
                style = MaterialTheme.typography.headlineSmall,
                color = Color.White.copy(alpha = 0.9f),
                modifier = Modifier.align(Alignment.TopStart),
            )
            Column(modifier = Modifier.align(Alignment.BottomStart)) {
                Text(theme.name, style = MaterialTheme.typography.titleMedium, color = Color.White)
                Spacer(Modifier.height(2.dp))
                Text(
                    text = "${theme.category} • Hold to save",
                    style = MaterialTheme.typography.labelMedium,
                    color = Color.White.copy(alpha = 0.82f),
                )
            }
        }
    }
}
