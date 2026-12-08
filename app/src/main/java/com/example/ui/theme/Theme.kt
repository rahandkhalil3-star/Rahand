package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val HalabjaDarkColorScheme = darkColorScheme(
    primary = Color(0xFF52B788),
    onPrimary = Color(0xFF081C15),
    primaryContainer = HalabjaEmerald,
    onPrimaryContainer = HalabjaEmeraldSoft,
    secondary = HawramanGold,
    onSecondary = DeepSlate,
    secondaryContainer = Color(0xFF4A3510),
    onSecondaryContainer = HawramanGoldLight,
    tertiary = Color(0xFFF87171),
    onTertiary = Color(0xFF450A0A),
    tertiaryContainer = Color(0xFF7F1D1D),
    onTertiaryContainer = PomegranateSoft,
    background = DarkForestSurface,
    onBackground = DarkTextPrimary,
    surface = DarkForestCard,
    onSurface = DarkTextPrimary,
    surfaceVariant = Color(0xFF203329),
    onSurfaceVariant = DarkTextSecondary,
    outline = Color(0xFF3A5245)
)

private val HalabjaLightColorScheme = lightColorScheme(
    primary = HalabjaEmerald,
    onPrimary = Color.White,
    primaryContainer = HalabjaEmeraldSoft,
    onPrimaryContainer = HalabjaEmerald,
    secondary = HawramanGold,
    onSecondary = DeepSlate,
    secondaryContainer = HawramanGoldLight,
    onSecondaryContainer = Color(0xFF5C3D06),
    tertiary = PomegranateCrimson,
    onTertiary = Color.White,
    tertiaryContainer = PomegranateSoft,
    onTertiaryContainer = PomegranateCrimson,
    background = WarmParchment,
    onBackground = DeepSlate,
    surface = Color.White,
    onSurface = DeepSlate,
    surfaceVariant = WarmSand,
    onSurfaceVariant = MutedStone,
    outline = Color(0xFFD6CEC0)
)

val HalabjaShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun HalabjaQuestTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) HalabjaDarkColorScheme else HalabjaLightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = HalabjaTypography,
        shapes = HalabjaShapes,
        content = content
    )
}
