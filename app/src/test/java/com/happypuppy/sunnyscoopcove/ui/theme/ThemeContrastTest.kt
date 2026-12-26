package com.happypuppy.sunnyscoopcove.ui.theme

import androidx.compose.ui.graphics.Color
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import org.junit.Assert.assertTrue
import org.junit.Test

class ThemeContrastTest {

    private fun linearize(channel: Float): Double =
        if (channel <= 0.03928f) channel / 12.92 else ((channel + 0.055) / 1.055).pow(2.4)

    private fun relativeLuminance(color: Color): Double =
        0.2126 * linearize(color.red) +
            0.7152 * linearize(color.green) +
            0.0722 * linearize(color.blue)

    private fun contrastRatio(fg: Color, bg: Color): Double {
        val l1 = relativeLuminance(fg)
        val l2 = relativeLuminance(bg)
        return (max(l1, l2) + 0.05) / (min(l1, l2) + 0.05)
    }

    @Test
    fun colorSchemeTextPairsMeetWcagAA() {
        val scheme = SunnyScoopColorScheme
        val pairs = listOf(
            "onPrimary / primary" to (scheme.onPrimary to scheme.primary),
            "onPrimaryContainer / primaryContainer" to (scheme.onPrimaryContainer to scheme.primaryContainer),
            "onSecondary / secondary" to (scheme.onSecondary to scheme.secondary),
            "onSecondaryContainer / secondaryContainer" to (scheme.onSecondaryContainer to scheme.secondaryContainer),
            "onTertiary / tertiary" to (scheme.onTertiary to scheme.tertiary),
            "onBackground / background" to (scheme.onBackground to scheme.background),
            "onSurface / surface" to (scheme.onSurface to scheme.surface),
            "onSurfaceVariant / surfaceVariant" to (scheme.onSurfaceVariant to scheme.surfaceVariant),
            "onError / error" to (scheme.onError to scheme.error)
        )

        pairs.forEach { (label, pair) ->
            val ratio = contrastRatio(pair.first, pair.second)
            assertTrue(
                "$label contrast ratio %.2f:1 is below WCAG AA 4.5:1".format(ratio),
                ratio >= 4.5
            )
        }
    }

    @Test
    fun ctaAndDestructiveButtonTokensMeetWcagAA() {
        val pairs = listOf(
            "White on BerryAccent (primary CTA)" to (Color.White to CovePalette.BerryAccent),
            "BerryAccent on CounterCream" to (CovePalette.BerryAccent to CovePalette.CounterCream),
            "WarmInk on MintSeafoam (Free Play CTA)" to (CovePalette.WarmInk to CovePalette.MintSeafoam),
            "CoralBerryText on SurfaceCard (Reset action)" to (CovePalette.CoralBerryText to CovePalette.SurfaceCard),
            "CoralBerryText on CounterCream" to (CovePalette.CoralBerryText to CovePalette.CounterCream),
            "White on TimerUrgent (Retry / Reset confirm)" to (Color.White to CovePalette.TimerUrgent),
            "White on SeafoamText (Parental gate / checked switch)" to (Color.White to CovePalette.SeafoamText),
            "SeafoamText on CounterCream (Section heading)" to (CovePalette.SeafoamText to CovePalette.CounterCream),
            "WarmInk on SoftMintContainer" to (CovePalette.WarmInk to CovePalette.SoftMintContainer),
            "WarmInk on SoftBerryContainer" to (CovePalette.WarmInk to CovePalette.SoftBerryContainer),
            "WarmInk on Sand" to (CovePalette.WarmInk to CovePalette.Sand)
        )

        pairs.forEach { (label, pair) ->
            val ratio = contrastRatio(pair.first, pair.second)
            assertTrue(
                "$label contrast ratio %.2f:1 is below WCAG AA 4.5:1".format(ratio),
                ratio >= 4.5
            )
        }
    }
}
