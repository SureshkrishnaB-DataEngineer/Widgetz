package com.widgetz.feature.navbar

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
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
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.widgetz.core.datastore.Phase3Preferences
import com.widgetz.core.datastore.Phase3PreferencesStore
import com.widgetz.core.designsystem.components.LiquidGlassSurface
import com.widgetz.core.designsystem.theme.WidgetzColors
import com.widgetz.core.designsystem.theme.WidgetzSpacing
import com.widgetz.core.designsystem.theme.widgetzTokens
import kotlinx.coroutines.launch

/**
 * FR-403 (Phase 3): Optional Status Pill (music, timer, charging),
 * Notification Edge Lighting, and Charging Animation.
 * All toggles are strictly OFF by default and respect reduced motion.
 */
@Composable
fun Phase3OverlaysSection(
    phase3Store: Phase3PreferencesStore,
    onShowMessage: (String) -> Unit,
) {
    val tokens = MaterialTheme.widgetzTokens
    val scope = rememberCoroutineScope()
    val prefs by phase3Store.flow.collectAsStateWithLifecycle(initialValue = Phase3Preferences())

    var pillPreviewMode by remember { mutableStateOf("music") }
    val pulseTransition = rememberInfiniteTransition(label = "edge_pulse")
    val pulseAlpha by if (tokens.reducedMotion) {
        remember { mutableStateOf(0.85f) }
    } else {
        pulseTransition.animateFloat(
            initialValue = 0.40f,
            targetValue = 1.0f,
            animationSpec = infiniteRepeatable(tween(1100, easing = LinearEasing), RepeatMode.Reverse),
            label = "pulse_alpha",
        )
    }

    val edgeColors = when (prefs.edgeLightingStyleKey) {
        "neon" -> listOf(Color(0xFF00E5FF), Color(0xFFA855F7))
        "aqua" -> listOf(Color(0xFF19B5C9), Color(0xFF6EE7B7))
        "solar" -> listOf(Color(0xFFF59E0B), Color(0xFFEC4899))
        else -> listOf(Color(0xFF5B4BE1), Color(0xFF19B5C9))
    }

    LiquidGlassSurface(cornerRadius = 24.dp) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("Overlays & Effects (Optional)", style = MaterialTheme.typography.titleMedium, color = tokens.onBackdrop)
            Text(
                "Original Status Pill, notification edge glow & charging animation. Off by default; never collects personal data.",
                style = MaterialTheme.typography.labelMedium,
                color = tokens.onBackdropMuted,
            )

            // 1. Status Pill (music, timer, charging)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Status Pill (Music / Timer / Charge)", style = MaterialTheme.typography.bodyMedium, color = tokens.onBackdrop, modifier = Modifier.weight(1f))
                Switch(
                    checked = prefs.statusPillEnabled,
                    onCheckedChange = {
                        scope.launch { phase3Store.setStatusPillEnabled(it) }
                        onShowMessage(if (it) "Status Pill enabled (uses optional overlay)." else "Status Pill turned off.")
                    },
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("music" to "Music", "timer" to "Timer", "charge" to "Charging").forEach { (key, label) ->
                    FilterChip(
                        selected = pillPreviewMode == key,
                        onClick = { pillPreviewMode = key },
                        label = { Text(label, style = MaterialTheme.typography.labelMedium) },
                    )
                }
            }
            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = Color(0xFF100E24),
                    border = BorderStroke(1.dp, Brush.horizontalGradient(edgeColors)),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        val (icon, title, detail) = when (pillPreviewMode) {
                            "timer" -> Triple(Icons.Rounded.Timer, "Focus Timer", "14:22 left")
                            "charge" -> Triple(Icons.Rounded.BatteryChargingFull, "Fast Charging", "82%")
                            else -> Triple(Icons.Rounded.MusicNote, "Now Playing", "Aurora Beat")
                        }
                        Icon(icon, contentDescription = null, tint = WidgetzColors.Aqua, modifier = Modifier.size(18.dp))
                        Text(title, style = MaterialTheme.typography.labelLarge, color = Color.White)
                        Text("• $detail", style = MaterialTheme.typography.labelMedium, color = Color.White.copy(alpha = 0.78f))
                    }
                }
            }

            // 2. Notification Edge Lighting
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Notification Edge Lighting", style = MaterialTheme.typography.bodyMedium, color = tokens.onBackdrop, modifier = Modifier.weight(1f))
                Switch(
                    checked = prefs.edgeLightingEnabled,
                    onCheckedChange = {
                        scope.launch { phase3Store.setEdgeLighting(it, prefs.edgeLightingStyleKey) }
                    },
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("aurora" to "Aurora", "neon" to "Neon", "aqua" to "Aqua", "solar" to "Solar").forEach { (key, label) ->
                    FilterChip(
                        selected = prefs.edgeLightingStyleKey == key,
                        onClick = { scope.launch { phase3Store.setEdgeLighting(prefs.edgeLightingEnabled, key) } },
                        label = { Text(label, style = MaterialTheme.typography.labelMedium) },
                    )
                }
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(60.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(Color(0xFF0E0D1E))
                    .border(
                        width = if (prefs.edgeLightingEnabled) 3.dp else 1.5.dp,
                        brush = Brush.linearGradient(edgeColors.map { it.copy(alpha = pulseAlpha) }),
                        shape = RoundedCornerShape(20.dp),
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.NotificationsActive, contentDescription = null, tint = edgeColors.first().copy(alpha = pulseAlpha), modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Edge glow preview", style = MaterialTheme.typography.labelLarge, color = Color.White)
                }
            }

            // 3. Charging Animation
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Charging Animation", style = MaterialTheme.typography.bodyMedium, color = tokens.onBackdrop, modifier = Modifier.weight(1f))
                Switch(
                    checked = prefs.chargingAnimEnabled,
                    onCheckedChange = {
                        scope.launch { phase3Store.setChargingAnimEnabled(it) }
                    },
                )
            }
            if (prefs.chargingAnimEnabled) {
                Box(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Box(
                        modifier = Modifier
                            .size(WidgetzSpacing.MinTouchTarget + 20.dp)
                            .clip(CircleShape)
                            .border(4.dp, Brush.sweepGradient(edgeColors.map { it.copy(alpha = pulseAlpha) }), CircleShape)
                            .background(Color(0xFF17152F)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text("82%", style = MaterialTheme.typography.labelLarge, color = Color.White)
                    }
                }
            }
        }
    }
}
