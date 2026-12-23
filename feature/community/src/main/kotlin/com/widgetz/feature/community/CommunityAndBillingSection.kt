package com.widgetz.feature.community

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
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

enum class ModerationStatus(val label: String) {
    APPROVED("Approved"),
    PENDING_MODERATION("Pending review"),
    FLAGGED("Flagged"),
}

data class CommunitySetupItem(
    val id: String,
    val title: String,
    val creator: String,
    val tag: String,
    val primaryHex: Long,
    val secondaryHex: Long,
    val isPlus: Boolean = false,
    val status: ModerationStatus = ModerationStatus.APPROVED,
)

/** FR-704: Clean Google Play Billing contract (server-side verification required before live sales). */
interface BillingRepository {
    val isLiveBillingConfigured: Boolean
    suspend fun verifyPurchaseToken(productId: String, purchaseToken: String): Result<Boolean>
}

class UnconfiguredBillingRepository : BillingRepository {
    override val isLiveBillingConfigured: Boolean = false
    override suspend fun verifyPurchaseToken(productId: String, purchaseToken: String): Result<Boolean> =
        Result.failure(IllegalStateException("Play Billing requires Google Play Console setup and server-side verification."))
}

object CommunityCatalog {
    fun bundledShowcase(): List<CommunitySetupItem> = listOf(
        CommunitySetupItem("c1", "Twilight Glass", "@maya_ui", "Glass", 0xFF5B4BE1, 0xFF19B5C9, false),
        CommunitySetupItem("c2", "Desert Minimal", "@arjun_k", "Minimal", 0xFFB56576, 0xFFE3B587, false),
        CommunitySetupItem("c3", "Pulse Night", "@kairo_dev", "Neon", 0xFF7C3AED, 0xFF00E5FF, true),
        CommunitySetupItem("c4", "Soft Berry", "@lina_art", "Pastel", 0xFFC084FC, 0xFFFDA4AF, false),
    )

    fun filterByTag(items: List<CommunitySetupItem>, tag: String): List<CommunitySetupItem> =
        if (tag == "All") items else items.filter { it.tag.equals(tag, ignoreCase = true) }
}

/**
 * FR-703 & FR-704: Community Gallery & Creator Store showcase (with moderation queue & reporting)
 * plus Widgetz Plus subscription preview card (no fake charges, zero ads on home/apply flows).
 */
@Composable
fun CommunityAndBillingSection(
    phase3Store: Phase3PreferencesStore,
    onShowMessage: (String) -> Unit,
) {
    val tokens = MaterialTheme.widgetzTokens
    val scope = rememberCoroutineScope()
    val p3 by phase3Store.flow.collectAsStateWithLifecycle(initialValue = Phase3Preferences())

    val setups = remember { mutableStateListOf(*CommunityCatalog.bundledShowcase().toTypedArray()) }
    var selectedTag by remember { mutableStateOf("All") }
    var submitOpen by remember { mutableStateOf(false) }
    var newTitle by remember { mutableStateOf("") }
    var newTag by remember { mutableStateOf("Glass") }
    var reportTarget by remember { mutableStateOf<CommunitySetupItem?>(null) }

    // Community Gallery & Moderation (FR-703)
    LiquidGlassSurface(cornerRadius = 24.dp) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Groups, contentDescription = null, tint = WidgetzColors.Aqua)
                    Spacer(Modifier.width(8.dp))
                    Text("Community Showcase", style = MaterialTheme.typography.titleMedium, color = tokens.onBackdrop)
                }
                TextButton(onClick = { submitOpen = true }) {
                    Icon(Icons.Rounded.Add, contentDescription = null, tint = WidgetzColors.Aqua, modifier = Modifier.size(18.dp))
                    Text("Submit", color = WidgetzColors.Aqua)
                }
            }
            Text(
                "Offline showcase — new submissions enter moderation review before public listing.",
                style = MaterialTheme.typography.labelMedium,
                color = tokens.onBackdropMuted,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.horizontalScroll(rememberScrollState())) {
                listOf("All", "Glass", "Minimal", "Neon", "Pastel").forEach { tag ->
                    FilterChip(
                        selected = selectedTag == tag,
                        onClick = { selectedTag = tag },
                        label = { Text(tag, style = MaterialTheme.typography.labelMedium) },
                    )
                }
            }
            CommunityCatalog.filterByTag(setups, selectedTag).forEach { item ->
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(Brush.horizontalGradient(listOf(Color(item.primaryHex), Color(item.secondaryHex))))
                        .padding(12.dp),
                ) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(
                                text = item.title + if (item.isPlus) " • Plus" else "",
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.White,
                            )
                            Text(
                                text = "${item.creator} • ${item.tag} • ${item.status.label}",
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.White.copy(alpha = 0.88f),
                            )
                        }
                        IconButton(onClick = { reportTarget = item }) {
                            Icon(Icons.Rounded.Flag, contentDescription = "Report setup", tint = Color.White)
                        }
                    }
                }
            }
        }
    }

    // Monetization / Widgetz Plus Preview (FR-704 — zero real charges, no ads on home/apply)
    LiquidGlassSurface(cornerRadius = 24.dp, strong = true) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.WorkspacePremium, contentDescription = null, tint = WidgetzColors.Aqua)
                Spacer(Modifier.width(8.dp))
                Text("Widgetz Plus (Preview)", style = MaterialTheme.typography.titleMedium, color = tokens.onBackdrop)
            }
            Text(
                "Free: basic themes, widgets & icons.\nPlus (Monthly / Yearly / One-Time): all creator packs, advanced glass controls, higher AI limits & cloud backup.\nZero ads over home screen or apply flows.",
                style = MaterialTheme.typography.bodyMedium,
                color = tokens.onBackdropMuted,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.horizontalScroll(rememberScrollState())) {
                listOf("free" to "Free", "monthly" to "Monthly", "yearly" to "Yearly", "lifetime" to "One-Time").forEach { (key, label) ->
                    FilterChip(
                        selected = p3.billingPreviewTier == key,
                        onClick = {
                            scope.launch { phase3Store.setBillingPreviewTier(key) }
                            onShowMessage("Preview mode only — live Play Billing requires a Play Console merchant account.")
                        },
                        label = { Text(label) },
                    )
                }
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = { onShowMessage("Billing not live yet (zero-cost alpha). Server verifier ready in backend/gemini-proxy/worker.js.") },
                    modifier = Modifier.weight(1f).height(WidgetzSpacing.MinTouchTarget),
                    colors = ButtonDefaults.buttonColors(containerColor = WidgetzColors.Violet, contentColor = Color.White),
                ) { Text("Upgrade (Soon)") }
                OutlinedButton(
                    onClick = { onShowMessage("No Play Billing purchases found in preview mode.") },
                    modifier = Modifier.weight(1f).height(WidgetzSpacing.MinTouchTarget),
                ) { Text("Restore", color = tokens.onBackdrop) }
            }
        }
    }

    if (submitOpen) {
        AlertDialog(
            onDismissRequest = { submitOpen = false },
            title = { Text("Submit setup for moderation") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = newTitle, onValueChange = { newTitle = it }, label = { Text("Setup title") }, singleLine = true)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("Glass", "Minimal", "Neon", "Pastel").forEach { t ->
                            FilterChip(selected = newTag == t, onClick = { newTag = t }, label = { Text(t) })
                        }
                    }
                    Text("Submissions stay in Pending review until moderation approves them.", style = MaterialTheme.typography.labelMedium)
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val title = newTitle.trim().ifBlank { "My Custom Setup" }
                    setups.add(
                        0,
                        CommunitySetupItem(
                            id = "local_${System.currentTimeMillis()}",
                            title = title,
                            creator = "@you",
                            tag = newTag,
                            primaryHex = 0xFF5B4BE1,
                            secondaryHex = 0xFF19B5C9,
                            status = ModerationStatus.PENDING_MODERATION,
                        ),
                    )
                    newTitle = ""
                    submitOpen = false
                    onShowMessage("Submitted to moderation queue (Pending review).")
                }) { Text("Submit") }
            },
            dismissButton = { TextButton(onClick = { submitOpen = false }) { Text("Cancel") } },
        )
    }

    reportTarget?.let { target ->
        AlertDialog(
            onDismissRequest = { reportTarget = null },
            title = { Text("Report ${target.title}") },
            text = { Text("Choose a reason in production (Inappropriate, Copyright, Spam, Broken). In this alpha build, reporting flags the card locally.") },
            confirmButton = {
                TextButton(onClick = {
                    val idx = setups.indexOfFirst { it.id == target.id }
                    if (idx >= 0) setups[idx] = target.copy(status = ModerationStatus.FLAGGED)
                    reportTarget = null
                    onShowMessage("Setup flagged for moderation review.")
                }) { Text("Flag setup") }
            },
            dismissButton = { TextButton(onClick = { reportTarget = null }) { Text("Cancel") } },
        )
    }
}
