package com.widgetz.feature.ai

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color as AndroidColor
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.util.concurrent.TimeUnit

@Serializable
data class GeneratedThemeSuggestion(
    val title: String,
    val mood: String,
    val primaryHex: Long,
    val secondaryHex: Long,
    val surfaceHex: Long,
    val recommendedWidgetStyle: String,
    val sourceLabel: String,
)

/**
 * FR-601: Zero-secret AI Theme Generator.
 * - NEVER holds a Gemini API key inside the Android APK.
 * - Calls a user-deployed server-side proxy URL if configured (see backend/gemini-proxy/).
 * - Falls back seamlessly to zero-cost on-device dominant-color extraction & style keyword matching.
 */
object AiThemeEngine {
    private val json = Json { ignoreUnknownKeys = true }
    private val client = OkHttpClient.Builder()
        .connectTimeout(12, TimeUnit.SECONDS)
        .readTimeout(20, TimeUnit.SECONDS)
        .build()

    fun generateFromDescriptionLocal(prompt: String): GeneratedThemeSuggestion {
        val p = prompt.lowercase()
        return when {
            p.contains("ocean") || p.contains("calm") || p.contains("sea") || p.contains("blue") ->
                GeneratedThemeSuggestion("Tidal Calm", "Cool & tranquil", 0xFF0EA5E9, 0xFF19B5C9, 0xFF0C2340, "Glass", "On-device generator (free)")
            p.contains("sunset") || p.contains("warm") || p.contains("orange") || p.contains("dune") ->
                GeneratedThemeSuggestion("Amber Dusk", "Warm & cozy", 0xFFF97316, 0xFFFBBF24, 0xFF331B16, "Gradient", "On-device generator (free)")
            p.contains("cyber") || p.contains("neon") || p.contains("night") || p.contains("matrix") ->
                GeneratedThemeSuggestion("Cyber Glow", "High-energy neon", 0xFFA855F7, 0xFF00E5FF, 0xFF080716, "Flip", "On-device generator (free)")
            p.contains("pastel") || p.contains("cute") || p.contains("pink") || p.contains("soft") ->
                GeneratedThemeSuggestion("Blush Dew", "Soft & playful", 0xFFC084FC, 0xFFFDA4AF, 0xFF331A45, "Clay", "On-device generator (free)")
            p.contains("forest") || p.contains("green") || p.contains("nature") || p.contains("sage") ->
                GeneratedThemeSuggestion("Moss Studio", "Grounded & fresh", 0xFF10B981, 0xFF6EE7B7, 0xFF0D261E, "Minimal", "On-device generator (free)")
            p.contains("mono") || p.contains("black") || p.contains("minimal") || p.contains("clean") ->
                GeneratedThemeSuggestion("Pure Graphite", "Quiet monochrome", 0xFF64748B, 0xFFE2E8F0, 0xFF0F1117, "Minimal", "On-device generator (free)")
            else ->
                GeneratedThemeSuggestion("Aurora Remix", "Balanced glass", 0xFF5B4BE1, 0xFF19B5C9, 0xFF17152F, "Glass", "On-device generator (free)")
        }
    }

    suspend fun generateFromDescription(proxyBaseUrl: String, prompt: String): GeneratedThemeSuggestion {
        val base = proxyBaseUrl.trim().trimEnd('/')
        if (base.isEmpty() || !base.startsWith("https://")) {
            return generateFromDescriptionLocal(prompt)
        }
        return withContext(Dispatchers.IO) {
            runCatching {
                val payload = """{"prompt":${Json.encodeToString(kotlinx.serialization.builtins.ListSerializer(kotlinx.serialization.serializer<String>()), listOf(prompt)).removePrefix("[").removeSuffix("]")}}"""
                val req = Request.Builder()
                    .url("$base/v1/ai/theme-from-text")
                    .post(payload.toRequestBody("application/json".toMediaType()))
                    .build()
                client.newCall(req).execute().use { resp ->
                    if (!resp.isSuccessful) error("Proxy HTTP ${resp.code}")
                    val body = resp.body?.string() ?: error("Empty proxy response")
                    json.decodeFromString<GeneratedThemeSuggestion>(body).copy(sourceLabel = "Gemini proxy")
                }
            }.getOrElse {
                generateFromDescriptionLocal(prompt).copy(sourceLabel = "On-device fallback (proxy unreachable)")
            }
        }
    }

    suspend fun extractThemeFromPhoto(context: Context, uri: Uri): Result<GeneratedThemeSuggestion> = withContext(Dispatchers.IO) {
        runCatching {
            val bitmap = context.contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream)
            } ?: error("Could not read selected image.")
            val scaled = Bitmap.createScaledBitmap(bitmap, 24, 24, true)
            if (scaled != bitmap) bitmap.recycle()

            var rSum = 0L
            var gSum = 0L
            var bSum = 0L
            var count = 0L
            var accentColor = AndroidColor.rgb(91, 75, 225)
            var bestSat = -1f
            val hsv = FloatArray(3)

            for (y in 0 until scaled.height) {
                for (x in 0 until scaled.width) {
                    val px = scaled.getPixel(x, y)
                    rSum += AndroidColor.red(px)
                    gSum += AndroidColor.green(px)
                    bSum += AndroidColor.blue(px)
                    count++
                    AndroidColor.colorToHSV(px, hsv)
                    if (hsv[1] > bestSat && hsv[2] > 0.25f) {
                        bestSat = hsv[1]
                        accentColor = px
                    }
                }
            }
            scaled.recycle()

            val avgR = (rSum / count.coerceAtLeast(1)).toInt()
            val avgG = (gSum / count.coerceAtLeast(1)).toInt()
            val avgB = (bSum / count.coerceAtLeast(1)).toInt()
            val surface = AndroidColor.rgb((avgR * 0.28f).toInt(), (avgG * 0.28f).toInt(), (avgB * 0.28f).toInt())
            val secondary = AndroidColor.rgb(
                ((AndroidColor.red(accentColor) + 25) % 255),
                ((AndroidColor.green(accentColor) + 60).coerceAtMost(255)),
                ((AndroidColor.blue(accentColor) + 90).coerceAtMost(255)),
            )

            GeneratedThemeSuggestion(
                title = "Photo Palette",
                mood = "Extracted from your photo",
                primaryHex = (0xFF000000L or (accentColor.toLong() and 0x00FFFFFFL)),
                secondaryHex = (0xFF000000L or (secondary.toLong() and 0x00FFFFFFL)),
                surfaceHex = (0xFF000000L or (surface.toLong() and 0x00FFFFFFL)),
                recommendedWidgetStyle = "Glass",
                sourceLabel = "On-device color extractor (free, offline)",
            )
        }
    }
}
