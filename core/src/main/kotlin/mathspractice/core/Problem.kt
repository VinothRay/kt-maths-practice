package mathspractice.core

const val MIN_LEVEL = 1
const val MAX_LEVEL = 3
const val DEFAULT_NAME = "Mia"
val SET_SIZES = listOf(20, 30, 40, 50)

/** Every kind of problem. Names are stored in the database, so do not rename them. */
enum class ProblemType(val level: Int, val label: String, val isMoney: Boolean = false) {
    HALF(1, "Half of a number"),
    QUARTER(1, "Quarter of a number"),
    TENTH(1, "Tenth of a number"),

    PERCENT_50(2, "50% of a number"),
    PERCENT_25(2, "25% of a number"),
    PERCENT_10(2, "10% of a number"),
    PERCENT_100(2, "100% of a number"),
    FRACTION_TO_PERCENT_EASY(2, "Fractions as percents (1/2, 1/4, 1/10)"),
    MONEY_SAME_ITEMS(2, "Money: change for same items", isMoney = true),
    MONEY_TWO_ITEMS(2, "Money: change for two items", isMoney = true),
    MONEY_HOW_MUCH_MORE(2, "Money: how much more", isMoney = true),
    MONEY_FIND_ONE(2, "Money: find one, then many", isMoney = true),
    MONEY_WORK_BACK(2, "Money: work back to the price", isMoney = true),
    MONEY_PERCENT_OFF(2, "Money: percent off", isMoney = true),

    PERCENT_20(3, "20% of a number"),
    PERCENT_5(3, "5% of a number"),
    PERCENT_75(3, "75% of a number"),
    FRACTION_TO_PERCENT_HARD(3, "Fractions as percents (3/4, 1/5, 1/20)"),
    PERCENT_WORD(3, "Percent word problems"),
}

data class Problem(
    val type: ProblemType,
    val question: String,
    val answer: Int,
    /** Both steps, for money word problems only. */
    val working: String? = null,
)
