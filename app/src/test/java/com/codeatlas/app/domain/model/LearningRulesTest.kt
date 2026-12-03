package com.codeatlas.app.domain.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LearningRulesTest {

    @Test
    fun `level grows every 150 xp`() {
        assertEquals(1, LearningRules.levelForXp(0))
        assertEquals(1, LearningRules.levelForXp(149))
        assertEquals(2, LearningRules.levelForXp(150))
        assertEquals(3, LearningRules.levelForXp(301))
    }

    @Test
    fun `negative xp never breaks the level`() {
        assertEquals(1, LearningRules.levelForXp(-50))
        assertEquals(0f, LearningRules.levelProgress(-50), 0.0001f)
    }

    @Test
    fun `rank is clamped to the ladder`() {
        assertEquals("见习码农", LearningRules.rankForLevel(1))
        assertEquals("全栈宗师", LearningRules.rankForLevel(99))
        assertEquals("见习码农", LearningRules.rankForLevel(-3))
    }

    @Test
    fun `percent guards against zero totals`() {
        assertEquals(0, LearningRules.percent(3, 0))
        assertEquals(50, LearningRules.percent(1, 2))
        assertEquals(100, LearningRules.percent(9, 3))
    }

    @Test
    fun `streak keeps on same day`() {
        assertEquals(4, LearningRules.streakAfter("2026-12-03", "2026-12-03", 4))
    }

    @Test
    fun `streak increments on the next day`() {
        assertEquals(5, LearningRules.streakAfter("2026-12-02", "2026-12-03", 4))
    }

    @Test
    fun `streak resets after a gap`() {
        assertEquals(1, LearningRules.streakAfter("2026-11-20", "2026-12-03", 9))
    }

    @Test
    fun `streak starts at one for empty history`() {
        assertEquals(1, LearningRules.streakAfter("", "2026-12-03", 0))
    }

    @Test
    fun `progress state derives rank and accuracy`() {
        val state = ProgressState(xp = 320, answersCorrect = 7, answersTotal = 10)
        assertEquals(3, state.level)
        assertEquals("中级工程师", state.rank)
        assertEquals(70, state.accuracy)
        assertTrue(state.levelProgress in 0f..1f)
    }
}
