package com.happypuppy.sunnyscoopcove.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * JVM unit guards enforcing Sunny Scoop Cove's Material 3 typography invariants:
 * - Complete 15/15 M3 slot coverage with explicit [CoveFontFamily]
 * - Unspecified colors so M3 LocalContentColor works across all surfaces
 * - Minimum 12.sp text size across all slots (including labelSmall >= 12.sp / 16.sp)
 * - Safe line-height ratios (>= 1.12x display, >= 1.20x body/label)
 * - Readable weights (>= 400) on body and label slots
 * - Tabular numeral helper for timers, scores, and seashell counters
 */
class TypographyGuardTest {

    private val displaySlots: List<Pair<String, TextStyle>> = listOf(
        "displayLarge" to CoveTypography.displayLarge,
        "displayMedium" to CoveTypography.displayMedium,
        "displaySmall" to CoveTypography.displaySmall,
        "headlineLarge" to CoveTypography.headlineLarge,
        "headlineMedium" to CoveTypography.headlineMedium,
        "headlineSmall" to CoveTypography.headlineSmall,
        "titleLarge" to CoveTypography.titleLarge,
    )

    private val bodyAndLabelSlots: List<Pair<String, TextStyle>> = listOf(
        "titleMedium" to CoveTypography.titleMedium,
        "titleSmall" to CoveTypography.titleSmall,
        "bodyLarge" to CoveTypography.bodyLarge,
        "bodyMedium" to CoveTypography.bodyMedium,
        "bodySmall" to CoveTypography.bodySmall,
        "labelLarge" to CoveTypography.labelLarge,
        "labelMedium" to CoveTypography.labelMedium,
        "labelSmall" to CoveTypography.labelSmall,
    )

    @Test
    fun all15Slots_populateExpectedFontFamily() {
        val allSlots = displaySlots + bodyAndLabelSlots
        assertEquals(15, allSlots.size)
        allSlots.forEach { (name, style) ->
            assertEquals("$name should use CoveFontFamily", CoveFontFamily, style.fontFamily)
            assertNotEquals("$name must not silently fall back to FontFamily.Default", FontFamily.Default, style.fontFamily)
        }
    }

    @Test
    fun all15Slots_doNotHardcodeColor() {
        (displaySlots + bodyAndLabelSlots).forEach { (name, style) ->
            assertEquals(
                "$name must leave color as Color.Unspecified so LocalContentColor works",
                Color.Unspecified,
                style.color,
            )
        }
    }

    @Test
    fun all15Slots_meetMinimumSizeAndSafeLineHeightRatios() {
        (displaySlots + bodyAndLabelSlots).forEach { (name, style) ->
            assertTrue("$name must define explicit sp fontSize", style.fontSize.isSp)
            assertTrue(
                "$name fontSize (${style.fontSize}) must be >= 12.sp",
                style.fontSize.value >= 12f,
            )
            assertTrue("$name must define explicit sp lineHeight", style.lineHeight.isSp)
        }
        assertTrue(
            "labelSmall fontSize (${CoveTypography.labelSmall.fontSize}) must be >= 12.sp",
            CoveTypography.labelSmall.fontSize.value >= 12f,
        )
        assertTrue(
            "labelSmall lineHeight (${CoveTypography.labelSmall.lineHeight}) must be >= 16.sp",
            CoveTypography.labelSmall.lineHeight.value >= 16f,
        )
        displaySlots.forEach { (name, style) ->
            assertTrue(
                "$name lineHeight (${style.lineHeight}) should be >= 1.12x fontSize (${style.fontSize})",
                style.lineHeight.value >= style.fontSize.value * 1.12f,
            )
        }
        bodyAndLabelSlots.forEach { (name, style) ->
            assertTrue(
                "$name lineHeight (${style.lineHeight}) should be >= 1.20x fontSize (${style.fontSize})",
                style.lineHeight.value >= style.fontSize.value * 1.20f,
            )
            val weight = style.fontWeight?.weight ?: FontWeight.Normal.weight
            assertTrue(
                "$name weight ($weight) must be >= 400 for reliable legibility",
                weight >= 400,
            )
        }
    }

    @Test
    fun tabularHelper_appliesTnumFeature() {
        assertEquals("tnum", CoveTypography.titleMedium.tabular().fontFeatureSettings)
        assertEquals("tnum", CoveTypography.labelLarge.tabular().fontFeatureSettings)
    }
}
