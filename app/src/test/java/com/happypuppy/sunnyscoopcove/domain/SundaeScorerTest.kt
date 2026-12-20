package com.happypuppy.sunnyscoopcove.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SundaeScorerTest {
    private val sampleOrder = OrderSpec(
        customerPostcardId = "postcard_capy_sunhat",
        vesselId = "vessel_waffle_cone",
        scoopFlavorIds = listOf("flavor_vanilla_pearl", "flavor_strawberry_wave"),
        syrupId = "syrup_chocolate_drift",
        toppingIds = listOf("topping_cherry"),
        sprinkleId = "sprinkle_rainbow_confetti"
    )

    @Test
    fun perfectOrderScores100WithThreeStarsAndPerfectBonus() {
        val build = SundaeBuild(
            vesselId = "vessel_waffle_cone",
            scoopFlavorIds = listOf("flavor_vanilla_pearl", "flavor_strawberry_wave"),
            syrupId = "syrup_chocolate_drift",
            toppingIds = listOf("topping_cherry"),
            sprinkleId = "sprinkle_rainbow_confetti"
        )

        val result = SundaeScorer.score(sampleOrder, build)

        assertEquals(20, result.vesselPoints)
        assertEquals(45, result.scoopsPoints)
        assertEquals(15, result.drizzlePoints)
        assertEquals(20, result.toppingsPoints)
        assertEquals(100, result.totalScore)
        assertEquals(3, result.stars)
        assertTrue(result.isPerfect)
        assertEquals(15, result.baseShells)
        assertEquals(5, result.perfectBonus)
    }

    @Test
    fun swappedScoopsReceiveForgivingPartialCreditAndStillEarnThreeStars() {
        val build = SundaeBuild(
            vesselId = "vessel_waffle_cone",
            scoopFlavorIds = listOf("flavor_strawberry_wave", "flavor_vanilla_pearl"),
            syrupId = "syrup_chocolate_drift",
            toppingIds = listOf("topping_cherry"),
            sprinkleId = "sprinkle_rainbow_confetti"
        )

        val result = SundaeScorer.score(sampleOrder, build)

        assertEquals(32, result.scoopsPoints) // 45 * 0.70 = 31.5 -> 32
        assertEquals(87, result.totalScore)
        assertEquals(3, result.stars)
        assertFalse(result.isPerfect)
        assertEquals(0, result.perfectBonus)
    }

    @Test
    fun duplicateScoopIsNotDoubleCounted() {
        val order = sampleOrder.copy(
            scoopFlavorIds = listOf("flavor_vanilla_pearl", "flavor_strawberry_wave")
        )
        val build = SundaeBuild(
            vesselId = "vessel_waffle_cone",
            scoopFlavorIds = listOf("flavor_vanilla_pearl", "flavor_vanilla_pearl"),
            syrupId = "syrup_chocolate_drift",
            toppingIds = listOf("topping_cherry"),
            sprinkleId = "sprinkle_rainbow_confetti"
        )

        val result = SundaeScorer.score(order, build)

        // First scoop exact (22.5), second does not match strawberry (0)
        assertEquals(23, result.scoopsPoints)
    }

    @Test
    fun extraScoopAppliesMildPenalty() {
        val order = sampleOrder.copy(scoopFlavorIds = listOf("flavor_vanilla_pearl"))
        val build = SundaeBuild(
            vesselId = "vessel_waffle_cone",
            scoopFlavorIds = listOf("flavor_vanilla_pearl", "flavor_mint_seafoam"),
            syrupId = "syrup_chocolate_drift",
            toppingIds = listOf("topping_cherry"),
            sprinkleId = "sprinkle_rainbow_confetti"
        )

        val result = SundaeScorer.score(order, build)

        assertEquals(35, result.scoopsPoints) // 45 - 10
    }

    @Test
    fun wrongSyrupEarnsEffortPointsWhileMissingEarnsZero() {
        val wrongSyrupBuild = SundaeBuild(
            vesselId = "vessel_waffle_cone",
            scoopFlavorIds = sampleOrder.scoopFlavorIds,
            syrupId = "syrup_berry_swirl",
            toppingIds = sampleOrder.toppingIds,
            sprinkleId = sampleOrder.sprinkleId
        )
        val noSyrupBuild = wrongSyrupBuild.copy(syrupId = null)

        assertEquals(5, SundaeScorer.score(sampleOrder, wrongSyrupBuild).drizzlePoints)
        assertEquals(0, SundaeScorer.score(sampleOrder, noSyrupBuild).drizzlePoints)
    }

    @Test
    fun emptyToppingsOrderPenalizesExtraAdditionsMildly() {
        val order = sampleOrder.copy(toppingIds = emptyList(), sprinkleId = null)
        val cleanBuild = SundaeBuild(
            vesselId = order.vesselId,
            scoopFlavorIds = order.scoopFlavorIds,
            syrupId = order.syrupId
        )
        val oneExtra = cleanBuild.copy(toppingIds = listOf("topping_cherry"))
        val twoExtras = cleanBuild.copy(toppingIds = listOf("topping_cherry", "topping_umbrella"))

        assertEquals(20, SundaeScorer.score(order, cleanBuild).toppingsPoints)
        assertEquals(15, SundaeScorer.score(order, oneExtra).toppingsPoints)
        assertEquals(10, SundaeScorer.score(order, twoExtras).toppingsPoints)
    }

    @Test
    fun unrequestedExtrasReduceToppingScoreByFiveWhenTwoOrMore() {
        val order = sampleOrder.copy(toppingIds = listOf("topping_cherry"), sprinkleId = null)
        val build = SundaeBuild(
            vesselId = order.vesselId,
            scoopFlavorIds = order.scoopFlavorIds,
            syrupId = order.syrupId,
            toppingIds = listOf("topping_cherry", "topping_umbrella"),
            sprinkleId = "sprinkle_rainbow_confetti"
        )

        assertEquals(15, SundaeScorer.score(order, build).toppingsPoints)
    }

    @Test
    fun mismatchedOrderGivesTwoOrOneStarWithCozyFloor() {
        val twoStarBuild = SundaeBuild(
            vesselId = "vessel_beach_cup", // 0
            scoopFlavorIds = listOf("flavor_vanilla_pearl", "flavor_strawberry_wave"), // 45
            syrupId = "syrup_chocolate_drift", // 15
            toppingIds = emptyList(), // 0
            sprinkleId = null
        )
        val twoStarResult = SundaeScorer.score(sampleOrder, twoStarBuild)
        assertEquals(60, twoStarResult.totalScore)
        assertEquals(2, twoStarResult.stars)
        assertEquals(10, twoStarResult.baseShells)

        val oneStarBuild = SundaeBuild(
            vesselId = "vessel_beach_cup", // 0
            scoopFlavorIds = listOf("flavor_mint_seafoam"), // 0
            syrupId = null, // 0
            toppingIds = emptyList(), // 0
            sprinkleId = null
        )
        val oneStarResult = SundaeScorer.score(sampleOrder, oneStarBuild)
        assertEquals(0, oneStarResult.totalScore)
        assertEquals(1, oneStarResult.stars)
        assertEquals(6, oneStarResult.baseShells)
    }
}
