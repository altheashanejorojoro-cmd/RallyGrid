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

private val DarkColorScheme = darkColorScheme(
    primary = CourtLimeBright,
    onPrimary = CourtForestDark,
    primaryContainer = CourtEmeraldDeep,
    onPrimaryContainer = CourtMintContainer,
    secondary = PickleballYellow,
    onSecondary = PickleballAmberInk,
    secondaryContainer = Color(0xFF473700),
    onSecondaryContainer = PickleballSunContainer,
    tertiary = Color(0xFF5EEAD4),
    onTertiary = NetTealDark,
    tertiaryContainer = Color(0xFF134E4A),
    onTertiaryContainer = NetTealContainer,
    background = CourtCanvasDark,
    onBackground = CourtInkDark,
    surface = CourtSurfaceDark,
    onSurface = CourtInkDark,
    surfaceVariant = CourtSurfaceVariantDark,
    onSurfaceVariant = CourtMutedInkDark,
    outline = CourtOutlineDark,
    error = AlertCoralDark,
    onError = Color(0xFF450A0A)
)

private val LightColorScheme = lightColorScheme(
    primary = CourtEmerald,
    onPrimary = Color.White,
    primaryContainer = CourtMintContainer,
    onPrimaryContainer = CourtForestDark,
    secondary = PickleballGold,
    onSecondary = PickleballAmberInk,
    secondaryContainer = PickleballSunContainer,
    onSecondaryContainer = PickleballAmberInk,
    tertiary = NetTeal,
    onTertiary = Color.White,
    tertiaryContainer = NetTealContainer,
    onTertiaryContainer = NetTealDark,
    background = CourtCanvasLight,
    onBackground = CourtInkLight,
    surface = CourtSurfaceLight,
    onSurface = CourtInkLight,
    surfaceVariant = CourtSurfaceVariantLight,
    onSurfaceVariant = CourtMutedInkLight,
    outline = CourtOutlineLight,
    error = AlertCoral,
    onError = Color.White,
    errorContainer = AlertCoralContainer,
    onErrorContainer = Color(0xFF7F1D1D)
)

val PickleballShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun DonaCourtTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = AppTypography,
        shapes = PickleballShapes,
        content = content
    )
}
