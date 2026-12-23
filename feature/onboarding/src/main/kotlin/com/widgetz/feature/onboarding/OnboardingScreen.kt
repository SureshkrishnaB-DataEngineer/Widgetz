package com.widgetz.feature.onboarding

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.widgetz.core.designsystem.components.LiquidGlassSurface
import com.widgetz.core.designsystem.components.WidgetzBackdrop
import com.widgetz.core.designsystem.theme.WidgetzColors
import com.widgetz.core.designsystem.theme.WidgetzSpacing
import com.widgetz.core.designsystem.theme.widgetzTokens
import com.widgetz.core.model.StarterStyle

/**
 * FR-001: 3-step onboarding ("Make it yours").
 * - No sign-in required.
 * - Zero permission pop-ups at launch.
 * - "Skip" is always visible.
 */
@Composable
fun OnboardingScreen(
    onFinish: (StarterStyle) -> Unit,
    onSkip: () -> Unit,
) {
    val tokens = MaterialTheme.widgetzTokens
    val haptic = LocalHapticFeedback.current
    var step by remember { mutableIntStateOf(0) }
    var selectedStyle by remember { mutableStateOf(StarterStyle.LIQUID_GLASS) }

    WidgetzBackdrop(
        gradientOverride = listOf(selectedStyle.primaryHex, 0xFF17152F, selectedStyle.secondaryHex),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = WidgetzSpacing.Grid3, vertical = WidgetzSpacing.Grid2),
        ) {
            // Top bar: step indicator + always-visible Skip
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    repeat(3) { idx ->
                        Box(
                            modifier = Modifier
                                .height(6.dp)
                                .width(if (idx == step) 24.dp else 8.dp)
                                .clip(CircleShape)
                                .background(if (idx <= step) Color.White else Color.White.copy(alpha = 0.35f)),
                        )
                    }
                }
                TextButton(
                    onClick = onSkip,
                    modifier = Modifier.height(WidgetzSpacing.MinTouchTarget),
                ) {
                    Text("Skip", color = Color.White, style = MaterialTheme.typography.labelLarge)
                }
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                contentAlignment = Alignment.Center,
            ) {
                AnimatedContent(
                    targetState = step,
                    transitionSpec = {
                        if (tokens.reducedMotion) {
                            fadeIn(tween(0)) togetherWith fadeOut(tween(0))
                        } else {
                            fadeIn(spring(stiffness = 380f)) togetherWith fadeOut(tween(150))
                        }
                    },
                    label = "onboarding_step",
                ) { currentStep ->
                    when (currentStep) {
                        0 -> StylePickerStep(
                            selectedStyle = selectedStyle,
                            onSelect = { selectedStyle = it },
                        )
                        1 -> PreviewStep(selectedStyle = selectedStyle)
                        else -> ReadyToApplyStep(selectedStyle = selectedStyle)
                    }
                }
            }

            Spacer(Modifier.height(WidgetzSpacing.Grid2))

            Button(
                onClick = {
                    if (step < 2) {
                        step += 1
                    } else {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onFinish(selectedStyle)
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(WidgetzSpacing.MinTouchTarget + 4.dp),
                shape = RoundedCornerShape(24.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = WidgetzColors.Ink),
            ) {
                Text(
                    text = when (step) {
                        0 -> "Continue"
                        1 -> "Looks great"
                        else -> "Start customizing"
                    },
                    style = MaterialTheme.typography.titleMedium,
                )
            }
            if (step > 0) {
                TextButton(
                    onClick = { step -= 1 },
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .height(WidgetzSpacing.MinTouchTarget),
                ) {
                    Text("Back", color = Color.White.copy(alpha = 0.85f))
                }
            } else {
                Spacer(Modifier.height(WidgetzSpacing.Grid1))
            }
        }
    }
}

@Composable
private fun StylePickerStep(
    selectedStyle: StarterStyle,
    onSelect: (StarterStyle) -> Unit,
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        LiquidGlassSurface(
            modifier = Modifier.size(104.dp),
            cornerRadius = 28.dp,
            strong = true,
        ) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(
                    text = "Aa",
                    style = MaterialTheme.typography.displaySmall,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                )
            }
        }
        Spacer(Modifier.height(WidgetzSpacing.Grid3))
        Text(
            text = "Make it yours",
            style = MaterialTheme.typography.displaySmall,
            color = Color.White,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = "Pick a style to start",
            style = MaterialTheme.typography.bodyLarge,
            color = Color.White.copy(alpha = 0.85f),
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(WidgetzSpacing.Grid3))
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            StarterStyle.entries.forEach { style ->
                val isSelected = style == selectedStyle
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(WidgetzSpacing.MinTouchTarget + 16.dp)
                        .clickable { onSelect(style) },
                    shape = RoundedCornerShape(20.dp),
                    color = if (isSelected) Color.White.copy(alpha = 0.28f) else Color.White.copy(alpha = 0.12f),
                    border = BorderStroke(
                        width = if (isSelected) 2.dp else 1.dp,
                        color = if (isSelected) Color.White else Color.White.copy(alpha = 0.28f),
                    ),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(CircleShape)
                                    .background(Brush.linearGradient(listOf(Color(style.primaryHex), Color(style.secondaryHex)))),
                            )
                            Spacer(Modifier.width(12.dp))
                            Column {
                                Text(style.title, style = MaterialTheme.typography.titleMedium, color = Color.White)
                                Text(style.subtitle, style = MaterialTheme.typography.labelMedium, color = Color.White.copy(alpha = 0.82f))
                            }
                        }
                        if (isSelected) {
                            Icon(Icons.Rounded.Check, contentDescription = "Selected", tint = Color.White)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PreviewStep(selectedStyle: StarterStyle) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = "Preview your vibe",
            style = MaterialTheme.typography.displaySmall,
            color = Color.White,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = "${selectedStyle.title} across widgets, icons & wallpapers",
            style = MaterialTheme.typography.bodyMedium,
            color = Color.White.copy(alpha = 0.85f),
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(WidgetzSpacing.Grid3))
        LiquidGlassSurface(
            modifier = Modifier.fillMaxWidth(),
            cornerRadius = 28.dp,
            strong = true,
        ) {
            Column(
                modifier = Modifier.padding(WidgetzSpacing.Grid3),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text("10:24", style = MaterialTheme.typography.displaySmall, color = Color.White)
                Text("Wed, 23 Dec", style = MaterialTheme.typography.bodyMedium, color = Color.White.copy(alpha = 0.85f))
                Spacer(Modifier.height(WidgetzSpacing.Grid2))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    LiquidGlassSurface(modifier = Modifier.weight(1f), cornerRadius = 20.dp) {
                        Column(Modifier.padding(14.dp)) {
                            Text("26°", style = MaterialTheme.typography.headlineSmall, color = Color.White)
                            Text("Clear sky", style = MaterialTheme.typography.labelMedium, color = Color.White.copy(alpha = 0.85f))
                        }
                    }
                    LiquidGlassSurface(modifier = Modifier.weight(1f), cornerRadius = 20.dp) {
                        Column(Modifier.padding(14.dp)) {
                            Text("78%", style = MaterialTheme.typography.headlineSmall, color = Color.White)
                            Text("Battery", style = MaterialTheme.typography.labelMedium, color = Color.White.copy(alpha = 0.85f))
                        }
                    }
                }
                Spacer(Modifier.height(WidgetzSpacing.Grid2))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                ) {
                    repeat(4) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(Color.White.copy(alpha = 0.22f)),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ReadyToApplyStep(selectedStyle: StarterStyle) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = Color.White, modifier = Modifier.size(48.dp))
        Spacer(Modifier.height(WidgetzSpacing.Grid2))
        Text(
            text = "All set with ${selectedStyle.title}",
            style = MaterialTheme.typography.displaySmall,
            color = Color.White,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(WidgetzSpacing.Grid3))
        LiquidGlassSurface(modifier = Modifier.fillMaxWidth(), cornerRadius = 24.dp) {
            Column(
                modifier = Modifier.padding(WidgetzSpacing.Grid3),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                PromiseRow(Icons.Rounded.Shield, "No sign-in or permissions at launch", "We only ask when a feature genuinely needs access.")
                PromiseRow(Icons.Rounded.Restore, "Always reversible", "Use \"Restore my original look\" anytime in Studio.")
                PromiseRow(Icons.Rounded.AutoAwesome, "Preview before applying", "Everything works offline on your phone.")
            }
        }
    }
}

@Composable
private fun PromiseRow(icon: androidx.compose.ui.graphics.vector.ImageVector, title: String, subtitle: String) {
    Row(verticalAlignment = Alignment.Top) {
        Icon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(22.dp))
        Spacer(Modifier.width(12.dp))
        Column {
            Text(title, style = MaterialTheme.typography.titleMedium, color = Color.White)
            Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = Color.White.copy(alpha = 0.82f))
        }
    }
}
