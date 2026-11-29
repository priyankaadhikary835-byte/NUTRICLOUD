package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val NutriLightColorScheme = lightColorScheme(
    primary = NutriGreenPrimary,
    onPrimary = Color.White,
    primaryContainer = NutriGreenContainer,
    onPrimaryContainer = NutriOnGreenContainer,
    secondary = NutriBlueSecondary,
    onSecondary = Color.White,
    secondaryContainer = NutriBlueContainer,
    onSecondaryContainer = NutriOnBlueContainer,
    tertiary = NutriTealTertiary,
    onTertiary = Color.White,
    tertiaryContainer = NutriTealContainer,
    onTertiaryContainer = NutriOnTealContainer,
    background = NutriBackground,
    onBackground = NutriTextPrimary,
    surface = NutriSurface,
    onSurface = NutriTextPrimary,
    surfaceVariant = NutriSurfaceVariant,
    onSurfaceVariant = NutriTextSecondary,
    outline = NutriOutline,
    outlineVariant = NutriOutlineVariant,
    error = NutriError,
    onError = Color.White,
    errorContainer = NutriErrorContainer,
    onErrorContainer = Color(0xFF7F1D1D)
)

val NutriShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun NutriCloudTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = NutriLightColorScheme,
        typography = Typography,
        shapes = NutriShapes,
        content = content
    )
}
