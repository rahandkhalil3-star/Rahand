package com.halabja.admin.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val AdminDarkColorScheme = darkColorScheme(
    primary = Color(0xFFEF4444),
    onPrimary = Color(0xFF450A0A),
    primaryContainer = AdminCrimson,
    onPrimaryContainer = AdminCrimsonSoft,
    secondary = Color(0xFF52B788),
    onSecondary = Color(0xFF081C15),
    secondaryContainer = HalabjaEmerald,
    onSecondaryContainer = HalabjaEmeraldSoft,
    tertiary = HawramanGold,
    onTertiary = DeepSlate,
    background = DarkSurface,
    onBackground = DarkTextPrimary,
    surface = DarkCard,
    onSurface = DarkTextPrimary,
    surfaceVariant = Color(0xFF2D2326),
    onSurfaceVariant = DarkTextSecondary,
    outline = Color(0xFF524347)
)

private val AdminLightColorScheme = lightColorScheme(
    primary = AdminCrimson,
    onPrimary = Color.White,
    primaryContainer = AdminCrimsonSoft,
    onPrimaryContainer = AdminCrimson,
    secondary = HalabjaEmerald,
    onSecondary = Color.White,
    secondaryContainer = HalabjaEmeraldSoft,
    onSecondaryContainer = HalabjaEmerald,
    tertiary = HawramanGold,
    onTertiary = DeepSlate,
    background = WarmParchment,
    onBackground = DeepSlate,
    surface = Color.White,
    onSurface = DeepSlate,
    surfaceVariant = WarmSand,
    onSurfaceVariant = MutedStone,
    outline = Color(0xFFD6CEC0)
)

val AdminShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp)
)

@Composable
fun HalabjaAdminTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) AdminDarkColorScheme else AdminLightColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = AdminTypography,
        shapes = AdminShapes,
        content = content
    )
}
