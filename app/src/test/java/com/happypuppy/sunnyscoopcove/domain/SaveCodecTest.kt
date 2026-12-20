package com.happypuppy.sunnyscoopcove.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SaveCodecTest {
    @Test
    fun roundTripPreservesFullSaveState() {
        val original = SaveState(
            seashells = 125,
            totalOrdersServed = 9,
            currentThreeStarStreak = 2,
            unlockedItemIds = Catalog.starterItemIds + setOf("flavor_mango_sunshine", "decor_string_lights"),
            unlockedPostcardIds = setOf("postcard_capy_sunhat", "postcard_otter_shell"),
            equippedAwningId = Catalog.DEFAULT_AWNING_ID,
            enabledDecorIds = setOf("decor_string_lights"),
            musicEnabled = false,
            sfxEnabled = true,
            hapticsEnabled = false
        )

        val decoded = SaveCodec.decodeOrDefault(SaveCodec.encode(original))
        assertEquals(original, decoded)
    }

    @Test
    fun malformedOrBlankJsonRecoversToDefault() {
        assertEquals(SaveState(), SaveCodec.decodeOrDefault(null))
        assertEquals(SaveState(), SaveCodec.decodeOrDefault(""))
        assertEquals(SaveState(), SaveCodec.decodeOrDefault("{not valid json"))
    }

    @Test
    fun sanitizeClampsNegativesRestoresStartersAndStripsInvalidIds() {
        val corrupt = """
            {
              "schemaVersion": 99,
              "seashells": -50,
              "totalOrdersServed": -3,
              "currentThreeStarStreak": -1,
              "unlockedItemIds": ["unknown_item"],
              "unlockedPostcardIds": ["unknown_postcard", "postcard_capy_sunhat"],
              "equippedAwningId": "awning_lavender_sky",
              "enabledDecorIds": ["decor_string_lights"],
              "musicEnabled": false
            }
        """.trimIndent()

        val decoded = SaveCodec.decodeOrDefault(corrupt)

        assertEquals(SaveState.CURRENT_SCHEMA_VERSION, decoded.schemaVersion)
        assertEquals(0, decoded.seashells)
        assertEquals(0, decoded.totalOrdersServed)
        assertEquals(0, decoded.currentThreeStarStreak)
        assertTrue(decoded.unlockedItemIds.containsAll(Catalog.starterItemIds))
        assertFalse("unknown_item" in decoded.unlockedItemIds)
        assertEquals(setOf("postcard_capy_sunhat"), decoded.unlockedPostcardIds)
        assertEquals(Catalog.DEFAULT_AWNING_ID, decoded.equippedAwningId)
        assertTrue(decoded.enabledDecorIds.isEmpty())
        assertFalse(decoded.musicEnabled)
    }
}
