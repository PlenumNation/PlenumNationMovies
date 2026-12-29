package com.nh.plenumnationmovies.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

data class AccentPreset(
    val name: String,
    val swatch: Long,
    val lightPrimary: Long,
    val lightContainer: Long,
    val darkPrimary: Long,
    val darkContainer: Long
)

val ACCENT_PRESETS: List<AccentPreset> = listOf(
    AccentPreset("Terracotta", 0xFF9C4A2FL, 0xFF8C3E27L, 0xFFF5D8C6L, 0xFFE8A77EL, 0xFF633321L),
    AccentPreset("Amber Gold", 0xFFA06A16L, 0xFF8E5B0FL, 0xFFF6E2B8L, 0xFFF0C070L, 0xFF5D4318L),
    AccentPreset("Deep Teal", 0xFF1F6A6AL, 0xFF1B5F5FL, 0xFFC7E8E4L, 0xFF7BD3CCL, 0xFF1E4B4AL),
    AccentPreset("Velvet Plum", 0xFF7A3E6BL, 0xFF70355FL, 0xFFF0D7E5L, 0xFFDDA5CEL, 0xFF55304AL),
    AccentPreset("Cinema Red", 0xFFA53434L, 0xFF982B2BL, 0xFFF9D6D2L, 0xFFF09A8EL, 0xFF672522L)
)

fun accentFor(index: Int): AccentPreset =
    ACCENT_PRESETS.getOrNull(index) ?: ACCENT_PRESETS.first()

fun warmLightColorScheme(accent: AccentPreset): ColorScheme = lightColorScheme(
    primary = Color(accent.lightPrimary),
    onPrimary = Color(0xFFFFF9F3L),
    primaryContainer = Color(accent.lightContainer),
    onPrimaryContainer = Color(0xFF2A170EL),
    secondary = Color(0xFFB5734AL),
    onSecondary = Color(0xFFFFF9F3L),
    secondaryContainer = Color(0xFFF3DFCCL),
    onSecondaryContainer = Color(0xFF3A2316L),
    tertiary = Color(0xFF6B705CL),
    onTertiary = Color(0xFFFFF9F3L),
    tertiaryContainer = Color(0xFFE3E6D6L),
    onTertiaryContainer = Color(0xFF202418L),
    background = Color(0xFFFCF8F2L),
    onBackground = Color(0xFF2B211BL),
    surface = Color(0xFFFFFDF9L),
    onSurface = Color(0xFF2B211BL),
    surfaceVariant = Color(0xFFF1E7DAL),
    onSurfaceVariant = Color(0xFF5E4E43L),
    outline = Color(0xFFD8C6B4L),
    outlineVariant = Color(0xFFE9DDCEL),
    error = Color(0xFFB3261EL),
    onError = Color(0xFFFFF9F3L),
    errorContainer = Color(0xFFF9DEDCL),
    onErrorContainer = Color(0xFF410E0BL),
    inverseSurface = Color(0xFF3C2F27L),
    inverseOnSurface = Color(0xFFFBF4EAL),
    scrim = Color(0xFF1A120DL),
    surfaceTint = Color(accent.lightPrimary)
)

fun deepDarkColorScheme(accent: AccentPreset): ColorScheme = darkColorScheme(
    primary = Color(accent.darkPrimary),
    onPrimary = Color(0xFF2B160BL),
    primaryContainer = Color(accent.darkContainer),
    onPrimaryContainer = Color(0xFFFBE6D1L),
    secondary = Color(0xFFE8A77EL),
    onSecondary = Color(0xFF3A1E0FL),
    secondaryContainer = Color(0xFF573A28L),
    onSecondaryContainer = Color(0xFFFCE5D2L),
    tertiary = Color(0xFFB8C3A0L),
    onTertiary = Color(0xFF232B1AL),
    tertiaryContainer = Color(0xFF384232L),
    onTertiaryContainer = Color(0xFFDDE6C9L),
    background = Color(0xFF171311L),
    onBackground = Color(0xFFF4EAE0L),
    surface = Color(0xFF221C18L),
    onSurface = Color(0xFFF4EAE0L),
    surfaceVariant = Color(0xFF302722L),
    onSurfaceVariant = Color(0xFFD6C4B5L),
    outline = Color(0xFF57493FL),
    outlineVariant = Color(0xFF3F342DL),
    error = Color(0xFFF2B8B5L),
    onError = Color(0xFF601410L),
    errorContainer = Color(0xFF8C1D18L),
    onErrorContainer = Color(0xFFF9DEDCL),
    inverseSurface = Color(0xFFF4EAE0L),
    inverseOnSurface = Color(0xFF2B211BL),
    scrim = Color(0xFF0A0706L),
    surfaceTint = Color(accent.darkPrimary)
)
