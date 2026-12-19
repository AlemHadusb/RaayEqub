package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val RaayLightColorScheme = lightColorScheme(
    primary = DarkGreenPrimary,
    onPrimary = Color.White,
    primaryContainer = SoftGreenContainer,
    onPrimaryContainer = DarkGreenDeep,
    secondary = LightGreenAccent,
    onSecondary = Color.White,
    secondaryContainer = MintGreenChip,
    onSecondaryContainer = DarkGreenDeep,
    tertiary = GoldDeep,
    onTertiary = Color.White,
    tertiaryContainer = GoldContainer,
    onTertiaryContainer = Color(0xFF473300),
    background = CreamBackground,
    onBackground = TextPrimary,
    surface = PureWhiteSurface,
    onSurface = TextPrimary,
    surfaceVariant = SoftOliveSurface,
    onSurfaceVariant = TextSecondary,
    outline = CardOutline,
    outlineVariant = Color(0xFFE4EBE3),
    error = NegativeRed,
    onError = Color.White,
    errorContainer = NegativeRedContainer,
    onErrorContainer = Color(0xFF7F0000)
)

val RaayShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun RaayEqubTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = RaayLightColorScheme,
        typography = AppTypography,
        shapes = RaayShapes,
        content = content
    )
}
