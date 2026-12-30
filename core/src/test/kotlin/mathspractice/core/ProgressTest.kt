package mathspractice.core

import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ProgressTest {
    private val today = LocalDate.of(2027, 1, 15)
    private fun daysAgo(vararg days: Long) = days.map { today.minusDays(it) }.toSet()

    @Test
    fun `stars follow accuracy`() {
        assertEquals(3, stars(18, 20))
        assertEquals(2, stars(17, 20))
        assertEquals(2, stars(14, 20))
        assertEquals(1, stars(13, 20))
        assertEquals(1, stars(0, 20))
    }

    @Test
    fun `level goes up on the third good session in a row`() {
        var state = LevelState(1)
        state = state.afterSession(1, 18, 20)
        state = state.afterSession(1, 20, 20)
        assertEquals(LevelState(1, 2), state)
        assertEquals(LevelState(2, 0), state.afterSession(1, 18, 20))
    }

    @Test
    fun `a session at 89 percent breaks the run but never lowers the level`() {
        assertEquals(LevelState(2, 0), LevelState(2, 2).afterSession(2, 89, 100))
        assertEquals(LevelState(3, 0), LevelState(2, 2).afterSession(2, 90, 100))
    }

    @Test
    fun `level 3 is the top`() {
        assertEquals(LevelState(3, 0), LevelState(3).afterSession(3, 20, 20))
    }

    @Test
    fun `a parent's level change restarts the count`() {
        assertEquals(LevelState(3, 0), LevelState(1, 2).withLevel(3))
        assertEquals(LevelState(1, 2), LevelState(1, 2).withLevel(1))
        assertEquals(LevelState(2, 1), LevelState(2, 1).afterSession(1, 20, 20))
    }

    @Test
    fun `streak lasts until a full day is missed`() {
        assertEquals(0, streak(emptySet(), today))
        assertEquals(3, streak(daysAgo(0, 1, 2), today))
        assertEquals(2, streak(daysAgo(1, 2), today))
        assertEquals(0, streak(daysAgo(2, 3), today))
        assertEquals(1, streak(daysAgo(0, 2, 3), today))
    }

    @Test
    fun `summary covers 30 days and picks the weakest types`() {
        fun answers(type: ProblemType, right: Int, wrong: Int, ago: Long = 0) =
            List(right + wrong) { AnswerRecord(today.minusDays(ago), type, it < right, 4_000) }
        val summary = summarise(
            answers(ProblemType.HALF, 5, 0) +
                answers(ProblemType.QUARTER, 3, 2) +
                answers(ProblemType.TENTH, 0, 4) + // too few answers to judge
                answers(ProblemType.PERCENT_50, 1, 4, ago = 29) +
                answers(ProblemType.PERCENT_25, 0, 9, ago = 30), // too old
            today,
        )
        assertEquals(30, summary.days.size)
        assertEquals(DayAccuracy(today.minusDays(29), 20), summary.days.first())
        assertEquals(DayAccuracy(today, 57), summary.days.last())
        assertNull(summary.days[10].percent)
        assertEquals(4, summary.averageSeconds)
        assertEquals(
            listOf(WeakType(ProblemType.PERCENT_50, 20), WeakType(ProblemType.QUARTER, 60)),
            summary.weakest,
        )
    }

    @Test
    fun `summary without any practice is empty`() {
        val summary = summarise(emptyList(), today)
        assertNull(summary.averageSeconds)
        assertEquals(emptyList<WeakType>(), summary.weakest)
    }
}
