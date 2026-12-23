package com.widgetz.core.designsystem.theme

import android.os.Build
import android.provider.Settings
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.widgetz.core.model.ThemeMode

/** Original brand tokens defined in widgets.pdf Section 4. */
object WidgetzColors {
    val Violet = Color(0xFF5B4BE1)
    val Aqua = Color(0xFF19B5C9)
    val Ink = Color(0xFF17152F)
    val DeepNight = Color(0xFF0E0D1E)
    val AmoledBlack = Color(0xFF000000)
    val LightSurface = Color(0xFFF6F6FC)
    val LightCard = Color(0xFFFFFFFF)
    val ErrorRed = Color(0xFFDC2626)
    val SuccessGreen = Color(0xFF059669)
    val Amber = Color(0xFFF59E0B)
}

data class WidgetzVisualTokens(
    val isDark: Boolean,
    val reduceTransparency: Boolean,
    val reducedMotion: Boolean,
    val glassFill: Color,
    val glassFillStrong: Color,
    val glassBorder: Color,
    val backdropTop: Color,
    val backdropMid: Color,
    val backdropBottom: Color,
    val onBackdrop: Color,
    val onBackdropMuted: Color,
)

val LocalWidgetzTokens = staticCompositionLocalOf {
    WidgetzVisualTokens(
        isDark = true,
        reduceTransparency = false,
        reducedMotion = false,
        glassFill = Color.White.copy(alpha = 0.14f),
        glassFillStrong = Color.White.copy(alpha = 0.22f),
        glassBorder = Color.White.copy(alpha = 0.28f),
        backdropTop = Color(0xFF282068),
        backdropMid = Color(0xFF17152F),
        backdropBottom = Color(0xFF0D4F63),
        onBackdrop = Color.White,
        onBackdropMuted = Color.White.copy(alpha = 0.80f),
    )
}

object WidgetzSpacing {
    val Grid1 = 8.dp
    val Grid2 = 16.dp
    val Grid3 = 24.dp
    val Grid4 = 32.dp
    val MinTouchTarget = 48.dp
}

private val WidgetzShapes = Shapes(
    small = RoundedCornerShape(16.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

/** Clean sans-serif scale strictly matching 12, 14, 16, 22, 28 sp from widgets.pdf Section 4. */
private val WidgetzTypography = Typography(
    displaySmall = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Bold, fontSize = 28.sp, lineHeight = 34.sp),
    headlineSmall = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Bold, fontSize = 22.sp, lineHeight = 28.sp),
    titleMedium = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.SemiBold, fontSize = 16.sp, lineHeight = 22.sp),
    bodyMedium = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Normal, fontSize = 14.sp, lineHeight = 20.sp),
    labelMedium = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Medium, fontSize = 12.sp, lineHeight = 16.sp),
    bodyLarge = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Normal, fontSize = 16.sp, lineHeight = 22.sp),
    labelLarge = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, lineHeight = 20.sp),
    titleLarge = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Bold, fontSize = 22.sp, lineHeight = 28.sp),
    bodySmall = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Normal, fontSize = 12.sp, lineHeight = 16.sp),
    labelSmall = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Medium, fontSize = 12.sp, lineHeight = 16.sp),
)

private val DarkColorScheme = darkColorScheme(
    primary = WidgetzColors.Violet,
    onPrimary = Color.White,
    secondary = WidgetzColors.Aqua,
    onSecondary = WidgetzColors.Ink,
    background = WidgetzColors.Ink,
    onBackground = Color.White,
    surface = Color(0xFF211E3E),
    onSurface = Color.White,
    surfaceVariant = Color(0xFF2E2A52),
    onSurfaceVariant = Color(0xFFD8D5F2),
    outline = Color.White.copy(alpha = 0.28f),
    error = Color(0xFFFCA5A5),
)

private val AmoledColorScheme = darkColorScheme(
    primary = WidgetzColors.Violet,
    onPrimary = Color.White,
    secondary = WidgetzColors.Aqua,
    onSecondary = Color.Black,
    background = WidgetzColors.AmoledBlack,
    onBackground = Color.White,
    surface = Color(0xFF0E0E14),
    onSurface = Color.White,
    surfaceVariant = Color(0xFF1A1A26),
    onSurfaceVariant = Color(0xFFD8D5F2),
    outline = Color.White.copy(alpha = 0.24f),
    error = Color(0xFFFCA5A5),
)

private val LightColorScheme = lightColorScheme(
    primary = WidgetzColors.Violet,
    onPrimary = Color.White,
    secondary = Color(0xFF0D7D8C),
    onSecondary = Color.White,
    background = WidgetzColors.LightSurface,
    onBackground = WidgetzColors.Ink,
    surface = WidgetzColors.LightCard,
    onSurface = WidgetzColors.Ink,
    surfaceVariant = Color(0xFFE8E6F7),
    onSurfaceVariant = Color(0xFF39355A),
    outline = Color(0xFF6B6599),
    error = WidgetzColors.ErrorRed,
)

@Composable
fun WidgetzTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    useMaterialYou: Boolean = false,
    reduceTransparency: Boolean = false,
    content: @Composable () -> Unit,
) {
    val context = LocalContext.current
    val systemDark = isSystemInDarkTheme()
    val isDark = when (themeMode) {
        ThemeMode.SYSTEM -> systemDark
        ThemeMode.LIGHT -> false
        ThemeMode.DARK, ThemeMode.AMOLED -> true
    }

    val colorScheme = when {
        useMaterialYou && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            if (isDark) dynamicDarkColorScheme(context).let {
                if (themeMode == ThemeMode.AMOLED) it.copy(background = Color.Black, surface = Color(0xFF0E0E14)) else it
            } else {
                dynamicLightColorScheme(context)
            }
        }
        themeMode == ThemeMode.AMOLED -> AmoledColorScheme
        isDark -> DarkColorScheme
        else -> LightColorScheme
    }

    val reducedMotion = try {
        Settings.Global.getFloat(context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) == 0f
    } catch (_: Exception) {
        false
    }

    val tokens = if (isDark) {
        val isAmoled = themeMode == ThemeMode.AMOLED
        WidgetzVisualTokens(
            isDark = true,
            reduceTransparency = reduceTransparency,
            reducedMotion = reducedMotion,
            glassFill = if (reduceTransparency) Color(if (isAmoled) 0xFF14141C else 0xFF232044) else Color.White.copy(alpha = 0.12f),
            glassFillStrong = if (reduceTransparency) Color(if (isAmoled) 0xFF1D1D29 else 0xFF2D2958) else Color.White.copy(alpha = 0.20f),
            glassBorder = Color.White.copy(alpha = if (reduceTransparency) 0.18f else 0.26f),
            backdropTop = if (isAmoled) Color(0xFF05050A) else Color(0xFF282068),
            backdropMid = if (isAmoled) Color(0xFF000000) else Color(0xFF17152F),
            backdropBottom = if (isAmoled) Color(0xFF06161C) else Color(0xFF0E5266),
            onBackdrop = Color.White,
            onBackdropMuted = Color(0xFFD9D8F0),
        )
    } else {
        WidgetzVisualTokens(
            isDark = false,
            reduceTransparency = reduceTransparency,
            reducedMotion = reducedMotion,
            glassFill = if (reduceTransparency) Color.White else Color.White.copy(alpha = 0.80f),
            glassFillStrong = if (reduceTransparency) Color(0xFFECEAFD) else Color.White.copy(alpha = 0.92f),
            glassBorder = WidgetzColors.Ink.copy(alpha = if (reduceTransparency) 0.14f else 0.12f),
            backdropTop = Color(0xFFEDE9FE),
            backdropMid = Color(0xFFF6F6FC),
            backdropBottom = Color(0xFFD5F2F6),
            onBackdrop = WidgetzColors.Ink,
            onBackdropMuted = Color(0xFF423D66),
        )
    }

    CompositionLocalProvider(LocalWidgetzTokens provides tokens) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = WidgetzTypography,
            shapes = WidgetzShapes,
            content = content,
        )
    }
}

val MaterialTheme.widgetzTokens: WidgetzVisualTokens
    @Composable
    @ReadOnlyComposable
    get() = LocalWidgetzTokens.current
