package mathspractice.core

import kotlin.random.Random

/** Makes one problem of a given type. The same random seed always gives the same problem. */
object ProblemGenerator {

    fun generate(type: ProblemType, random: Random, name: String = DEFAULT_NAME): Problem = when (type) {
        ProblemType.HALF -> partOf(type, "Half of", 50, 100, random)
        ProblemType.QUARTER -> partOf(type, "A quarter of", 25, 100, random)
        ProblemType.TENTH -> partOf(type, "A tenth of", 10, 200, random)
        ProblemType.PERCENT_50 -> partOf(type, "50% of", 50, 200, random)
        ProblemType.PERCENT_25 -> partOf(type, "25% of", 25, 200, random)
        ProblemType.PERCENT_10 -> partOf(type, "10% of", 10, 200, random)
        ProblemType.PERCENT_100 -> partOf(type, "100% of", 100, 200, random)
        ProblemType.PERCENT_20 -> partOf(type, "20% of", 20, 400, random)
        ProblemType.PERCENT_5 -> partOf(type, "5% of", 5, 400, random)
        ProblemType.PERCENT_75 -> partOf(type, "75% of", 75, 400, random)
        ProblemType.FRACTION_TO_PERCENT_EASY ->
            fractionToPercent(type, listOf("1/2" to 50, "1/4" to 25, "1/10" to 10), random)
        ProblemType.FRACTION_TO_PERCENT_HARD ->
            fractionToPercent(type, listOf("3/4" to 75, "1/5" to 20, "1/20" to 5), random)
        ProblemType.PERCENT_WORD -> percentWord(random)
        else -> MoneyProblems.generate(type, random, name)
    }

    /** The smallest amount whose [percent] is a whole number. Every multiple of it works too. */
    internal fun stepFor(percent: Int): Int = 100 / gcd(percent, 100)

    private fun partOf(type: ProblemType, words: String, percent: Int, max: Int, random: Random): Problem {
        val amount = amountFor(percent, max, random)
        return Problem(type, "$words $amount", amount * percent / 100)
    }

    private fun amountFor(percent: Int, max: Int, random: Random): Int {
        val step = stepFor(percent)
        return step * random.nextInt(1, max / step + 1)
    }

    private fun fractionToPercent(type: ProblemType, choices: List<Pair<String, Int>>, random: Random): Problem {
        val (fraction, percent) = choices.random(random)
        return Problem(type, "$fraction = ?%", percent)
    }

    private fun percentWord(random: Random): Problem {
        val percent = listOf(10, 20, 25, 50, 75).random(random)
        val amount = amountFor(percent, 200, random)
        // Always at least 10 things, so "10% of 4 sweets" style questions never sound odd.
        val total = if (amount < 10) amount + stepFor(percent) * 10 else amount
        val (things, colour) = listOf(
            "sweets" to "red",
            "balloons" to "blue",
            "marbles" to "green",
            "flowers" to "yellow",
            "beads" to "purple",
            "kites" to "orange",
        ).random(random)
        return Problem(
            ProblemType.PERCENT_WORD,
            "$percent% of $total $things are $colour. How many are $colour?",
            total * percent / 100,
        )
    }

    private tailrec fun gcd(a: Int, b: Int): Int = if (b == 0) a else gcd(b, a % b)
}
