package com.example.ucp2.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColorScheme = lightColorScheme(
    primary = ForestGreenPrimary,
    onPrimary = Color.White,
    primaryContainer = ForestGreenContainer,
    onPrimaryContainer = OnForestGreenContainer,
    secondary = WarmAmberSecondary,
    onSecondary = Color.White,
    secondaryContainer = WarmAmberContainer,
    onSecondaryContainer = OnWarmAmberContainer,
    tertiary = HarvestGoldTertiary,
    onTertiary = Color.White,
    tertiaryContainer = HarvestGoldContainer,
    background = BackgroundCream,
    onBackground = Color(0xFF191C19),
    surface = SurfaceWhite,
    onSurface = Color(0xFF191C19),
    error = ErrorRed,
    errorContainer = ErrorRedContainer
)

@Composable
fun TernakKUTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = LightColorScheme,
        typography = Typography,
        content = content
    )
}
