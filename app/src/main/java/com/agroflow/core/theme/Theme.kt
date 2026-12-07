package com.agroflow.core.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.unit.dp

private val AgroFlowLightColorScheme = lightColorScheme(
    primary = AgroFlowGreen,
    onPrimary = AppleTextLight,
    primaryContainer = AgroFlowMintSurface,
    onPrimaryContainer = AgroFlowDeepGreen,
    secondary = AgroFlowForestGreen,
    onSecondary = AppleTextLight,
    secondaryContainer = AgroFlowMintSoft,
    onSecondaryContainer = AgroFlowDeepGreen,
    tertiary = AppleBlue,
    onTertiary = AppleTextLight,
    background = AgroFlowBackground,
    onBackground = AppleDarkGrey,
    surface = AgroFlowSurface,
    onSurface = AppleDarkGrey,
    surfaceVariant = AgroFlowBackground,
    onSurfaceVariant = AppleTextSecondary,
    outline = AgroFlowMintBorder,
    outlineVariant = GlassRimSubtleGreen,
    error = AppleRed,
    onError = AppleTextLight
)

private val AppleDarkColorScheme = darkColorScheme(
    primary = AppleGreen,
    onPrimary = AppleBlack,
    primaryContainer = AppleGreenDark,
    onPrimaryContainer = AppleGreen,

    secondary = AppleBlue,
    onSecondary = AppleTextLight,
    secondaryContainer = AppleBlueDark,
    onSecondaryContainer = AppleBlue,

    tertiary = ApplePurple,
    onTertiary = AppleTextLight,
    tertiaryContainer = ApplePurpleDark,
    onTertiaryContainer = ApplePurple,

    background = AppleBlack,
    onBackground = AppleTextLight,

    surface = AppleBlack,
    onSurface = AppleTextLight,

    surfaceVariant = AppleDarkGrey,
    onSurfaceVariant = AppleTextSecondary,

    outline = AppleBorderGrey,
    error = AppleRed,
    onError = AppleTextLight
)

private val LiquidGlassShapes = Shapes(
    extraSmall = RoundedCornerShape(10.dp),
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(30.dp)
)

@Composable
fun AgroFlowTheme(
    darkTheme: Boolean = false,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) AppleDarkColorScheme else AgroFlowLightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = LiquidGlassShapes,
        content = content
    )
}
