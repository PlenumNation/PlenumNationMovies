package com.nh.plenumnationmovies.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import com.nh.plenumnationmovies.model.AppPreferences

@Composable
fun shouldUseDarkTheme(themeMode: Int): Boolean = when (themeMode) {
    AppPreferences.THEME_LIGHT -> false
    AppPreferences.THEME_DARK -> true
    else -> isSystemInDarkTheme()
}

@Composable
fun PlenumNationMoviesTheme(
    darkTheme: Boolean,
    accentIndex: Int,
    content: @Composable () -> Unit
) {
    val accent = accentFor(accentIndex)
    val colorScheme = if (darkTheme) deepDarkColorScheme(accent) else warmLightColorScheme(accent)
    MaterialTheme(
        colorScheme = colorScheme,
        typography = PlenumTypography,
        content = content
    )
}
