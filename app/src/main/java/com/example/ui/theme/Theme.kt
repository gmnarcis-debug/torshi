package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val LightColors = lightColorScheme(
    primary = OlivePrimary,
    onPrimary = OnOlivePrimary,
    primaryContainer = OlivePrimaryContainer,
    onPrimaryContainer = OnOlivePrimaryContainer,
    secondary = DeepGreenSecondary,
    onSecondary = OnDeepGreenSecondary,
    secondaryContainer = DeepGreenSecondaryContainer,
    onSecondaryContainer = OnDeepGreenSecondaryContainer,
    tertiary = TomatoTertiary,
    onTertiary = OnTomatoTertiary,
    tertiaryContainer = TomatoTertiaryContainer,
    onTertiaryContainer = OnTomatoTertiaryContainer,
    background = CreamBackground,
    onBackground = OnCreamBackground,
    surface = WhiteSurface,
    onSurface = OnWhiteSurface,
    surfaceVariant = CreamSurfaceVariant,
    onSurfaceVariant = OnCreamSurfaceVariant,
    outline = CreamOutline,
    outlineVariant = CreamOutlineVariant
)

private val DarkColors = darkColorScheme(
    primary = DarkOlivePrimary,
    onPrimary = DarkOnOlivePrimary,
    primaryContainer = DarkOlivePrimaryContainer,
    onPrimaryContainer = DarkOnOlivePrimaryContainer,
    secondary = DarkDeepGreenSecondary,
    onSecondary = DarkOnDeepGreenSecondary,
    secondaryContainer = DarkDeepGreenSecondaryContainer,
    onSecondaryContainer = DarkOnDeepGreenSecondaryContainer,
    tertiary = DarkTomatoTertiary,
    onTertiary = DarkOnTomatoTertiary,
    tertiaryContainer = DarkTomatoTertiaryContainer,
    onTertiaryContainer = DarkOnTomatoTertiaryContainer,
    background = DarkBackground,
    onBackground = DarkOnBackground,
    surface = DarkSurface,
    onSurface = DarkOnSurface,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkOnSurfaceVariant,
    outline = DarkOutline,
    outlineVariant = DarkOutlineVariant
)

val TorshiShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun TorshiWorldTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColors else LightColors
    MaterialTheme(
        colorScheme = colorScheme,
        typography = TorshiTypography,
        shapes = TorshiShapes,
        content = content
    )
}
