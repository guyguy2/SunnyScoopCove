package com.happypuppy.sunnyscoopcove.domain

object LevelTimerRules {
    const val BASE_DURATION_SECONDS = 45
    const val REDUCTION_PER_LEVEL_SECONDS = 2
    const val MIN_DURATION_SECONDS = 12
    const val LOW_TIME_THRESHOLD_SECONDS = 10

    fun levelForOrdersServed(totalOrdersServed: Int): Int =
        totalOrdersServed.coerceAtLeast(0) + 1

    fun durationSecondsForLevel(level: Int): Int {
        val safeLevel = level.coerceAtLeast(1)
        val reduced = BASE_DURATION_SECONDS - (safeLevel - 1) * REDUCTION_PER_LEVEL_SECONDS
        return reduced.coerceAtLeast(MIN_DURATION_SECONDS)
    }

    fun durationSecondsForOrdersServed(totalOrdersServed: Int): Int =
        durationSecondsForLevel(levelForOrdersServed(totalOrdersServed))

    fun isLowTime(remainingSeconds: Int): Boolean =
        remainingSeconds in 1..LOW_TIME_THRESHOLD_SECONDS

    fun formatSeconds(seconds: Int): String {
        val safe = seconds.coerceAtLeast(0)
        val minutes = safe / 60
        val secs = safe % 60
        return "$minutes:${secs.toString().padStart(2, '0')}"
    }
}
