package com.happypuppy.sunnyscoopcove.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

object CovePalette {
    val SkyTop = Color(0xFFCFEFFF)
    val HorizonCream = Color(0xFFFFF4D6)
    val Ocean = Color(0xFF7EC8E3)
    val OceanCrest = Color(0xFFA8E0F0)
    val Sand = Color(0xFFF7E3C3)
    val CounterCream = Color(0xFFFFF8EE)
    val CounterTrim = Color(0xFFE8C9A3)
    val CoralBerry = Color(0xFFFF7B89)
    val BerryAccent = Color(0xFFC94058)
    val CoralBerryText = Color(0xFFB82E42)
    val MintSeafoam = Color(0xFF58C4B0)
    val SeafoamText = Color(0xFF1E6F61)
    val ShellGold = Color(0xFFFFB84D)
    val GoldText = Color(0xFF8F5A00)
    val TimerUrgent = Color(0xFFC43E52)
    val WarmInk = Color(0xFF4A3746)
    val SoftBerryContainer = Color(0xFFFFE4E8)
    val SoftMintContainer = Color(0xFFDDF5F0)
    val SurfaceCard = Color(0xFFFFFFFF)
}

internal val SunnyScoopColorScheme = lightColorScheme(
    primary = CovePalette.BerryAccent,
    onPrimary = Color.White,
    primaryContainer = CovePalette.SoftBerryContainer,
    onPrimaryContainer = CovePalette.WarmInk,
    secondary = CovePalette.MintSeafoam,
    onSecondary = CovePalette.WarmInk,
    secondaryContainer = CovePalette.SoftMintContainer,
    onSecondaryContainer = CovePalette.WarmInk,
    tertiary = CovePalette.ShellGold,
    onTertiary = CovePalette.WarmInk,
    background = CovePalette.CounterCream,
    onBackground = CovePalette.WarmInk,
    surface = CovePalette.CounterCream,
    onSurface = CovePalette.WarmInk,
    surfaceVariant = CovePalette.Sand,
    onSurfaceVariant = CovePalette.WarmInk,
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color.White,
    surfaceContainer = CovePalette.CounterCream,
    surfaceContainerHigh = CovePalette.Sand,
    surfaceContainerHighest = CovePalette.SoftBerryContainer,
    outline = CovePalette.CounterTrim,
    outlineVariant = CovePalette.CounterTrim.copy(alpha = 0.7f),
    error = CovePalette.CoralBerryText,
    onError = Color.White
)

private val SunnyScoopShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(28.dp)
)

@Composable
fun SunnyScoopCoveTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = SunnyScoopColorScheme,
        typography = CoveTypography,
        shapes = SunnyScoopShapes,
        content = content
    )
}
