package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val LastFrontDarkColorScheme = darkColorScheme(
    primary = CrimsonBanner,
    onPrimary = BoneWhite,
    primaryContainer = CrimsonDeep,
    onPrimaryContainer = BoneWhite,
    secondary = BrassOchre,
    onSecondary = ObsidianMap,
    secondaryContainer = ColorTokens.BrassContainer,
    onSecondaryContainer = BrassOchre,
    tertiary = FieldOlive,
    onTertiary = BoneWhite,
    tertiaryContainer = OliveMuted,
    onTertiaryContainer = BoneWhite,
    background = ObsidianMap,
    onBackground = BoneWhite,
    surface = SlatePanel,
    onSurface = BoneWhite,
    surfaceVariant = TrenchCard,
    onSurfaceVariant = AshGrey,
    surfaceContainerLowest = ObsidianMap,
    surfaceContainerLow = SlatePanel,
    surfaceContainer = TrenchCard,
    surfaceContainerHigh = BunkerPanel,
    surfaceContainerHighest = FieldBorder,
    outline = FieldBorder,
    outlineVariant = ColorTokens.SubtleLine,
    error = DangerAmber,
    onError = ObsidianMap,
)

private object ColorTokens {
    val BrassContainer = androidx.compose.ui.graphics.Color(0xFF3A311D)
    val SubtleLine = androidx.compose.ui.graphics.Color(0xFF28302A)
}

val LastFrontShapes = Shapes(
    extraSmall = RoundedCornerShape(2.dp),
    small = RoundedCornerShape(4.dp),
    medium = RoundedCornerShape(6.dp),
    large = RoundedCornerShape(8.dp),
    extraLarge = RoundedCornerShape(12.dp),
)

@Composable
fun LastFrontTheme(
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = LastFrontDarkColorScheme,
        typography = LastFrontTypography,
        shapes = LastFrontShapes,
        content = content,
    )
}
