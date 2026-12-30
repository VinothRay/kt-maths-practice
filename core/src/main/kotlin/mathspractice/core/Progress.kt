package mathspractice.core

import java.time.LocalDate
import kotlin.math.roundToInt

/** True when [correct] out of [total] is at least [percent] percent. */
private fun atLeast(correct: Int, total: Int, percent: Int) = total > 0 && correct * 100 >= total * percent

fun accuracyPercent(correct: Int, total: Int): Int = if (total == 0) 0 else (correct * 100.0 / total).roundToInt()

fun stars(correct: Int, total: Int): Int = when {
    atLeast(correct, total, 90) -> 3
    atLeast(correct, total, 70) -> 2
    else -> 1
}

/** The current level, and how many good sessions in a row have been finished at it. */
data class LevelState(val level: Int, val goodSessions: Int = 0) {

    fun afterSession(sessionLevel: Int, correct: Int, total: Int): LevelState = when {
        // The parent changed the level while this session was under way.
        sessionLevel != level -> this
        !atLeast(correct, total, 90) -> copy(goodSessions = 0)
        level == MAX_LEVEL -> this
        goodSessions + 1 >= SESSIONS_TO_LEVEL_UP -> LevelState(level + 1)
        else -> copy(goodSessions = goodSessions + 1)
    }

    fun withLevel(newLevel: Int): LevelState = if (newLevel == level) this else LevelState(newLevel)

    companion object {
        const val SESSIONS_TO_LEVEL_UP = 3
    }
}

/** Days in a row with practice, ending today, or yesterday if today's practice is still to come. */
fun streak(practiceDays: Set<LocalDate>, today: LocalDate): Int {
    val last = if (today in practiceDays) today else today.minusDays(1)
    return generateSequence(last) { it.minusDays(1) }.takeWhile { it in practiceDays }.count()
}

/** One answered problem from a finished session. */
data class AnswerRecord(val date: LocalDate, val type: ProblemType, val correct: Boolean, val timeMs: Long)

data class DayAccuracy(val date: LocalDate, val percent: Int?)

data class WeakType(val type: ProblemType, val percent: Int)

data class ProgressSummary(
    /** Oldest first. Days without practice have no percent. */
    val days: List<DayAccuracy>,
    val averageSeconds: Int?,
    val weakest: List<WeakType>,
)

const val PROGRESS_DAYS = 30
private const val MIN_ANSWERS_PER_TYPE = 5

fun summarise(records: List<AnswerRecord>, today: LocalDate): ProgressSummary {
    val firstDay = today.minusDays(PROGRESS_DAYS - 1L)
    val recent = records.filter { it.date in firstDay..today }
    val byDay = recent.groupBy { it.date }
    return ProgressSummary(
        days = (0L until PROGRESS_DAYS).map { offset ->
            val date = firstDay.plusDays(offset)
            DayAccuracy(date, byDay[date]?.accuracy())
        },
        averageSeconds = if (recent.isEmpty()) null else (recent.map { it.timeMs }.average() / 1000).roundToInt(),
        weakest = recent.groupBy { it.type }
            .filterValues { it.size >= MIN_ANSWERS_PER_TYPE }
            .map { (type, answers) -> WeakType(type, answers.accuracy()) }
            // A type with no mistakes is not a weak spot.
            .filter { it.percent < 100 }
            .sortedBy { it.percent }
            .take(3),
    )
}

private fun List<AnswerRecord>.accuracy() = accuracyPercent(count { it.correct }, size)
