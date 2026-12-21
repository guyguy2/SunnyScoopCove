package com.happypuppy.sunnyscoopcove.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class ParentalGateChallengeTest {

    @Test
    fun generateProducesFourUniquePositiveOptionsIncludingCorrectAnswer() {
        val random = Random(42)
        repeat(50) {
            val challenge = ParentalGateChallenge.generate(random)
            assertEquals(ParentalGateChallenge.OPTION_COUNT, challenge.options.size)
            assertEquals(ParentalGateChallenge.OPTION_COUNT, challenge.options.toSet().size)
            assertTrue(challenge.options.all { it > 0 })
            assertTrue(challenge.correctAnswer in challenge.options)
            assertEquals(challenge.left * challenge.right, challenge.correctAnswer)
            assertTrue(challenge.left in 6..9)
            assertTrue(challenge.right in 4..9)
        }
    }

    @Test
    fun isCorrectAcceptsOnlyMatchingAnswer() {
        val challenge = ParentalGateChallenge.generate(Random(7))
        assertTrue(challenge.isCorrect(challenge.correctAnswer))
        challenge.options.filter { it != challenge.correctAnswer }.forEach { wrong ->
            assertFalse(challenge.isCorrect(wrong))
        }
    }

    @Test
    fun promptFormatsMultiplicationQuestion() {
        val challenge = ParentalGateChallenge(
            left = 7,
            right = 8,
            correctAnswer = 56,
            options = listOf(48, 54, 56, 64)
        )
        assertEquals("7 x 8 = ?", challenge.prompt)
    }
}
