package com.plenumnation.wala.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

@Immutable
data class PlenumPalette(
    val isDark: Boolean,
    val background: Color,
    val surface: Color,
    val surfaceElevated: Color,
    val border: Color,
    val accentPurple: Color,
    val accentRed: Color,
    val accentGold: Color,
    val accentGreen: Color,
    val accentBlue: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textMuted: Color
)

val DarkPlenumPalette = PlenumPalette(
    isDark = true,
    background = Color(0xFF0A0B1E),
    surface = Color(0xFF14162C),
    surfaceElevated = Color(0xFF1B1E3B),
    border = Color(0xFF282B52),
    accentPurple = Color(0xFF8B5CF6),
    accentRed = Color(0xFFEF4444),
    accentGold = Color(0xFFF59E0B),
    accentGreen = Color(0xFF22C55E),
    accentBlue = Color(0xFF3B82F6),
    textPrimary = Color(0xFFF8FAFC),
    textSecondary = Color(0xFFA5B4FC),
    textMuted = Color(0xFF94A3B8)
)

val LightPlenumPalette = PlenumPalette(
    isDark = false,
    background = Color(0xFFF8F7F4),
    surface = Color(0xFFFFFFFF),
    surfaceElevated = Color(0xFFEFECE6),
    border = Color(0xFFDCD6CC),
    accentPurple = Color(0xFF6D28D9),
    accentRed = Color(0xFFDC2626),
    accentGold = Color(0xFFD97706),
    accentGreen = Color(0xFF16A34A),
    accentBlue = Color(0xFF2563EB),
    textPrimary = Color(0xFF0F172A),
    textSecondary = Color(0xFF4338CA),
    textMuted = Color(0xFF475569)
)

val LocalPlenumPalette = staticCompositionLocalOf { DarkPlenumPalette }

private val PlenumTypography = Typography(
    headlineMedium = TextStyle(fontSize = 24.sp, fontWeight = FontWeight.Bold, letterSpacing = (-0.3).sp),
    titleLarge = TextStyle(fontSize = 20.sp, fontWeight = FontWeight.Bold),
    titleMedium = TextStyle(fontSize = 17.sp, fontWeight = FontWeight.SemiBold),
    titleSmall = TextStyle(fontSize = 15.sp, fontWeight = FontWeight.SemiBold),
    bodyLarge = TextStyle(fontSize = 15.sp, fontWeight = FontWeight.Normal),
    bodyMedium = TextStyle(fontSize = 14.sp, fontWeight = FontWeight.Normal),
    bodySmall = TextStyle(fontSize = 12.sp, fontWeight = FontWeight.Normal),
    labelLarge = TextStyle(fontSize = 13.sp, fontWeight = FontWeight.SemiBold),
    labelMedium = TextStyle(fontSize = 12.sp, fontWeight = FontWeight.Medium),
    labelSmall = TextStyle(fontSize = 11.sp, fontWeight = FontWeight.Medium)
)

@Composable
fun PlenumNationTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    val palette = if (darkTheme) DarkPlenumPalette else LightPlenumPalette
    val colorScheme = if (darkTheme) {
        darkColorScheme(
            primary = palette.accentPurple,
            onPrimary = Color.White,
            secondary = palette.accentRed,
            onSecondary = Color.White,
            tertiary = palette.accentGold,
            background = palette.background,
            onBackground = palette.textPrimary,
            surface = palette.surface,
            onSurface = palette.textPrimary,
            surfaceVariant = palette.surfaceElevated,
            onSurfaceVariant = palette.textMuted,
            outline = palette.border
        )
    } else {
        lightColorScheme(
            primary = palette.accentPurple,
            onPrimary = Color.White,
            secondary = palette.accentRed,
            onSecondary = Color.White,
            tertiary = palette.accentGold,
            background = palette.background,
            onBackground = palette.textPrimary,
            surface = palette.surface,
            onSurface = palette.textPrimary,
            surfaceVariant = palette.surfaceElevated,
            onSurfaceVariant = palette.textMuted,
            outline = palette.border
        )
    }

    CompositionLocalProvider(LocalPlenumPalette provides palette) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = PlenumTypography,
            content = content
        )
    }
}
