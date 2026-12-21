package com.happypuppy.sunnyscoopcove.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ProgressionRulesTest {
    private val order = OrderSpec(
        customerPostcardId = "postcard_capy_sunhat",
        vesselId = "vessel_waffle_cone",
        scoopFlavorIds = listOf("flavor_vanilla_pearl"),
        syrupId = "syrup_chocolate_drift",
        toppingIds = listOf("topping_cherry"),
        sprinkleId = null
    )

    private val perfectBuild = SundaeBuild(
        vesselId = order.vesselId,
        scoopFlavorIds = order.scoopFlavorIds,
        syrupId = order.syrupId,
        toppingIds = order.toppingIds,
        sprinkleId = null
    )

    private val oneStarBuild = SundaeBuild(
        vesselId = "vessel_beach_cup",
        scoopFlavorIds = listOf("flavor_mint_seafoam")
    )

    @Test
    fun firstThreeStarOrderUnlocksPostcardWithoutDuplicateBonus() {
        val outcome = ProgressionRules.recordServedOrder(SaveState(), order, perfectBuild)

        assertEquals("postcard_capy_sunhat", outcome.unlockedPostcardId)
        assertEquals(0, outcome.postcardBonusShells)
        assertEquals(0, outcome.streakBonusShells)
        assertEquals(20, outcome.totalShellsEarned) // 15 base + 5 perfect
        assertEquals(1, outcome.nextState.totalOrdersServed)
        assertEquals(1, outcome.nextState.currentThreeStarStreak)
        assertTrue("postcard_capy_sunhat" in outcome.nextState.unlockedPostcardIds)
    }

    @Test
    fun thirdConsecutiveThreeStarAwardsStreakBonusAndDuplicatePostcardBonus() {
        val afterOne = ProgressionRules.recordServedOrder(SaveState(), order, perfectBuild).nextState
        val afterTwo = ProgressionRules.recordServedOrder(afterOne, order, perfectBuild)
        assertEquals(8, afterTwo.postcardBonusShells)
        assertNull(afterTwo.unlockedPostcardId)
        assertEquals(0, afterTwo.streakBonusShells)

        val afterThree = ProgressionRules.recordServedOrder(afterTwo.nextState, order, perfectBuild)
        assertEquals(10, afterThree.streakBonusShells)
        assertEquals(8, afterThree.postcardBonusShells)
        assertEquals(38, afterThree.totalShellsEarned) // 15 + 5 + 10 + 8
        assertEquals(3, afterThree.nextState.currentThreeStarStreak)
    }

    @Test
    fun nonThreeStarOrderResetsStreakWithoutNegativePenalty() {
        val state = SaveState(currentThreeStarStreak = 2, seashells = 10)
        val outcome = ProgressionRules.recordServedOrder(state, order, oneStarBuild)

        assertEquals(0, outcome.nextState.currentThreeStarStreak)
        assertEquals(16, outcome.nextState.seashells) // 10 + 6 cozy floor
        assertEquals(1, outcome.nextState.totalOrdersServed)
    }

    @Test
    fun purchaseHandlesSuccessInsufficientAlreadyOwnedAndNotFound() {
        val poor = SaveState(seashells = 10)
        val notEnough = ProgressionRules.purchaseItem(poor, "flavor_mango_sunshine")
        assertTrue(notEnough is PurchaseResult.NotEnoughShells)

        val rich = SaveState(seashells = 200)
        val bought = ProgressionRules.purchaseItem(rich, "flavor_mango_sunshine")
        assertTrue(bought is PurchaseResult.Success)
        val afterBuy = (bought as PurchaseResult.Success).nextState
        assertEquals(170, afterBuy.seashells)
        assertTrue("flavor_mango_sunshine" in afterBuy.unlockedItemIds)

        assertEquals(PurchaseResult.AlreadyOwned, ProgressionRules.purchaseItem(afterBuy, "flavor_mango_sunshine"))
        assertEquals(PurchaseResult.NotFound, ProgressionRules.purchaseItem(afterBuy, "does_not_exist"))
    }

    @Test
    fun purchasingAwningAndDecorAutoEquipsAndTogglesSafely() {
        val rich = SaveState(seashells = 300)
        val withAwning = (ProgressionRules.purchaseItem(rich, "awning_mint_lagoon") as PurchaseResult.Success).nextState
        assertEquals("awning_mint_lagoon", withAwning.equippedAwningId)

        val withDecor = (ProgressionRules.purchaseItem(withAwning, "decor_string_lights") as PurchaseResult.Success).nextState
        assertTrue("decor_string_lights" in withDecor.enabledDecorIds)

        val toggledOff = ProgressionRules.toggleDecor(withDecor, "decor_string_lights")
        assertFalse("decor_string_lights" in toggledOff.enabledDecorIds)

        // Cannot equip locked awning or toggle non-decor item
        val unchangedAwning = ProgressionRules.equipAwning(toggledOff, "awning_lavender_sky")
        assertEquals("awning_mint_lagoon", unchangedAwning.equippedAwningId)
        val unchangedDecor = ProgressionRules.toggleDecor(toggledOff, "flavor_vanilla_pearl")
        assertEquals(toggledOff, unchangedDecor)
    }

    @Test
    fun resetProgressOptionallyPreservesAudioAndHapticsSettings() {
        val dirty = SaveState(
            seashells = 150,
            totalOrdersServed = 12,
            musicEnabled = false,
            sfxEnabled = true,
            hapticsEnabled = false
        )

        val kept = ProgressionRules.resetProgress(dirty, keepSettings = true)
        assertEquals(0, kept.seashells)
        assertEquals(0, kept.totalOrdersServed)
        assertFalse(kept.musicEnabled)
        assertTrue(kept.sfxEnabled)
        assertFalse(kept.hapticsEnabled)

        val wiped = ProgressionRules.resetProgress(dirty, keepSettings = false)
        assertTrue(wiped.musicEnabled)
        assertTrue(wiped.hapticsEnabled)
    }

    @Test
    fun timedOutOrderResetsStreakWithoutLosingShellsOrOrdersServed() {
        val state = SaveState(seashells = 40, totalOrdersServed = 5, currentThreeStarStreak = 2)
        val afterTimeout = ProgressionRules.recordTimedOutOrder(state)

        assertEquals(0, afterTimeout.currentThreeStarStreak)
        assertEquals(40, afterTimeout.seashells)
        assertEquals(5, afterTimeout.totalOrdersServed)
        assertEquals(afterTimeout, ProgressionRules.recordTimedOutOrder(afterTimeout))
    }
}
