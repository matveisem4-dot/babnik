package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val LastFrontColorScheme = darkColorScheme(
    primary = FrontAmber,
    onPrimary = FrontVoid,
    secondary = FrontOlive,
    onSecondary = FrontParchment,
    tertiary = FrontEmber,
    onTertiary = FrontParchment,
    background = FrontVoid,
    onBackground = FrontParchment,
    surface = FrontSurface,
    onSurface = FrontParchment,
    surfaceVariant = FrontSurfaceElevated,
    onSurfaceVariant = FrontMutedText,
    outline = FrontBorder,
    error = FrontCrimson,
    onError = FrontParchment
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = true,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = LastFrontColorScheme,
        typography = Typography,
        content = content
    )
}
