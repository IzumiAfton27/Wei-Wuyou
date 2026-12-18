package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val NocturnalAnimeColorScheme = darkColorScheme(
    primary = CempasuchilGold,
    onPrimary = ObsidianNight,
    primaryContainer = ColorTokens.PrimaryContainer,
    onPrimaryContainer = SolarAmber,
    secondary = VioletRune,
    onSecondary = ObsidianNight,
    secondaryContainer = ColorTokens.SecondaryContainer,
    onSecondaryContainer = TextPrimaryDark,
    tertiary = SakuraRose,
    onTertiary = ObsidianNight,
    tertiaryContainer = ColorTokens.TertiaryContainer,
    onTertiaryContainer = TextPrimaryDark,
    background = ObsidianNight,
    onBackground = TextPrimaryDark,
    surface = ObsidianSurface,
    onSurface = TextPrimaryDark,
    surfaceVariant = ObsidianCard,
    onSurfaceVariant = TextSecondaryDark,
    outline = ObsidianBorder
)

private object ColorTokens {
    val PrimaryContainer = androidx.compose.ui.graphics.Color(0xFF3E260A)
    val SecondaryContainer = androidx.compose.ui.graphics.Color(0xFF331C57)
    val TertiaryContainer = androidx.compose.ui.graphics.Color(0xFF4C1732)
}

val AppShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun NocheDeMuertosTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = NocturnalAnimeColorScheme,
        typography = AppTypography,
        shapes = AppShapes,
        content = content
    )
}
