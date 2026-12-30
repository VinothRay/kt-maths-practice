package mathspractice.core

import kotlin.random.Random
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SetBuilderTest {
    private val missedSets = listOf(
        emptySet(),
        setOf(ProblemType.QUARTER),
        setOf(ProblemType.FRACTION_TO_PERCENT_EASY),
        setOf(ProblemType.MONEY_FIND_ONE),
        ProblemType.entries.toSet(),
    )

    @Test
    fun `every set has the right mix`() {
        for (level in 1..3) for (size in SET_SIZES) for (missed in missedSets) repeat(20) { seed ->
            val label = "level $level, size $size, missed $missed, seed $seed"
            val set = SetBuilder(Random(seed)).build(level, size, missed = missed)
            assertEquals(label, size, set.size)
            assertEquals(label, size, set.map { it.question }.toSet().size)
            assertTrue(label, set.all { it.type.level <= level })

            val money = set.count { it.type.isMoney }
            val quarter = mapOf(20 to 5, 30 to 8, 40 to 10, 50 to 13).getValue(size)
            when (level) {
                1 -> assertEquals(label, 0, money)
                2 -> assertEquals(label, quarter, money)
                3 -> assertTrue(label, money <= quarter)
            }
            if (level > 1) {
                // Missed types can be from the current level, so it may go above its 70%, but never past 85%.
                val current = set.count { it.type.level == level }
                assertTrue("$label: $current", current >= size * 7 / 10 && current <= size * 85 / 100)
                if (missed.isEmpty()) assertEquals(label, size * 7 / 10, current)
            }
        }
    }

    @Test
    fun `a missed type comes up more often`() {
        fun quarters(missed: Set<ProblemType>) = (0 until 50).sumOf { seed ->
            SetBuilder(Random(seed)).build(2, 20, missed = missed).count { it.type == ProblemType.QUARTER }
        }
        // 3 of the 6 review problems come from missed types, on top of 1 from the usual spread instead of 2.
        assertEquals(50 * 2, quarters(setOf(ProblemType.QUARTER)) - quarters(emptySet()))
    }

    @Test
    fun `an order that was used before is never repeated`() {
        val first = SetBuilder(Random(7)).build(1, 20)
        val used = setOf(SetBuilder.fingerprint(first))
        // The same seed would give the same set, so this forces the clash.
        val second = SetBuilder(Random(7)).build(1, 20, usedFingerprints = used)
        assertNotEquals(first, second)
        assertEquals(first.toSet(), second.toSet())
    }
}
