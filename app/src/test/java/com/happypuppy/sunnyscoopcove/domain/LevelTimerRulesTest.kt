package com.happypuppy.sunnyscoopcove.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LevelTimerRulesTest {
    @Test
    fun levelStartsAtOneAndIncrementsWithOrdersServed() {
        assertEquals(1, LevelTimerRules.levelForOrdersServed(-5))
        assertEquals(1, LevelTimerRules.levelForOrdersServed(0))
        assertEquals(2, LevelTimerRules.levelForOrdersServed(1))
        assertEquals(10, LevelTimerRules.levelForOrdersServed(9))
    }

    @Test
    fun durationShrinksPerLevelAndStopsAtMinimumFloor() {
        assertEquals(LevelTimerRules.BASE_DURATION_SECONDS, LevelTimerRules.durationSecondsForLevel(0))
        assertEquals(45, LevelTimerRules.durationSecondsForLevel(1))
        assertEquals(43, LevelTimerRules.durationSecondsForLevel(2))
        assertEquals(41, LevelTimerRules.durationSecondsForLevel(3))
        assertEquals(27, LevelTimerRules.durationSecondsForLevel(10))
        assertEquals(13, LevelTimerRules.durationSecondsForLevel(17))
        assertEquals(LevelTimerRules.MIN_DURATION_SECONDS, LevelTimerRules.durationSecondsForLevel(18))
        assertEquals(LevelTimerRules.MIN_DURATION_SECONDS, LevelTimerRules.durationSecondsForLevel(50))
    }

    @Test
    fun durationForOrdersServedMatchesLevelFormula() {
        assertEquals(45, LevelTimerRules.durationSecondsForOrdersServed(0))
        assertEquals(43, LevelTimerRules.durationSecondsForOrdersServed(1))
        assertEquals(12, LevelTimerRules.durationSecondsForOrdersServed(25))
    }

    @Test
    fun isLowTimeOnlyWithinPositiveThreshold() {
        assertFalse(LevelTimerRules.isLowTime(0))
        assertFalse(LevelTimerRules.isLowTime(-1))
        assertTrue(LevelTimerRules.isLowTime(1))
        assertTrue(LevelTimerRules.isLowTime(LevelTimerRules.LOW_TIME_THRESHOLD_SECONDS))
        assertFalse(LevelTimerRules.isLowTime(LevelTimerRules.LOW_TIME_THRESHOLD_SECONDS + 1))
    }

    @Test
    fun formatSecondsPadsSingleDigitsAndClampsNegative() {
        assertEquals("0:00", LevelTimerRules.formatSeconds(-3))
        assertEquals("0:00", LevelTimerRules.formatSeconds(0))
        assertEquals("0:09", LevelTimerRules.formatSeconds(9))
        assertEquals("0:45", LevelTimerRules.formatSeconds(45))
        assertEquals("1:00", LevelTimerRules.formatSeconds(60))
        assertEquals("1:12", LevelTimerRules.formatSeconds(72))
    }
}
