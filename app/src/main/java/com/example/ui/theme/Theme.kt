package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val EliteFitColorScheme = darkColorScheme(
    primary = EliteGold,
    onPrimary = NavyAbyss,
    primaryContainer = GoldContainer,
    onPrimaryContainer = BrightGold,
    secondary = EliteWhite,
    onSecondary = NavyAbyss,
    secondaryContainer = NavyCardElevated,
    onSecondaryContainer = SoftWhite,
    tertiary = BrightGold,
    onTertiary = NavyAbyss,
    tertiaryContainer = NavyMutedSurface,
    onTertiaryContainer = EliteWhite,
    background = NavyPrimaryBg,
    onBackground = EliteWhite,
    surface = NavyCard,
    onSurface = EliteWhite,
    surfaceVariant = NavyCardElevated,
    onSurfaceVariant = SlateWhite,
    outline = NavySurfaceStroke,
    outlineVariant = NavyMutedSurface,
    error = BrightGold,
    onError = NavyAbyss,
    errorContainer = GoldContainer,
    onErrorContainer = EliteWhite
)

val EliteFitShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(30.dp)
)

@Composable
fun EliteFitTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = EliteFitColorScheme,
        typography = EliteFitTypography,
        shapes = EliteFitShapes,
        content = content
    )
}
