package com.happypuppy.sunnyscoopcove.domain

import kotlin.random.Random

/**
 * Adult-level arithmetic check used to gate external links (Rate Us, Privacy Policy)
 * in compliance with the Google Play Families Policy. Pure Kotlin for JVM testing.
 */
data class ParentalGateChallenge(
    val left: Int,
    val right: Int,
    val correctAnswer: Int,
    val options: List<Int>
) {
    val prompt: String
        get() = "$left x $right = ?"

    fun isCorrect(answer: Int): Boolean = answer == correctAnswer

    companion object {
        const val OPTION_COUNT = 4

        fun generate(random: Random = Random.Default): ParentalGateChallenge {
            val left = random.nextInt(from = 6, until = 10)
            val right = random.nextInt(from = 4, until = 10)
            val correct = left * right

            val distractors = linkedSetOf<Int>()
            val candidateOffsets = listOf(-left, left, -right, right, -2, 2, -10, 10, -4, 4, 6, -6)
                .shuffled(random)
            for (offset in candidateOffsets) {
                val candidate = correct + offset
                if (candidate > 0 && candidate != correct) {
                    distractors.add(candidate)
                    if (distractors.size == OPTION_COUNT - 1) break
                }
            }
            var fallback = 1
            while (distractors.size < OPTION_COUNT - 1) {
                val candidate = correct + fallback
                if (candidate != correct) distractors.add(candidate)
                fallback++
            }

            val options = (distractors + correct).shuffled(random)
            return ParentalGateChallenge(
                left = left,
                right = right,
                correctAnswer = correct,
                options = options
            )
        }
    }
}
