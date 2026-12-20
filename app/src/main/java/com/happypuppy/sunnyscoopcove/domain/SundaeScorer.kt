package com.happypuppy.sunnyscoopcove.domain

import kotlin.math.roundToInt

object SundaeScorer {
    const val VESSEL_MAX_POINTS = 20
    const val SCOOPS_MAX_POINTS = 45
    const val DRIZZLE_MAX_POINTS = 15
    const val TOPPINGS_MAX_POINTS = 20

    const val THREE_STAR_THRESHOLD = 85
    const val TWO_STAR_THRESHOLD = 55

    const val THREE_STAR_SHELLS = 15
    const val TWO_STAR_SHELLS = 10
    const val ONE_STAR_SHELLS = 6
    const val PERFECT_BONUS_SHELLS = 5

    private const val EXACT_SLOT_WEIGHT = 10
    private const val WRONG_SLOT_WEIGHT = 7
    private const val EXTRA_SCOOP_PENALTY = 10
    private const val WRONG_SYRUP_EFFORT_POINTS = 5
    private const val EXTRA_TOPPINGS_PENALTY = 5.0

    fun score(order: OrderSpec, build: SundaeBuild): OrderScoreBreakdown {
        val vesselPoints = if (build.vesselId == order.vesselId) VESSEL_MAX_POINTS else 0
        val scoopsPoints = scoreScoops(order.scoopFlavorIds, build.scoopFlavorIds)
        val drizzlePoints = scoreDrizzle(order.syrupId, build.syrupId)
        val toppingsPoints = scoreToppingsAndSprinkles(order, build)

        val totalScore = (vesselPoints + scoopsPoints + drizzlePoints + toppingsPoints).coerceIn(0, 100)
        val stars = when {
            totalScore >= THREE_STAR_THRESHOLD -> 3
            totalScore >= TWO_STAR_THRESHOLD -> 2
            else -> 1
        }
        val baseShells = when (stars) {
            3 -> THREE_STAR_SHELLS
            2 -> TWO_STAR_SHELLS
            else -> ONE_STAR_SHELLS
        }
        val isPerfect = totalScore == 100
        val perfectBonus = if (isPerfect) PERFECT_BONUS_SHELLS else 0

        return OrderScoreBreakdown(
            vesselPoints = vesselPoints,
            scoopsPoints = scoopsPoints,
            drizzlePoints = drizzlePoints,
            toppingsPoints = toppingsPoints,
            totalScore = totalScore,
            stars = stars,
            baseShells = baseShells,
            perfectBonus = perfectBonus,
            isPerfect = isPerfect
        )
    }

    private fun scoreScoops(requested: List<String>, built: List<String>): Int {
        if (requested.isEmpty()) return SCOOPS_MAX_POINTS

        val remainingBuiltCounts = mutableMapOf<String, Int>()
        val unmatchedRequested = mutableListOf<String>()

        var exactMatches = 0
        for (i in requested.indices) {
            val want = requested[i]
            val got = built.getOrNull(i)
            if (got == want) {
                exactMatches++
            } else {
                unmatchedRequested.add(want)
                if (got != null) {
                    remainingBuiltCounts[got] = (remainingBuiltCounts[got] ?: 0) + 1
                }
            }
        }
        for (i in requested.size until built.size) {
            val extra = built[i]
            remainingBuiltCounts[extra] = (remainingBuiltCounts[extra] ?: 0) + 1
        }

        var wrongSlotMatches = 0
        for (want in unmatchedRequested) {
            val available = remainingBuiltCounts[want] ?: 0
            if (available > 0) {
                wrongSlotMatches++
                remainingBuiltCounts[want] = available - 1
            }
        }

        val weightedNumerator =
            (exactMatches * EXACT_SLOT_WEIGHT + wrongSlotMatches * WRONG_SLOT_WEIGHT) * SCOOPS_MAX_POINTS
        val weightedDenominator = requested.size * EXACT_SLOT_WEIGHT
        val extraCount = (built.size - requested.size).coerceAtLeast(0)
        // Integer half-up rounding avoids IEEE-754 drift (e.g., 22.5 * 0.70 = 15.749999999999998).
        val earned = (weightedNumerator + weightedDenominator / 2) / weightedDenominator
        return (earned - extraCount * EXTRA_SCOOP_PENALTY).coerceIn(0, SCOOPS_MAX_POINTS)
    }

    private fun scoreDrizzle(requested: String?, built: String?): Int = when {
        requested == built -> DRIZZLE_MAX_POINTS
        requested != null && built != null -> WRONG_SYRUP_EFFORT_POINTS
        else -> 0
    }

    private fun scoreToppingsAndSprinkles(order: OrderSpec, build: SundaeBuild): Int {
        val requestedExtras = buildList {
            addAll(order.toppingIds.distinct())
            if (order.sprinkleId != null) add("sprinkle:${order.sprinkleId}")
        }.toSet()

        val builtExtras = buildList {
            addAll(build.toppingIds.distinct())
            if (build.sprinkleId != null) add("sprinkle:${build.sprinkleId}")
        }.toSet()

        val unrequestedCount = (builtExtras - requestedExtras).size

        if (requestedExtras.isEmpty()) {
            return when {
                unrequestedCount == 0 -> TOPPINGS_MAX_POINTS
                unrequestedCount == 1 -> TOPPINGS_MAX_POINTS - 5
                else -> TOPPINGS_MAX_POINTS - 10
            }
        }

        val matchedCount = (requestedExtras intersect builtExtras).size
        val raw = TOPPINGS_MAX_POINTS.toDouble() * matchedCount / requestedExtras.size
        val penalty = if (unrequestedCount >= 2) EXTRA_TOPPINGS_PENALTY else 0.0
        return (raw - penalty).coerceIn(0.0, TOPPINGS_MAX_POINTS.toDouble()).roundToInt()
    }
}
