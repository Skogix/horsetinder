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

private val NeighLightColorScheme = lightColorScheme(
    primary = SaddleTerracotta,
    onPrimary = Color.White,
    primaryContainer = SaddleTerracottaLight,
    onPrimaryContainer = SaddleTerracottaDark,
    secondary = PastureSage,
    onSecondary = Color.White,
    secondaryContainer = PastureSageLight,
    onSecondaryContainer = Color(0xFF143C27),
    tertiary = SunsetGold,
    onTertiary = Color(0xFF2B1900),
    tertiaryContainer = SunsetGoldLight,
    onTertiaryContainer = Color(0xFF5C3800),
    background = OatCream,
    onBackground = EspressoInk,
    surface = AlabasterCard,
    onSurface = EspressoInk,
    surfaceVariant = WarmHayContainer,
    onSurfaceVariant = ChestnutMuted,
    outline = SaddleBorder,
    outlineVariant = Color(0xFFEDE2D6),
    error = WhoaCrimson,
    onError = Color.White
)

private val NeighDarkColorScheme = darkColorScheme(
    primary = CoralEmber,
    onPrimary = Color(0xFF3E1005),
    primaryContainer = Color(0xFF5D2214),
    onPrimaryContainer = SaddleTerracottaLight,
    secondary = MeadowMint,
    onSecondary = Color(0xFF0A331E),
    secondaryContainer = Color(0xFF1E4932),
    onSecondaryContainer = PastureSageLight,
    tertiary = SunsetGoldBright,
    onTertiary = Color(0xFF3B2400),
    tertiaryContainer = Color(0xFF553708),
    onTertiaryContainer = SunsetGoldLight,
    background = MidnightStableBg,
    onBackground = CreamTextDark,
    surface = MidnightSaddleSurface,
    onSurface = CreamTextDark,
    surfaceVariant = MidnightHayContainer,
    onSurfaceVariant = SandMutedDark,
    outline = MidnightBorder,
    outlineVariant = Color(0xFF352821),
    error = Color(0xFFFF7A7A),
    onError = Color(0xFF4A0808)
)

val NeighShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(36.dp)
)

@Composable
fun NeighTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) NeighDarkColorScheme else NeighLightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = NeighTypography,
        shapes = NeighShapes,
        content = content
    )
}
