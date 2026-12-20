package com.happypuppy.sunnyscoopcove.domain

import kotlinx.serialization.json.Json

object SaveCodec {
    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    fun encode(state: SaveState): String = json.encodeToString(state)

    fun decodeOrDefault(raw: String?): SaveState {
        if (raw.isNullOrBlank()) return SaveState()
        return runCatching {
            val decoded = json.decodeFromString<SaveState>(raw)
            sanitize(decoded)
        }.getOrDefault(SaveState())
    }

    private fun sanitize(state: SaveState): SaveState {
        val validItems = state.unlockedItemIds.filterTo(mutableSetOf()) { it in Catalog.itemsById }
        validItems.addAll(Catalog.starterItemIds)

        val validPostcards = state.unlockedPostcardIds.filterTo(mutableSetOf()) { it in Catalog.postcardsById }

        val validAwning = if (
            state.equippedAwningId in validItems &&
            Catalog.itemsById[state.equippedAwningId]?.category == ItemCategory.AWNING
        ) {
            state.equippedAwningId
        } else {
            Catalog.DEFAULT_AWNING_ID
        }

        val validDecor = state.enabledDecorIds.filterTo(mutableSetOf()) {
            it in validItems && Catalog.itemsById[it]?.category == ItemCategory.DECOR
        }

        return state.copy(
            schemaVersion = SaveState.CURRENT_SCHEMA_VERSION,
            seashells = state.seashells.coerceAtLeast(0),
            totalOrdersServed = state.totalOrdersServed.coerceAtLeast(0),
            currentThreeStarStreak = state.currentThreeStarStreak.coerceAtLeast(0),
            unlockedItemIds = validItems,
            unlockedPostcardIds = validPostcards,
            equippedAwningId = validAwning,
            enabledDecorIds = validDecor
        )
    }
}
