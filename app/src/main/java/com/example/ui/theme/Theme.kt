package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val FruitLightColorScheme = lightColorScheme(
    primary = BerryPrimary,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFFFD9E2),
    onPrimaryContainer = BerryPrimaryDark,
    secondary = OrchardGreen,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFD2F7D9),
    onSecondaryContainer = OrchardGreenDark,
    tertiary = SunnyGold,
    onTertiary = WarmBrownText,
    tertiaryContainer = Color(0xFFFFF0C2),
    onTertiaryContainer = WarmBrownText,
    background = CreamSurface,
    onBackground = WarmBrownText,
    surface = CreamCard,
    onSurface = WarmBrownText,
    surfaceVariant = Color(0xFFF5E6CC),
    onSurfaceVariant = WarmBrownMuted,
    outline = Color(0xFFD5B796)
)

private val AppShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(36.dp)
)

@Composable
fun FruitMatchManiaTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = FruitLightColorScheme,
        typography = AppTypography,
        shapes = AppShapes,
        content = content
    )
}
