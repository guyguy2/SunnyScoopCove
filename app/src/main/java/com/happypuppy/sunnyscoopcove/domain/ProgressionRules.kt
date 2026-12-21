package com.happypuppy.sunnyscoopcove.domain

object ProgressionRules {
    const val STREAK_INTERVAL = 3
    const val STREAK_BONUS_SHELLS = 10
    const val DUPLICATE_POSTCARD_BONUS_SHELLS = 8

    fun recordServedOrder(
        state: SaveState,
        order: OrderSpec,
        build: SundaeBuild
    ): ServedOrderOutcome {
        val score = SundaeScorer.score(order, build)
        val newTotalOrders = state.totalOrdersServed + 1

        val newStreak = if (score.stars == 3) state.currentThreeStarStreak + 1 else 0
        val streakBonusShells = if (newStreak > 0 && newStreak % STREAK_INTERVAL == 0) {
            STREAK_BONUS_SHELLS
        } else {
            0
        }

        val postcardId = order.customerPostcardId
        val postcardExists = postcardId in Catalog.postcardsById
        val alreadyCollected = postcardId in state.unlockedPostcardIds

        var unlockedPostcardId: String? = null
        var postcardBonusShells = 0
        val updatedPostcards = if (score.stars == 3 && postcardExists) {
            if (!alreadyCollected) {
                unlockedPostcardId = postcardId
                state.unlockedPostcardIds + postcardId
            } else {
                postcardBonusShells = DUPLICATE_POSTCARD_BONUS_SHELLS
                state.unlockedPostcardIds
            }
        } else {
            state.unlockedPostcardIds
        }

        val totalEarned = score.baseShells + score.perfectBonus + streakBonusShells + postcardBonusShells
        val nextState = state.copy(
            seashells = state.seashells + totalEarned,
            totalOrdersServed = newTotalOrders,
            currentThreeStarStreak = newStreak,
            unlockedPostcardIds = updatedPostcards
        )

        return ServedOrderOutcome(
            score = score,
            nextState = nextState,
            streakBonusShells = streakBonusShells,
            postcardBonusShells = postcardBonusShells,
            unlockedPostcardId = unlockedPostcardId
        )
    }

    fun purchaseItem(state: SaveState, itemId: String): PurchaseResult {
        val item = Catalog.itemsById[itemId] ?: return PurchaseResult.NotFound
        if (item.id in state.unlockedItemIds) return PurchaseResult.AlreadyOwned
        if (state.seashells < item.shellCost) {
            return PurchaseResult.NotEnoughShells(needed = item.shellCost, available = state.seashells)
        }

        val updatedAwning = if (item.category == ItemCategory.AWNING) item.id else state.equippedAwningId
        val updatedDecor = if (item.category == ItemCategory.DECOR) {
            state.enabledDecorIds + item.id
        } else {
            state.enabledDecorIds
        }

        val nextState = state.copy(
            seashells = state.seashells - item.shellCost,
            unlockedItemIds = state.unlockedItemIds + item.id,
            equippedAwningId = updatedAwning,
            enabledDecorIds = updatedDecor
        )
        return PurchaseResult.Success(nextState = nextState, item = item)
    }

    fun equipAwning(state: SaveState, awningId: String): SaveState {
        val item = Catalog.itemsById[awningId] ?: return state
        if (item.category != ItemCategory.AWNING) return state
        if (item.id !in state.unlockedItemIds) return state
        return state.copy(equippedAwningId = awningId)
    }

    fun toggleDecor(state: SaveState, decorId: String): SaveState {
        val item = Catalog.itemsById[decorId] ?: return state
        if (item.category != ItemCategory.DECOR) return state
        if (item.id !in state.unlockedItemIds) return state
        val nextDecor = if (decorId in state.enabledDecorIds) {
            state.enabledDecorIds - decorId
        } else {
            state.enabledDecorIds + decorId
        }
        return state.copy(enabledDecorIds = nextDecor)
    }

    fun recordTimedOutOrder(state: SaveState): SaveState =
        if (state.currentThreeStarStreak == 0) state
        else state.copy(currentThreeStarStreak = 0)

    fun resetProgress(state: SaveState, keepSettings: Boolean = true): SaveState =
        if (keepSettings) {
            SaveState(
                musicEnabled = state.musicEnabled,
                sfxEnabled = state.sfxEnabled,
                hapticsEnabled = state.hapticsEnabled
            )
        } else {
            SaveState()
        }
}
