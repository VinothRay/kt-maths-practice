package mathspractice.core

import kotlin.random.Random
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** Works every answer out again from the words of the question, without using the generator's own sums. */
class GeneratorTest {
    private val maxAmount = mapOf(
        ProblemType.HALF to 100, ProblemType.QUARTER to 100, ProblemType.TENTH to 200,
        ProblemType.PERCENT_50 to 200, ProblemType.PERCENT_25 to 200, ProblemType.PERCENT_10 to 200,
        ProblemType.PERCENT_100 to 200, ProblemType.PERCENT_20 to 400, ProblemType.PERCENT_5 to 400,
        ProblemType.PERCENT_75 to 400, ProblemType.PERCENT_WORD to 200,
    )

    private fun many(type: ProblemType): Sequence<Problem> {
        val random = Random(type.ordinal)
        return generateSequence { ProblemGenerator.generate(type, random) }.take(10_000)
    }

    private fun numbers(text: String) = Regex("\\d+").findAll(text).map { it.value.toInt() }.toList()

    @Test
    fun `short problems have exact answers within the limits`() {
        val words = mapOf("Half" to 50, "A quarter" to 25, "A tenth" to 10)
        for ((type, max) in maxAmount) {
            for (problem in many(type)) {
                val found = numbers(problem.question)
                val amount = found.last()
                val percent = words.entries.firstOrNull { problem.question.startsWith(it.key) }?.value ?: found.first()
                assertEquals(problem.question, amount * percent, problem.answer * 100)
                assertTrue(problem.question, amount in 1..max)
            }
        }
    }

    @Test
    fun `fractions match their percents`() {
        for (type in listOf(ProblemType.FRACTION_TO_PERCENT_EASY, ProblemType.FRACTION_TO_PERCENT_HARD)) {
            val problems = many(type).toSet()
            assertEquals(3, problems.size)
            for (problem in problems) {
                val (top, bottom) = numbers(problem.question)
                assertEquals(problem.question, top * 100, problem.answer * bottom)
            }
        }
    }

    @Test
    fun `money problems follow the money rules`() {
        val notes = setOf(50, 100, 200, 500)
        val counts = setOf(2, 3, 4, 5, 10)
        for (type in ProblemType.entries.filter { it.isMoney }) {
            for (problem in many(type)) {
                val q = problem.question
                val n = numbers(q)
                val expected = when (type) {
                    ProblemType.MONEY_SAME_ITEMS -> {
                        assertTrue(q, n[0] in notes && n[1] in counts && n[0] > n[1] * n[2])
                        n[0] - n[1] * n[2]
                    }
                    ProblemType.MONEY_TWO_ITEMS -> {
                        assertTrue(q, n[0] in notes && n[0] > n[1] + n[2])
                        n[0] - n[1] - n[2]
                    }
                    ProblemType.MONEY_HOW_MUCH_MORE -> when {
                        "saves" in q -> { assertTrue(q, n[2] in counts); n[0] - n[1] * n[2] }
                        "wants" in q -> { assertTrue(q, n[0] in counts); n[0] * n[1] - n[2] }
                        else -> n[0] - n[1] - n[2]
                    }
                    ProblemType.MONEY_FIND_ONE -> {
                        assertTrue(q, n[0] in counts && n[2] in counts && n[0] != n[2] && n[1] % n[0] == 0)
                        n[1] * n[2] / n[0]
                    }
                    ProblemType.MONEY_WORK_BACK -> {
                        assertTrue(q, n[0] in notes && n[1] in counts && n[2] > 0 && (n[0] - n[2]) % n[1] == 0)
                        (n[0] - n[2]) / n[1]
                    }
                    else -> {
                        assertTrue(q, n[1] in setOf(10, 25, 50) && n[0] * n[1] % 100 == 0)
                        val price = n[0] - n[0] * n[1] / 100
                        if (n[1] == 50) { assertTrue(q, n[2] in notes); n[2] - price } else price
                    }
                }
                assertEquals(q, expected, problem.answer)
                assertTrue(q, problem.answer in 1..1000)
                checkWorking(problem)
            }
        }
    }

    private fun checkWorking(problem: Problem) {
        assertNotNull(problem.question, problem.working)
        val steps = problem.working!!.split(", then ")
        assertEquals(2, steps.size)
        val results = steps.map { step ->
            val (a, op, b, _, result) = step.split(" ")
            val x = a.toInt()
            val y = b.toInt()
            val value = when (op) {
                "×" -> x * y
                "+" -> x + y
                "−" -> x - y
                else -> { assertEquals(step, 0, x % y); x / y }
            }
            assertEquals(step, value, result.toInt())
            value
        }
        assertEquals(problem.answer, results.last())
    }

    @Test
    fun `sample questions get the documented answers and working`() {
        fun check(answer: Int, working: String, worked: Worked) = assertEquals(Worked(answer, working), worked)
        with(MoneySums) {
            check(50, "2 × 75 = 150, then 200 − 150 = 50", sameItemsChange(200, 2, 75))
            check(64, "3 × 12 = 36, then 100 − 36 = 64", sameItemsChange(100, 3, 12))
            check(320, "4 × 45 = 180, then 500 − 180 = 320", sameItemsChange(500, 4, 45))
            check(45, "35 + 20 = 55, then 100 − 55 = 45", twoItemsChange(100, 35, 20))
            check(55, "85 + 60 = 145, then 200 − 145 = 55", twoItemsChange(200, 85, 60))
            check(230, "240 + 30 = 270, then 500 − 270 = 230", twoItemsChange(500, 240, 30))
            check(50, "20 × 5 = 100, then 150 − 100 = 50", moreAfterSaving(150, 20, 5))
            check(25, "3 × 25 = 75, then 75 − 50 = 25", moreForItems(3, 25, 50))
            check(40, "90 + 50 = 140, then 180 − 140 = 40", moreAfterGift(180, 90, 50))
            check(40, "16 ÷ 2 = 8, then 8 × 5 = 40", findOneThenMany(2, 16, 5))
            check(15, "20 ÷ 4 = 5, then 5 × 3 = 15", findOneThenMany(4, 20, 3))
            check(40, "100 ÷ 5 = 20, then 20 × 2 = 40", findOneThenMany(5, 100, 2))
            check(60, "200 − 80 = 120, then 120 ÷ 2 = 60", workBack(200, 2, 80))
            check(15, "100 − 40 = 60, then 60 ÷ 4 = 15", workBack(100, 4, 40))
            check(10, "50 − 20 = 30, then 30 ÷ 3 = 10", workBack(50, 3, 20))
            check(180, "200 ÷ 10 = 20, then 200 − 20 = 180", percentOff(200, 10))
            check(60, "80 ÷ 4 = 20, then 80 − 20 = 60", percentOff(80, 25))
            check(50, "300 ÷ 2 = 150, then 200 − 150 = 50", halfPriceChange(300, 200))
        }
    }

    @Test
    fun `the chosen name is used`() {
        val problem = ProblemGenerator.generate(ProblemType.MONEY_SAME_ITEMS, Random(1), "Ravi")
        assertTrue("Ravi" in problem.question && DEFAULT_NAME !in problem.question)
    }
}
