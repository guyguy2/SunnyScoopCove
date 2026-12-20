package com.happypuppy.sunnyscoopcove.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CatalogTest {
    @Test
    fun catalogMatchesV1SpecCounts() {
        assertEquals(3, Catalog.vessels.size)
        assertEquals(6, Catalog.flavors.size)
        assertEquals(4, Catalog.syrups.size)
        assertEquals(6, Catalog.toppings.size)
        assertEquals(3, Catalog.sprinkles.size)
        assertEquals(3, Catalog.awnings.size)
        assertEquals(3, Catalog.decorProps.size)
        assertEquals(8, Catalog.postcards.size)
    }

    @Test
    fun allItemAndPostcardIdsAreUnique() {
        assertEquals(Catalog.allItems.size, Catalog.itemsById.size)
        assertEquals(Catalog.postcards.size, Catalog.postcardsById.size)
    }

    @Test
    fun totalPaidCostMatchesSpecEconomy() {
        assertEquals(915, Catalog.totalPaidShellCost)
    }

    @Test
    fun starterItemsAreFreeAndPaidItemsCostPositiveShells() {
        assertTrue(Catalog.allItems.filter { it.isStarter }.all { it.shellCost == 0 })
        assertTrue(Catalog.paidItems.all { it.shellCost > 0 })
        assertTrue(Catalog.DEFAULT_AWNING_ID in Catalog.starterItemIds)
    }

    @Test
    fun eligiblePostcardsUnlockAtOrderMilestones() {
        assertEquals(4, Catalog.eligiblePostcards(0).size)
        assertEquals(4, Catalog.eligiblePostcards(4).size)
        assertEquals(5, Catalog.eligiblePostcards(5).size)
        assertEquals(6, Catalog.eligiblePostcards(10).size)
        assertEquals(7, Catalog.eligiblePostcards(15).size)
        assertEquals(8, Catalog.eligiblePostcards(20).size)
    }
}
