package com.foodprep.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val LightColorScheme = lightColorScheme(
    primary = Forest800,
    onPrimary = White,
    primaryContainer = Fresh100,
    onPrimaryContainer = Forest900,
    secondary = Fresh600,
    onSecondary = White,
    secondaryContainer = Cream100,
    onSecondaryContainer = Forest900,
    tertiary = Water700,
    onTertiary = White,
    tertiaryContainer = Water100,
    onTertiaryContainer = Water700,
    background = Cream50,
    onBackground = Ink900,
    surface = White,
    onSurface = Ink900,
    surfaceVariant = Cream100,
    onSurfaceVariant = Ink500,
    surfaceContainerLowest = White,
    surfaceContainerLow = Cream50,
    surfaceContainer = Cream100,
    surfaceContainerHigh = Cream200,
    outline = Cream300,
    outlineVariant = Cream200,
    error = Terracotta700,
    errorContainer = Terracotta100,
    onErrorContainer = Terracotta700
)

private val DarkColorScheme = darkColorScheme(
    primary = Fresh400,
    onPrimary = Forest950,
    primaryContainer = Forest800,
    onPrimaryContainer = Fresh100,
    secondary = Fresh500,
    onSecondary = Forest950,
    secondaryContainer = NightSurfaceRaised,
    onSecondaryContainer = Cream100,
    tertiary = Water100,
    onTertiary = Water700,
    background = NightCanvas,
    onBackground = Cream50,
    surface = NightSurface,
    onSurface = Cream50,
    surfaceVariant = NightSurfaceRaised,
    onSurfaceVariant = Ink300,
    surfaceContainerLowest = NightCanvas,
    surfaceContainerLow = NightSurface,
    surfaceContainer = NightSurfaceRaised,
    surfaceContainerHigh = NightOutline,
    outline = NightOutline,
    outlineVariant = NightSurfaceRaised,
    error = Terracotta100,
    errorContainer = Terracotta700,
    onErrorContainer = Terracotta100
)

val FoodPrepShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(30.dp)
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
        shapes = FoodPrepShapes,
        content = content
    )
}
