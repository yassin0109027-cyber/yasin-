package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val MajdLightColorScheme = lightColorScheme(
    primary = MajdGoldPrimary,
    onPrimary = MajdOnGold,
    primaryContainer = MajdChampagneContainer,
    onPrimaryContainer = MajdInkPrimary,
    secondary = MajdRoseDeep,
    onSecondary = MajdOnGold,
    secondaryContainer = MajdBlushSurface,
    onSecondaryContainer = MajdInkPrimary,
    tertiary = MajdGoldDeep,
    onTertiary = MajdOnGold,
    tertiaryContainer = MajdBlushAccent,
    onTertiaryContainer = MajdInkPrimary,
    background = MajdAlabasterBg,
    onBackground = MajdInkPrimary,
    surface = MajdCardWhite,
    onSurface = MajdInkPrimary,
    surfaceVariant = MajdSurfaceSoft,
    onSurfaceVariant = MajdInkSecondary,
    outline = MajdHairline,
    outlineVariant = MajdHairline,
    error = MajdError,
    onError = MajdOnGold,
    errorContainer = MajdErrorBg,
    onErrorContainer = MajdError,
)

private val MajdDarkColorScheme = darkColorScheme(
    primary = MajdGoldSoft,
    onPrimary = MajdDarkBg,
    primaryContainer = MajdGoldDeep,
    onPrimaryContainer = MajdDarkInk,
    secondary = MajdBlushAccent,
    onSecondary = MajdDarkBg,
    secondaryContainer = MajdDarkCard,
    onSecondaryContainer = MajdDarkInk,
    tertiary = MajdGoldPrimary,
    onTertiary = MajdDarkBg,
    background = MajdDarkBg,
    onBackground = MajdDarkInk,
    surface = MajdDarkSurface,
    onSurface = MajdDarkInk,
    surfaceVariant = MajdDarkCard,
    onSurfaceVariant = MajdDarkMuted,
    outline = MajdDarkBorder,
    outlineVariant = MajdDarkBorder,
    error = MajdError,
    onError = MajdOnGold,
)

val MajdShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun MajdAlShamTheme(
    darkTheme: Boolean = false, // Faithful to the sunlit alabaster & gold mockup aesthetic
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) MajdDarkColorScheme else MajdLightColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = MajdTypography,
        shapes = MajdShapes,
        content = content,
    )
}
