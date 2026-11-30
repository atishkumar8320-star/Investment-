package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val InvestDarkColorScheme = darkColorScheme(
    primary = LuxuryGold,
    onPrimary = DeepForestBg,
    primaryContainer = GoldSurface,
    onPrimaryContainer = ChampagneGold,
    secondary = MintGain,
    onSecondary = DeepForestBg,
    secondaryContainer = MintContainer,
    onSecondaryContainer = MintGain,
    tertiary = ChampagneGold,
    onTertiary = DeepForestBg,
    tertiaryContainer = EmeraldCardElevated,
    onTertiaryContainer = WarmIvory,
    background = DeepForestBg,
    onBackground = WarmIvory,
    surface = DeepForestSurface,
    onSurface = WarmIvory,
    surfaceVariant = EmeraldCard,
    onSurfaceVariant = SageMutedText,
    surfaceContainerLowest = DeepForestBg,
    surfaceContainerLow = DeepForestSurface,
    surfaceContainer = EmeraldCard,
    surfaceContainerHigh = EmeraldCardElevated,
    surfaceContainerHighest = Color(0xFF1A4634),
    outline = EmeraldBorder,
    outlineVariant = SubtleDivider,
    error = CoralLoss,
    onError = DeepForestBg,
    errorContainer = CoralContainer,
    onErrorContainer = CoralLoss
)

val InvestShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun InvestMoneyTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = InvestDarkColorScheme,
        typography = InvestTypography,
        shapes = InvestShapes,
        content = content
    )
}
