package com.widgetz.feature.ai

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import com.widgetz.core.datastore.Phase3Preferences
import com.widgetz.core.datastore.Phase3PreferencesStore
import com.widgetz.core.designsystem.components.LiquidGlassSurface
import com.widgetz.core.designsystem.theme.WidgetzColors
import com.widgetz.core.designsystem.theme.WidgetzSpacing
import com.widgetz.core.designsystem.theme.widgetzTokens
import com.widgetz.core.model.WallpaperItem
import com.widgetz.core.restore.ProceduralWallpaperRenderer
import com.widgetz.core.restore.RestoreManager
import com.widgetz.core.restore.WallpaperTarget
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun AiThemeGeneratorSection(
    phase2Store: Phase2PreferencesStore,
    phase3Store: Phase3PreferencesStore,
    restoreManager: RestoreManager,
    onShowMessage: (String) -> Unit,
) {
    val context = LocalContext.current
    val tokens = MaterialTheme.widgetzTokens
    val scope = rememberCoroutineScope()
    val prefs by phase2Store.flow.collectAsStateWithLifecycle(initialValue = Phase2Preferences())
    val p3 by phase3Store.flow.collectAsStateWithLifecycle(initialValue = Phase3Preferences())

    val todayIso = remember { SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date()) }
    val remaining = AiQuotaPolicy.remainingToday(p3.aiQuotaUsedToday, p3.aiQuotaDate, todayIso, p3.aiDailyLimit)

    var prompt by remember { mutableStateOf("") }
    var suggestion by remember { mutableStateOf<GeneratedThemeSuggestion?>(null) }
    var busy by remember { mutableStateOf(false) }
    var reportOpen by remember { mutableStateOf(false) }

    val photoPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            if (remaining <= 0) {
                onShowMessage("Daily free limit reached (${p3.aiDailyLimit}/day). Try again tomorrow!")
                return@rememberLauncherForActivityResult
            }
            busy = true
            scope.launch {
                AiThemeEngine.extractThemeFromPhoto(context, uri)
                    .onSuccess {
                        phase3Store.recordAiUsage(todayIso)
                        suggestion = it
                        onShowMessage("Generated palette from your photo!")
                    }
                    .onFailure { onShowMessage(it.message ?: "Could not analyze photo.") }
                busy = false
            }
        }
    }

    LiquidGlassSurface(cornerRadius = 24.dp) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = WidgetzColors.Aqua)
                    Spacer(Modifier.width(8.dp))
                    Text("AI Theme, Wallpaper & Icons", style = MaterialTheme.typography.titleMedium, color = tokens.onBackdrop)
                }
                Text("$remaining/${p3.aiDailyLimit} left", style = MaterialTheme.typography.labelMedium, color = WidgetzColors.Aqua)
            }
            Text(
                "Zero API keys in APK. Safety-filtered prompts with daily quota, offline procedural wallpaper export & abuse reporting.",
                style = MaterialTheme.typography.labelMedium,
                color = tokens.onBackdropMuted,
            )
            OutlinedTextField(
                value = prompt,
                onValueChange = { prompt = it },
                label = { Text("Describe your style (e.g., calm ocean glass)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    enabled = !busy,
                    onClick = {
                        val cleaned = prompt.ifBlank { "aurora glass" }
                        if (remaining <= 0) {
                            onShowMessage("Daily free limit reached (${p3.aiDailyLimit}/day). Try again tomorrow!")
                            return@Button
                        }
                        when (val safety = PromptSafetyFilter.evaluate(cleaned)) {
                            is PromptSafetyFilter.CheckResult.Blocked -> {
                                onShowMessage(safety.reason)
                                return@Button
                            }
                            PromptSafetyFilter.CheckResult.Allowed -> Unit
                        }
                        busy = true
                        scope.launch {
                            phase3Store.recordAiUsage(todayIso)
                            suggestion = AiThemeEngine.generateFromDescription(prefs.aiProxyBaseUrl, cleaned)
                            busy = false
                        }
                    },
                    modifier = Modifier.weight(1f).height(WidgetzSpacing.MinTouchTarget),
                    colors = ButtonDefaults.buttonColors(containerColor = WidgetzColors.Violet, contentColor = Color.White),
                ) { Text(if (busy) "Creating..." else "Generate") }
                OutlinedButton(
                    enabled = !busy,
                    onClick = { photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                    modifier = Modifier.weight(1f).height(WidgetzSpacing.MinTouchTarget),
                ) {
                    Icon(Icons.Rounded.PhotoLibrary, contentDescription = null, tint = tokens.onBackdrop)
                    Spacer(Modifier.width(6.dp))
                    Text("From photo", color = tokens.onBackdrop)
                }
            }

            suggestion?.let { res ->
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(Brush.horizontalGradient(listOf(Color(res.primaryHex), Color(res.surfaceHex), Color(res.secondaryHex))))
                        .padding(14.dp),
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text(res.title, style = MaterialTheme.typography.titleMedium, color = Color.White)
                            TextButton(onClick = { reportOpen = true }) {
                                Icon(Icons.Rounded.Flag, contentDescription = "Report AI output", tint = Color.White, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Report", color = Color.White, style = MaterialTheme.typography.labelMedium)
                            }
                        }
                        Text("${res.mood} • Icons: ${res.recommendedWidgetStyle}", style = MaterialTheme.typography.labelMedium, color = Color.White.copy(alpha = 0.9f))
                        // Matching AI Icon Style swatch preview
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                            listOf(res.primaryHex, res.secondaryHex, res.surfaceHex).forEachIndexed { idx, hex ->
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(RoundedCornerShape(if (idx == 1) 999.dp else 12.dp))
                                        .background(Color(hex)),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(listOf("A", "B", "C")[idx], color = Color.White, style = MaterialTheme.typography.labelLarge)
                                }
                            }
                            TextButton(onClick = {
                                scope.launch {
                                    restoreManager.captureSnapshot("Before AI ${res.title}", listOf("ai_wallpaper"))
                                    val wall = WallpaperItem(
                                        id = "ai_${res.title.lowercase().replace(' ', '_')}",
                                        title = res.title,
                                        category = "AI",
                                        gradientColors = listOf(res.primaryHex, res.surfaceHex, res.secondaryHex),
                                        accentOrbColors = listOf(res.secondaryHex, res.primaryHex),
                                    )
                                    val bmp = withContext(Dispatchers.Default) { ProceduralWallpaperRenderer.renderBitmap(wall) }
                                    val r = restoreManager.applyBitmapWallpaper(bmp, WallpaperTarget.HOME)
                                    bmp.recycle()
                                    onShowMessage(if (r.isSuccess) "AI wallpaper applied to home screen!" else "Failed: ${r.exceptionOrNull()?.message}")
                                }
                            }) { Text("Set wallpaper", color = Color.White) }
                        }
                        Text(res.sourceLabel, style = MaterialTheme.typography.labelMedium, color = Color.White.copy(alpha = 0.8f))
                    }
                }
            }
        }
    }

    if (reportOpen) {
        AlertDialog(
            onDismissRequest = { reportOpen = false },
            title = { Text("Report AI suggestion") },
            text = { Text("Thank you for flagging this result. In production, reports are sent to our moderation endpoint (/v1/reports) to tune content filters.") },
            confirmButton = {
                TextButton(onClick = {
                    reportOpen = false
                    onShowMessage("Report logged. Thank you for helping keep Widgetz safe.")
                }) { Text("Submit report") }
            },
            dismissButton = { TextButton(onClick = { reportOpen = false }) { Text("Cancel") } },
        )
    }
}
