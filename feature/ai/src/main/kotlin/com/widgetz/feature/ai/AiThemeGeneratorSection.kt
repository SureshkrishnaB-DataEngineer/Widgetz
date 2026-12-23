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
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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

@Composable
fun AiThemeGeneratorSection(
    phase2Store: Phase2PreferencesStore,
    onShowMessage: (String) -> Unit,
) {
    val context = LocalContext.current
    val tokens = MaterialTheme.widgetzTokens
    val scope = rememberCoroutineScope()
    val prefs by phase2Store.flow.collectAsStateWithLifecycle(initialValue = Phase2Preferences())

    var prompt by remember { mutableStateOf("") }
    var suggestion by remember { mutableStateOf<GeneratedThemeSuggestion?>(null) }
    var busy by remember { mutableStateOf(false) }

    val photoPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            busy = true
            scope.launch {
                AiThemeEngine.extractThemeFromPhoto(context, uri)
                    .onSuccess {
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
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = WidgetzColors.Aqua)
                Spacer(Modifier.width(8.dp))
                Text("AI Theme Studio", style = MaterialTheme.typography.titleMedium, color = tokens.onBackdrop)
            }
            Text(
                "Zero API keys are ever stored in the app. Works free offline using on-device color & style extraction, or connects to your own HTTPS Gemini proxy.",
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
                        busy = true
                        scope.launch {
                            suggestion = AiThemeEngine.generateFromDescription(prefs.aiProxyBaseUrl, prompt.ifBlank { "aurora glass" })
                            busy = false
                        }
                    },
                    modifier = Modifier.weight(1f).height(WidgetzSpacing.MinTouchTarget),
                    colors = ButtonDefaults.buttonColors(containerColor = WidgetzColors.Violet, contentColor = Color.White),
                ) {
                    Text(if (busy) "Creating..." else "Generate")
                }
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
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(res.title, style = MaterialTheme.typography.titleMedium, color = Color.White)
                        Text("${res.mood} • Widget: ${res.recommendedWidgetStyle}", style = MaterialTheme.typography.labelMedium, color = Color.White.copy(alpha = 0.88f))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            listOf(res.primaryHex, res.secondaryHex, res.surfaceHex).forEach { hex ->
                                Box(Modifier.size(20.dp).clip(CircleShape).background(Color(hex)))
                            }
                            Text(res.sourceLabel, style = MaterialTheme.typography.labelMedium, color = Color.White.copy(alpha = 0.8f))
                        }
                    }
                }
            }
        }
    }
}
