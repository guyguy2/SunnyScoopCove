package com.happypuppy.sunnyscoopcove.domain

import kotlin.random.Random
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class OrderGeneratorTest {
    @Test
    fun generatedOrdersUseOnlyUnlockedItemsAndValidLimits() {
        val state = SaveState()
        val rng = Random(42)

        repeat(200) {
            val order = OrderGenerator.generate(state, rng)
            assertTrue(order.vesselId in state.unlockedItemIds)
            assertTrue(order.scoopFlavorIds.size in 1..SundaeBuild.MAX_SCOOPS)
            assertTrue(order.scoopFlavorIds.all { it in state.unlockedItemIds })
            if (order.syrupId != null) {
                assertTrue(order.syrupId in state.unlockedItemIds)
            }
            assertTrue(order.toppingIds.size in 0..SundaeBuild.MAX_TOPPINGS)
            assertEquals(order.toppingIds.size, order.toppingIds.distinct().size)
            assertTrue(order.toppingIds.all { it in state.unlockedItemIds })
            if (order.sprinkleId != null) {
                assertTrue(order.sprinkleId in state.unlockedItemIds)
            }
            val postcard = Catalog.postcardsById.getValue(order.customerPostcardId)
            assertEquals(0, postcard.unlockAfterOrders)
        }
    }

    @Test
    fun firstTwoOrdersStayGentleWithAtMostTwoScoops() {
        val state = SaveState(totalOrdersServed = 0)
        val rng = Random(7)

        repeat(100) {
            val order = OrderGenerator.generate(state, rng)
            assertTrue(order.scoopFlavorIds.size in 1..2)
        }
    }

    @Test
    fun avoidsRepeatingPreviousCustomerWhenAlternativesExist() {
        val state = SaveState(totalOrdersServed = 0)
        val rng = Random(99)
        var previous: String? = null

        repeat(50) {
            val order = OrderGenerator.generate(state, rng, previousPostcardId = previous)
            if (previous != null) {
                assertNotEquals(previous, order.customerPostcardId)
            }
            previous = order.customerPostcardId
        }
    }

    @Test
    fun includesAlternateCustomerVariantsOnceMilestoneReached() {
        val state = SaveState(totalOrdersServed = 25)
        val rng = Random(123)
        val seen = mutableSetOf<String>()

        repeat(200) {
            seen.add(OrderGenerator.generate(state, rng).customerPostcardId)
        }

        assertEquals(Catalog.postcards.size, seen.size)
    }
}
