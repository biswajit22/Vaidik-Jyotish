package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val NaturalTonesColorScheme = lightColorScheme(
    primary = NaturalOchrePrimary,
    onPrimary = Color.White,
    primaryContainer = NaturalPillGold,
    onPrimaryContainer = NaturalOchrePrimary,
    secondary = NaturalSaffronAccent,
    onSecondary = Color.White,
    tertiary = VermillionRed,
    onTertiary = Color.White,
    background = NaturalWarmBg,
    onBackground = NaturalDeepBrownPoint,
    surface = NaturalSoftAmberBg,
    onSurface = NaturalDeepBrownPoint,
    surfaceVariant = NaturalWhite,
    onSurfaceVariant = NaturalMutedBrown,
    outline = NaturalBorderSand
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = false, // Default false to showcase beautiful Natural Tones Light Theme
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = NaturalTonesColorScheme,
        typography = Typography,
        content = content
    )
}
