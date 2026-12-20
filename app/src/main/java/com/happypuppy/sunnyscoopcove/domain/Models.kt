package com.happypuppy.sunnyscoopcove.domain

import kotlinx.serialization.Serializable

enum class ItemCategory {
    VESSEL,
    FLAVOR,
    SYRUP,
    TOPPING,
    SPRINKLE,
    AWNING,
    DECOR
}

enum class AnimalSpecies {
    CAPYBARA,
    PENGUIN,
    SEA_OTTER,
    SEA_TURTLE
}

data class CatalogItem(
    val id: String,
    val displayName: String,
    val category: ItemCategory,
    val shellCost: Int,
    val isStarter: Boolean,
    val colorHex: Long? = null,
    val secondaryColorHex: Long? = null
)

data class CustomerPostcard(
    val id: String,
    val species: AnimalSpecies,
    val displayName: String,
    val shortBio: String,
    val unlockAfterOrders: Int
)

data class OrderSpec(
    val customerPostcardId: String,
    val vesselId: String,
    val scoopFlavorIds: List<String>,
    val syrupId: String?,
    val toppingIds: List<String>,
    val sprinkleId: String?
)

data class SundaeBuild(
    val vesselId: String? = null,
    val scoopFlavorIds: List<String> = emptyList(),
    val syrupId: String? = null,
    val toppingIds: List<String> = emptyList(),
    val sprinkleId: String? = null
) {
    val canServe: Boolean
        get() = vesselId != null && scoopFlavorIds.isNotEmpty()

    fun withVessel(vesselId: String): SundaeBuild = copy(vesselId = vesselId)

    fun addScoop(flavorId: String): SundaeBuild =
        if (scoopFlavorIds.size >= MAX_SCOOPS) this
        else copy(scoopFlavorIds = scoopFlavorIds + flavorId)

    fun popScoop(): SundaeBuild =
        if (scoopFlavorIds.isEmpty()) this
        else copy(scoopFlavorIds = scoopFlavorIds.dropLast(1))

    fun withSyrup(syrupId: String?): SundaeBuild = copy(syrupId = syrupId)

    fun toggleTopping(toppingId: String): SundaeBuild = when {
        toppingId in toppingIds -> copy(toppingIds = toppingIds - toppingId)
        toppingIds.size >= MAX_TOPPINGS -> this
        else -> copy(toppingIds = toppingIds + toppingId)
    }

    fun withSprinkle(sprinkleId: String?): SundaeBuild = copy(sprinkleId = sprinkleId)

    fun reset(): SundaeBuild = SundaeBuild()

    companion object {
        const val MAX_SCOOPS = 3
        const val MAX_TOPPINGS = 2
    }
}

data class OrderScoreBreakdown(
    val vesselPoints: Int,
    val scoopsPoints: Int,
    val drizzlePoints: Int,
    val toppingsPoints: Int,
    val totalScore: Int,
    val stars: Int,
    val baseShells: Int,
    val perfectBonus: Int,
    val isPerfect: Boolean
)

data class ServedOrderOutcome(
    val score: OrderScoreBreakdown,
    val nextState: SaveState,
    val streakBonusShells: Int,
    val postcardBonusShells: Int,
    val unlockedPostcardId: String?
) {
    val totalShellsEarned: Int
        get() = score.baseShells + score.perfectBonus + streakBonusShells + postcardBonusShells
}

sealed interface PurchaseResult {
    data class Success(val nextState: SaveState, val item: CatalogItem) : PurchaseResult
    data object NotFound : PurchaseResult
    data object AlreadyOwned : PurchaseResult
    data class NotEnoughShells(val needed: Int, val available: Int) : PurchaseResult
}

@Serializable
data class SaveState(
    val schemaVersion: Int = CURRENT_SCHEMA_VERSION,
    val seashells: Int = 0,
    val totalOrdersServed: Int = 0,
    val currentThreeStarStreak: Int = 0,
    val unlockedItemIds: Set<String> = Catalog.starterItemIds,
    val unlockedPostcardIds: Set<String> = emptySet(),
    val equippedAwningId: String = Catalog.DEFAULT_AWNING_ID,
    val enabledDecorIds: Set<String> = emptySet(),
    val musicEnabled: Boolean = true,
    val sfxEnabled: Boolean = true,
    val hapticsEnabled: Boolean = true
) {
    companion object {
        const val CURRENT_SCHEMA_VERSION = 1
    }
}
