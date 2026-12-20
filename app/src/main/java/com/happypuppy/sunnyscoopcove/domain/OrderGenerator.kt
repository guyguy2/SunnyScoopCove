package com.happypuppy.sunnyscoopcove.domain

import kotlin.random.Random

object OrderGenerator {
    fun generate(
        state: SaveState,
        random: Random = Random.Default,
        previousPostcardId: String? = null
    ): OrderSpec {
        val unlockedVessels = Catalog.unlockedItemsInCategory(state, ItemCategory.VESSEL)
            .ifEmpty { Catalog.vessels.filter { it.isStarter } }
        val unlockedFlavors = Catalog.unlockedItemsInCategory(state, ItemCategory.FLAVOR)
            .ifEmpty { Catalog.flavors.filter { it.isStarter } }
        val unlockedSyrups = Catalog.unlockedItemsInCategory(state, ItemCategory.SYRUP)
        val unlockedToppings = Catalog.unlockedItemsInCategory(state, ItemCategory.TOPPING)
        val unlockedSprinkles = Catalog.unlockedItemsInCategory(state, ItemCategory.SPRINKLE)

        val eligiblePostcards = Catalog.eligiblePostcards(state.totalOrdersServed)
            .ifEmpty { Catalog.postcards.filter { it.unlockAfterOrders == 0 } }
        val customerPool = eligiblePostcards
            .filter { it.id != previousPostcardId }
            .ifEmpty { eligiblePostcards }

        val customer = customerPool[random.nextInt(customerPool.size)]
        val vessel = unlockedVessels[random.nextInt(unlockedVessels.size)]

        val scoopCount = when {
            state.totalOrdersServed < 2 -> random.nextInt(1, 3) // 1 or 2 scoops for a gentle start
            else -> random.nextInt(1, SundaeBuild.MAX_SCOOPS + 1) // 1 to 3 scoops
        }
        val scoops = List(scoopCount) {
            unlockedFlavors[random.nextInt(unlockedFlavors.size)].id
        }

        val syrupId = if (unlockedSyrups.isNotEmpty() && random.nextDouble() < 0.70) {
            unlockedSyrups[random.nextInt(unlockedSyrups.size)].id
        } else {
            null
        }

        val toppingCount = if (unlockedToppings.isEmpty()) {
            0
        } else {
            val roll = random.nextDouble()
            when {
                roll < 0.15 -> 0
                roll < 0.65 -> 1
                else -> minOf(SundaeBuild.MAX_TOPPINGS, unlockedToppings.size)
            }
        }
        val toppingIds = unlockedToppings.shuffled(random).take(toppingCount).map { it.id }

        val sprinkleId = if (unlockedSprinkles.isNotEmpty() && random.nextDouble() < 0.60) {
            unlockedSprinkles[random.nextInt(unlockedSprinkles.size)].id
        } else {
            null
        }

        return OrderSpec(
            customerPostcardId = customer.id,
            vesselId = vessel.id,
            scoopFlavorIds = scoops,
            syrupId = syrupId,
            toppingIds = toppingIds,
            sprinkleId = sprinkleId
        )
    }
}
