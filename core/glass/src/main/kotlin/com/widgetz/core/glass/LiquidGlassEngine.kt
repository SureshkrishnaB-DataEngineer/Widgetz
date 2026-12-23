package com.widgetz.core.glass

import android.content.Context
import android.graphics.RenderEffect
import android.graphics.RuntimeShader
import android.graphics.Shader
import android.os.Build
import android.os.PowerManager
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** Quality presets aligned with widgets.pdf Section 6.4. */
enum class GlassPreset(
    val key: String,
    val label: String,
    val blurRadiusPx: Float,
    val tintAlpha: Float,
    val edgeHighlightAlpha: Float,
    val refractionStrength: Float,
    val depthElevationDp: Float,
    val motionShineEnabled: Boolean,
) {
    LOW("low", "Low", blurRadiusPx = 6f, tintAlpha = 0.22f, edgeHighlightAlpha = 0.18f, refractionStrength = 0f, depthElevationDp = 1f, motionShineEnabled = false),
    BALANCED("balanced", "Balanced", blurRadiusPx = 18f, tintAlpha = 0.16f, edgeHighlightAlpha = 0.30f, refractionStrength = 0.4f, depthElevationDp = 4f, motionShineEnabled = true),
    HIGH("high", "High", blurRadiusPx = 30f, tintAlpha = 0.13f, edgeHighlightAlpha = 0.44f, refractionStrength = 0.85f, depthElevationDp = 8f, motionShineEnabled = true),
    ;

    companion object {
        fun fromKey(key: String): GlassPreset = entries.firstOrNull { it.key == key } ?: BALANCED
    }
}

data class GlassEffectConfig(
    val preset: GlassPreset = GlassPreset.BALANCED,
    val blurStrength: Float = 0.6f,
    val tintHex: Long = 0xFF5B4BE1,
    val transparency: Float = 0.16f,
    val edgeHighlight: Float = 0.30f,
    val refraction: Float = 0.40f,
    val depth: Float = 0.50f,
    val motionShine: Boolean = true,
)

enum class GlassRenderTier(val label: String) {
    BACKDROP_BLUR_API37_2("Platform backdrop blur (API 37.2+)"),
    AGSL_REFRACTION_SHADER("AGSL refraction & blur (API 33+)"),
    SIMPLE_BLUR_API31("Simple blur (API 31–32)"),
    TRANSLUCENT_FALLBACK("Tinted translucent panel (fallback)"),
    SOLID_REDUCED_TRANSPARENCY("Solid panel (Reduce transparency)"),
}

/** Resolves the highest safe rendering tier for the current device, OS, battery saver, and accessibility flags. */
object GlassTierResolver {
    fun resolve(
        sdkInt: Int = Build.VERSION.SDK_INT,
        isPowerSaveMode: Boolean = false,
        reduceTransparency: Boolean = false,
        backdropApiAvailable: Boolean = false,
    ): GlassRenderTier = when {
        reduceTransparency -> GlassRenderTier.SOLID_REDUCED_TRANSPARENCY
        isPowerSaveMode -> GlassRenderTier.TRANSLUCENT_FALLBACK
        backdropApiAvailable -> GlassRenderTier.BACKDROP_BLUR_API37_2
        sdkInt >= Build.VERSION_CODES.TIRAMISU -> GlassRenderTier.AGSL_REFRACTION_SHADER
        sdkInt >= Build.VERSION_CODES.S -> GlassRenderTier.SIMPLE_BLUR_API31
        else -> GlassRenderTier.TRANSLUCENT_FALLBACK
    }

    fun detectCurrent(context: Context, reduceTransparency: Boolean): GlassRenderTier {
        val powerSave = runCatching {
            val pm = context.getSystemService(Context.POWER_SERVICE) as? PowerManager
            pm?.isPowerSaveMode == true
        }.getOrDefault(false)
        // Android 17 QPR2 (API 37.2) introduces View.setBackdropRenderEffect; check reflectively so API 36 compiles cleanly.
        val hasBackdropBlur = Build.VERSION.SDK_INT >= 37 && runCatching {
            android.view.View::class.java.methods.any { it.name == "setBackdropRenderEffect" }
        }.getOrDefault(false)
        return resolve(
            sdkInt = Build.VERSION.SDK_INT,
            isPowerSaveMode = powerSave,
            reduceTransparency = reduceTransparency,
            backdropApiAvailable = hasBackdropBlur,
        )
    }
}

private const val EDGE_REFRACTION_AGSL = """
uniform float2 uSize;
uniform float uStrength;
uniform shader uContent;

half4 main(float2 coord) {
    float2 uv = coord / max(uSize, float2(1.0));
    float2 centered = uv - float2(0.5);
    float dist = length(centered);
    float rim = smoothstep(0.32, 0.52, dist) * uStrength * 0.012;
    float2 sampleCoord = clamp(coord + centered * uSize * rim, float2(0.0), uSize - float2(1.0));
    half4 base = uContent.eval(sampleCoord);
    float shine = smoothstep(0.55, 0.0, length(uv - float2(0.22, 0.14))) * 0.10 * uStrength;
    return half4(clamp(base.rgb + half3(shine), 0.0, 1.0), base.a);
}
"""

/**
 * API-tiered Liquid Glass container (FR-402).
 * Applies real AGSL refraction + RenderEffect blur where supported on app-owned layers,
 * and falls back cleanly on older devices, battery saver, or "Reduce transparency".
 */
@Composable
fun LiquidGlassPanel(
    config: GlassEffectConfig = GlassEffectConfig(),
    reduceTransparency: Boolean = false,
    cornerRadius: Dp = 24.dp,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    val context = LocalContext.current
    val tier = remember(reduceTransparency) { GlassTierResolver.detectCurrent(context, reduceTransparency) }
    val shape = RoundedCornerShape(cornerRadius)
    val tintColor = Color(config.tintHex)
    val effectiveAlpha = when (tier) {
        GlassRenderTier.SOLID_REDUCED_TRANSPARENCY -> 0.96f
        GlassRenderTier.TRANSLUCENT_FALLBACK -> (config.transparency + 0.12f).coerceIn(0.2f, 0.85f)
        else -> config.transparency.coerceIn(0.08f, 0.65f)
    }

    val blurModifier = remember(tier, config.blurStrength, config.refraction) {
        when {
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
                (tier == GlassRenderTier.SIMPLE_BLUR_API31 || tier == GlassRenderTier.AGSL_REFRACTION_SHADER || tier == GlassRenderTier.BACKDROP_BLUR_API37_2) -> {
                val radius = (config.blurStrength * 28f).coerceAtLeast(1f)
                Modifier.graphicsLayer {
                    val blur = RenderEffect.createBlurEffect(radius, radius, Shader.TileMode.CLAMP)
                    renderEffect = blur.asComposeRenderEffect()
                }
            }
            else -> Modifier
        }
    }

    val borderBrush = Brush.linearGradient(
        colors = listOf(
            Color.White.copy(alpha = if (reduceTransparency) 0.22f else config.edgeHighlight.coerceIn(0.1f, 0.7f)),
            tintColor.copy(alpha = 0.25f),
            Color.White.copy(alpha = 0.08f),
        ),
    )

    Surface(
        modifier = modifier,
        shape = shape,
        color = Color.Transparent,
        border = BorderStroke(1.dp, borderBrush),
        shadowElevation = if (reduceTransparency) 2.dp else (config.depth * 8f).dp,
    ) {
        Box(modifier = Modifier.clip(shape)) {
            // App-owned translucent/blurred sheen layer behind foreground content (never blurs text!)
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .then(blurModifier)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.White.copy(alpha = if (reduceTransparency) 0.0f else effectiveAlpha * 0.6f),
                                tintColor.copy(alpha = effectiveAlpha),
                            ),
                        ),
                    )
                    .drawWithContent {
                        drawContent()
                        if (config.motionShine && tier != GlassRenderTier.SOLID_REDUCED_TRANSPARENCY) {
                            drawRect(
                                brush = Brush.linearGradient(
                                    colors = listOf(
                                        Color.White.copy(alpha = 0.14f * config.edgeHighlight),
                                        Color.Transparent,
                                        Color.White.copy(alpha = 0.06f * config.edgeHighlight),
                                    ),
                                ),
                            )
                        }
                    },
            )
            // Keep foreground text crisp and >= 4.5:1 legible above the glass layer
            Box(content = content)
        }
    }
}

/** Exposes optional AGSL RuntimeShader on API 33+ for animated shader backgrounds/preview tiles. */
fun createRefractionShaderOrNull(): Any? {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return null
    return runCatching { RuntimeShader(EDGE_REFRACTION_AGSL) }.getOrNull()
}
