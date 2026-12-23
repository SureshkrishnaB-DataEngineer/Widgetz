package com.widgetz.core.designsystem.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Inbox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.widgetz.core.designsystem.theme.WidgetzColors
import com.widgetz.core.designsystem.theme.WidgetzSpacing
import com.widgetz.core.designsystem.theme.widgetzTokens

/**
 * Frosted Liquid Glass panel respecting "Reduce transparency" and >= 4.5:1 readability rules.
 */
@Composable
fun LiquidGlassSurface(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 24.dp,
    strong: Boolean = false,
    borderColor: Color? = null,
    content: @Composable BoxScope.() -> Unit,
) {
    val tokens = MaterialTheme.widgetzTokens
    val shape = RoundedCornerShape(cornerRadius)
    Surface(
        modifier = modifier,
        shape = shape,
        color = if (strong) tokens.glassFillStrong else tokens.glassFill,
        border = BorderStroke(1.dp, borderColor ?: tokens.glassBorder),
        shadowElevation = if (tokens.reduceTransparency) 2.dp else 0.dp,
    ) {
        Box(content = content)
    }
}

/**
 * Rich original gradient + soft ambient orb backdrop (respects AMOLED and Light modes).
 */
@Composable
fun WidgetzBackdrop(
    modifier: Modifier = Modifier,
    gradientOverride: List<Long>? = null,
    content: @Composable BoxScope.() -> Unit,
) {
    val tokens = MaterialTheme.widgetzTokens
    val colors = if (gradientOverride != null && gradientOverride.size >= 2) {
        gradientOverride.map { Color(it) }
    } else {
        listOf(tokens.backdropTop, tokens.backdropMid, tokens.backdropBottom)
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(colors)),
    ) {
        if (!tokens.reduceTransparency) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val orbAlpha = if (tokens.isDark) 0.24f else 0.22f
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(WidgetzColors.Violet.copy(alpha = orbAlpha), Color.Transparent),
                        center = Offset(size.width * 0.18f, size.height * 0.14f),
                        radius = size.maxDimension * 0.45f,
                    ),
                    radius = size.maxDimension * 0.45f,
                    center = Offset(size.width * 0.18f, size.height * 0.14f),
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(WidgetzColors.Aqua.copy(alpha = orbAlpha), Color.Transparent),
                        center = Offset(size.width * 0.85f, size.height * 0.78f),
                        radius = size.maxDimension * 0.48f,
                    ),
                    radius = size.maxDimension * 0.48f,
                    center = Offset(size.width * 0.85f, size.height * 0.78f),
                )
            }
        }
        content()
    }
}

data class FloatingTabItem(
    val route: String,
    val label: String,
    val icon: ImageVector,
)

@Composable
fun FloatingGlassTabBar(
    items: List<FloatingTabItem>,
    selectedRoute: String,
    onSelect: (FloatingTabItem) -> Unit,
    modifier: Modifier = Modifier,
) {
    val tokens = MaterialTheme.widgetzTokens
    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = WidgetzSpacing.Grid2, vertical = WidgetzSpacing.Grid1),
        contentAlignment = Alignment.Center,
    ) {
        LiquidGlassSurface(
            modifier = Modifier.fillMaxWidth(),
            cornerRadius = 28.dp,
            strong = true,
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                items.forEach { item ->
                    val isSelected = selectedRoute == item.route
                    val contentColor = if (isSelected) {
                        if (tokens.isDark) Color.White else WidgetzColors.Violet
                    } else {
                        tokens.onBackdropMuted
                    }
                    val pillColor = if (isSelected) {
                        if (tokens.isDark) Color.White.copy(alpha = 0.22f) else WidgetzColors.Violet.copy(alpha = 0.14f)
                    } else {
                        Color.Transparent
                    }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(WidgetzSpacing.MinTouchTarget + 4.dp)
                            .clip(RoundedCornerShape(22.dp))
                            .background(pillColor)
                            .semantics {
                                selected = isSelected
                                contentDescription = item.label
                            }
                            .clickable(
                                role = Role.Tab,
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                                onClick = { onSelect(item) },
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                        ) {
                            Icon(
                                imageVector = item.icon,
                                contentDescription = null,
                                tint = contentColor,
                                modifier = Modifier.size(20.dp),
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = item.label,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                                color = contentColor,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun LoadingStateView(
    message: String = "Loading...",
    modifier: Modifier = Modifier,
) {
    val tokens = MaterialTheme.widgetzTokens
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(WidgetzSpacing.Grid4),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        CircularProgressIndicator(color = WidgetzColors.Aqua)
        Spacer(Modifier.height(WidgetzSpacing.Grid2))
        Text(text = message, style = MaterialTheme.typography.bodyMedium, color = tokens.onBackdropMuted)
    }
}

@Composable
fun EmptyStateView(
    title: String,
    subtitle: String,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    icon: ImageVector = Icons.Rounded.Inbox,
    modifier: Modifier = Modifier,
) {
    val tokens = MaterialTheme.widgetzTokens
    LiquidGlassSurface(modifier = modifier.fillMaxWidth(), cornerRadius = 24.dp) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(WidgetzSpacing.Grid3),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(WidgetzColors.Violet.copy(alpha = 0.25f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(icon, contentDescription = null, tint = tokens.onBackdrop)
            }
            Spacer(Modifier.height(WidgetzSpacing.Grid2))
            Text(title, style = MaterialTheme.typography.titleMedium, color = tokens.onBackdrop, textAlign = TextAlign.Center)
            Spacer(Modifier.height(WidgetzSpacing.Grid1))
            Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = tokens.onBackdropMuted, textAlign = TextAlign.Center)
            if (actionLabel != null && onAction != null) {
                Spacer(Modifier.height(WidgetzSpacing.Grid2))
                Button(
                    onClick = onAction,
                    modifier = Modifier.height(WidgetzSpacing.MinTouchTarget),
                    colors = ButtonDefaults.buttonColors(containerColor = WidgetzColors.Violet, contentColor = Color.White),
                ) {
                    Text(actionLabel)
                }
            }
        }
    }
}

@Composable
fun ErrorStateView(
    message: String,
    isOffline: Boolean = false,
    onRetry: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    EmptyStateView(
        title = if (isOffline) "You're offline" else "Something went wrong",
        subtitle = message,
        actionLabel = if (onRetry != null) "Try again" else null,
        onAction = onRetry,
        icon = if (isOffline) Icons.Rounded.CloudOff else Icons.Rounded.ErrorOutline,
        modifier = modifier,
    )
}

@Composable
fun OfflineBanner(
    message: String = "Offline mode — showing saved & bundled content",
    modifier: Modifier = Modifier,
) {
    val tokens = MaterialTheme.widgetzTokens
    LiquidGlassSurface(
        modifier = modifier.fillMaxWidth(),
        cornerRadius = 16.dp,
        borderColor = WidgetzColors.Amber.copy(alpha = 0.6f),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(Icons.Rounded.CloudOff, contentDescription = null, tint = WidgetzColors.Amber, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text(message, style = MaterialTheme.typography.labelMedium, color = tokens.onBackdrop)
        }
    }
}
