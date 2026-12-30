package mathspractice.core

import java.security.MessageDigest
import kotlin.math.roundToInt
import kotlin.random.Random

/** Builds one session's problems: 70% from the current level and 30% review. */
class SetBuilder(private val random: Random = Random.Default) {

    /**
     * @param missed types with a wrong answer in the last 3 finished sessions
     * @param usedFingerprints fingerprints of earlier sessions, so that no order repeats
     */
    fun build(
        level: Int,
        size: Int,
        name: String = DEFAULT_NAME,
        missed: Set<ProblemType> = emptySet(),
        usedFingerprints: Set<String> = emptySet(),
    ): List<Problem> {
        val filler = Filler(name)
        val currentCount = currentCount(size)
        val levelTypes = ProblemType.entries.filter { it.level == level }
        val current = levelTypes.filterNot { it.isMoney }

        // At Level 2 the current share already holds all the money problems a set may have.
        val moneyInCurrent = if (level == 2) moneyShare(size) else 0
        filler.fill(money, moneyInCurrent)
        filler.fill(current, currentCount - moneyInCurrent)

        val reviewMoneyLeft = if (level == 3) moneyShare(size) else 0
        val reviewCount = size - currentCount
        val missedNow = missed.filter { it.level <= level && (reviewMoneyLeft > 0 || !it.isMoney) }
        filler.moneyLeft = reviewMoneyLeft
        filler.fill(missedNow, reviewCount / 2)

        val earlier = ProblemType.entries.filter { it.level < level && !it.isMoney }
        filler.fillReview(earlier.ifEmpty { current }, withMoney = level == 3, upTo = size)

        // Only reached if a small pool ran out of new questions.
        filler.fill(current, size - filler.problems.size)
        check(filler.problems.size == size) { "Could not make $size different problems" }

        var order = filler.problems.shuffled(random)
        while (fingerprint(order) in usedFingerprints) order = filler.problems.shuffled(random)
        return order
    }

    private inner class Filler(private val name: String) {
        val problems = mutableListOf<Problem>()
        var moneyLeft = Int.MAX_VALUE
        private val questions = mutableSetOf<String>()

        /** Adds up to [count] problems, spread evenly over [types]. */
        fun fill(types: List<ProblemType>, count: Int) = fillSlots(types.map { listOf(it) }, count)

        /** Like [fill], but all money types together count as one type. */
        fun fillReview(types: List<ProblemType>, withMoney: Boolean, upTo: Int) {
            val slots = types.map { listOf(it) } + if (withMoney) listOf(money) else emptyList()
            fillSlots(slots, upTo - problems.size)
        }

        private fun fillSlots(slots: List<List<ProblemType>>, count: Int) {
            val open = slots.shuffled(random).toMutableList()
            var added = 0
            var next = 0
            while (added < count && open.isNotEmpty()) {
                val index = next % open.size
                if (addNew(open[index].random(random))) {
                    added++
                    next = index + 1
                } else {
                    open.removeAt(index)
                    next = index
                }
            }
        }

        /** Adds a problem that is not in the set yet, or returns false if none can be found. */
        private fun addNew(type: ProblemType): Boolean {
            if (type.isMoney && moneyLeft <= 0) return false
            repeat(MAX_DRAWS) {
                val problem = ProblemGenerator.generate(type, random, name)
                if (questions.add(problem.question)) {
                    problems += problem
                    if (type.isMoney) moneyLeft--
                    return true
                }
            }
            return false
        }
    }

    companion object {
        private const val MAX_DRAWS = 200
        private val money = ProblemType.entries.filter { it.isMoney }

        fun currentCount(size: Int): Int = size * 7 / 10

        fun moneyShare(size: Int): Int = (size / 4.0).roundToInt()

        /** Identifies the problems in a set and their order. */
        fun fingerprint(problems: List<Problem>): String =
            MessageDigest.getInstance("SHA-256")
                .digest(problems.joinToString("\n") { it.question }.toByteArray())
                .joinToString("") { "%02x".format(it) }
    }
}
