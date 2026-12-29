package com.foodprep.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val ColorSurfaceVariantLight = androidx.compose.ui.graphics.Color(0xFFEAF0EC)

private val LightColorScheme = lightColorScheme(
    primary = Forest800,
    onPrimary = White,
    primaryContainer = Forest100,
    onPrimaryContainer = Forest900,
    secondary = Amber600,
    onSecondary = White,
    secondaryContainer = Amber100,
    onSecondaryContainer = Amber700,
    tertiary = Water700,
    onTertiary = White,
    tertiaryContainer = Water100,
    onTertiaryContainer = Water700,
    background = Forest50,
    onBackground = Slate900,
    surface = White,
    onSurface = Slate900,
    surfaceVariant = ColorSurfaceVariantLight,
    onSurfaceVariant = Slate600,
    outline = Slate200,
    error = Crimson700,
    errorContainer = Crimson100,
    onErrorContainer = Crimson700
)

private val DarkColorScheme = darkColorScheme(
    primary = Forest200,
    onPrimary = Forest900,
    primaryContainer = Forest800,
    onPrimaryContainer = Forest100,
    secondary = Amber500,
    onSecondary = Slate950,
    secondaryContainer = Amber700,
    onSecondaryContainer = Amber100,
    tertiary = Water100,
    onTertiary = Water700,
    background = Slate950,
    onBackground = Forest50,
    surface = Slate900,
    onSurface = Forest50,
    surfaceVariant = Slate800,
    onSurfaceVariant = Slate400,
    outline = Slate800,
    error = Crimson100,
    errorContainer = Crimson700,
    onErrorContainer = Crimson100
)

@Composable
fun FoodPrepTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = FoodPrepTypography,
        content = content
    )
}
