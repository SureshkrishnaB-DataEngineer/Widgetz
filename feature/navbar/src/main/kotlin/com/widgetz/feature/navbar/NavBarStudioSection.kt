package com.widgetz.feature.navbar

import android.content.Intent
import android.provider.Settings
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.widgetz.core.datastore.Phase2Preferences
import com.widgetz.core.datastore.Phase2PreferencesStore
import com.widgetz.core.designsystem.components.LiquidGlassSurface
import com.widgetz.core.designsystem.theme.WidgetzColors
import com.widgetz.core.designsystem.theme.WidgetzSpacing
import com.widgetz.core.designsystem.theme.widgetzTokens
import kotlinx.coroutines.launch

private data class NavStyleOption(val key: String, val label: String, val colors: List<Color>)

private val NavStyles = listOf(
    NavStyleOption("liquid_pill", "Liquid pill", listOf(Color.White.copy(alpha = 0.85f), Color(0xFF5B4BE1))),
    NavStyleOption("neon_line", "Neon line", listOf(Color(0xFF19B5C9), Color(0xFF00E5FF))),
    NavStyleOption("glass_dock", "Glass dock", listOf(Color.White.copy(alpha = 0.5f), Color.White.copy(alpha = 0.25f))),
    NavStyleOption("gradient_wave", "Gradient wave", listOf(Color(0xFF5B4BE1), Color(0xFFF472B6))),
    NavStyleOption("animated_dots", "Animated dots", listOf(Color(0xFFA855F7), Color(0xFF19B5C9))),
)

/**
 * FR-401: Nav Bar Studio card matching widgets.pdf p.5.
 * Master switch OFF by default, style list with mini preview, height/width/transparency/gesture controls,
 * explicit in-app disclosure + consent before opening Android Accessibility settings.
 */
@Composable
fun NavBarStudioSection(
    phase2Store: Phase2PreferencesStore,
    onShowMessage: (String) -> Unit,
) {
    val context = LocalContext.current
    val tokens = MaterialTheme.widgetzTokens
    val scope = rememberCoroutineScope()
    val prefs by phase2Store.flow.collectAsStateWithLifecycle(initialValue = Phase2Preferences())
    val serviceActive = remember(prefs.navBarEnabled) {
        WidgetzNavBarAccessibilityService.isAccessibilityServiceEnabled(context)
    }

    var disclosureOpen by remember { mutableStateOf(false) }
    var previewVisible by remember { mutableStateOf(false) }

    LiquidGlassSurface(cornerRadius = 24.dp, strong = true) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(Modifier.weight(1f)) {
                    Text("Nav Bar Studio (Optional)", style = MaterialTheme.typography.titleMedium, color = tokens.onBackdrop)
                    Text(
                        text = if (serviceActive && prefs.navBarEnabled) "Active overlay" else "Off by default — Accessibility optional",
                        style = MaterialTheme.typography.labelMedium,
                        color = tokens.onBackdropMuted,
                    )
                }
                Switch(
                    checked = prefs.navBarEnabled,
                    onCheckedChange = { enable ->
                        if (enable && !prefs.navBarConsentAccepted) {
                            disclosureOpen = true
                        } else {
                            scope.launch { phase2Store.setNavBarEnabled(enable) }
                            if (enable && !serviceActive) disclosureOpen = true
                        }
                    },
                )
            }

            // Style list with mini preview per row
            NavStyles.forEach { option ->
                val selected = prefs.navBarStyleKey == option.key
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = if (selected) Color.White.copy(alpha = 0.20f) else Color.White.copy(alpha = 0.08f),
                    border = BorderStroke(if (selected) 1.5.dp else 1.dp, if (selected) WidgetzColors.Aqua else tokens.glassBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            scope.launch {
                                phase2Store.updateNavBarConfig(
                                    styleKey = option.key,
                                    heightDp = prefs.navBarHeightDp,
                                    widthPct = prefs.navBarWidthPct,
                                    transparency = prefs.navBarTransparency,
                                    autoHideKeyboard = prefs.navBarAutoHideKeyboard,
                                    autoHideFullscreen = prefs.navBarAutoHideFullscreen,
                                    swipeUpAction = prefs.navBarSwipeUpAction,
                                )
                            }
                        },
                ) {
                    Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(option.label, style = MaterialTheme.typography.labelLarge, color = tokens.onBackdrop)
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(0.55f)
                                .height(10.dp)
                                .clip(RoundedCornerShape(999.dp))
                                .background(Brush.horizontalGradient(option.colors))
                                .align(Alignment.CenterHorizontally),
                        )
                    }
                }
            }

            Text("Height (${prefs.navBarHeightDp} dp)", style = MaterialTheme.typography.labelMedium, color = tokens.onBackdropMuted)
            Slider(
                value = prefs.navBarHeightDp.toFloat(),
                onValueChange = { h ->
                    scope.launch {
                        phase2Store.updateNavBarConfig(
                            prefs.navBarStyleKey, h.toInt(), prefs.navBarWidthPct, prefs.navBarTransparency,
                            prefs.navBarAutoHideKeyboard, prefs.navBarAutoHideFullscreen, prefs.navBarSwipeUpAction,
                        )
                    }
                },
                valueRange = 6f..44f,
            )

            Text("Transparency (${(prefs.navBarTransparency * 100).toInt()}%)", style = MaterialTheme.typography.labelMedium, color = tokens.onBackdropMuted)
            Slider(
                value = prefs.navBarTransparency,
                onValueChange = { a ->
                    scope.launch {
                        phase2Store.updateNavBarConfig(
                            prefs.navBarStyleKey, prefs.navBarHeightDp, prefs.navBarWidthPct, a,
                            prefs.navBarAutoHideKeyboard, prefs.navBarAutoHideFullscreen, prefs.navBarSwipeUpAction,
                        )
                    }
                },
                valueRange = 0.25f..1f,
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("home" to "Swipe: Home", "recents" to "Recents", "back" to "Back").forEach { (key, label) ->
                    FilterChip(
                        selected = prefs.navBarSwipeUpAction == key,
                        onClick = {
                            scope.launch {
                                phase2Store.updateNavBarConfig(
                                    prefs.navBarStyleKey, prefs.navBarHeightDp, prefs.navBarWidthPct, prefs.navBarTransparency,
                                    prefs.navBarAutoHideKeyboard, prefs.navBarAutoHideFullscreen, key,
                                )
                            }
                        },
                        label = { Text(label, style = MaterialTheme.typography.labelMedium) },
                    )
                }
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = { previewVisible = !previewVisible },
                    modifier = Modifier.weight(1f).height(WidgetzSpacing.MinTouchTarget),
                ) {
                    Text(if (previewVisible) "Hide preview" else "Preview bar", color = tokens.onBackdrop)
                }
                Button(
                    onClick = {
                        scope.launch { phase2Store.setNavBarEnabled(false) }
                        onShowMessage("Custom nav bar turned off immediately.")
                    },
                    modifier = Modifier.weight(1f).height(WidgetzSpacing.MinTouchTarget),
                    colors = ButtonDefaults.buttonColors(containerColor = WidgetzColors.Violet, contentColor = Color.White),
                ) {
                    Text("Instant off")
                }
            }

            if (previewVisible) {
                val chosen = NavStyles.firstOrNull { it.key == prefs.navBarStyleKey } ?: NavStyles.first()
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color.Black.copy(alpha = 0.45f)),
                    contentAlignment = Alignment.BottomCenter,
                ) {
                    Box(
                        modifier = Modifier
                            .padding(bottom = 10.dp)
                            .width(((180 * prefs.navBarWidthPct) / 100).dp)
                            .height(prefs.navBarHeightDp.coerceIn(6, 28).dp)
                            .clip(RoundedCornerShape(999.dp))
                            .background(Brush.horizontalGradient(chosen.colors.map { it.copy(alpha = prefs.navBarTransparency) })),
                    )
                }
            }
        }
    }

    if (disclosureOpen) {
        AlertDialog(
            onDismissRequest = { disclosureOpen = false },
            title = { Text("Accessibility disclosure & consent") },
            text = {
                Text(
                    "To draw an optional decorative bar over the bottom edge, Android requires the Accessibility Service permission.\n\n" +
                        "Privacy promise:\n" +
                        "• canRetrieveWindowContent is FALSE.\n" +
                        "• Widgetz NEVER reads screen text, keystrokes, passwords, or personal data.\n" +
                        "• Note: Android 17 Advanced Protection may block non-accessibility tools. The rest of Widgetz works 100% without this feature.",
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    disclosureOpen = false
                    scope.launch {
                        phase2Store.setNavBarConsent(true)
                        phase2Store.setNavBarEnabled(true)
                    }
                    runCatching {
                        context.startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                    }.onFailure {
                        onShowMessage("Open Android Settings → Accessibility → Widgetz Optional Nav Bar.")
                    }
                }) { Text("I consent & open settings") }
            },
            dismissButton = {
                TextButton(onClick = {
                    disclosureOpen = false
                    scope.launch { phase2Store.setNavBarEnabled(false) }
                }) { Text("Keep off") }
            },
        )
    }
}
