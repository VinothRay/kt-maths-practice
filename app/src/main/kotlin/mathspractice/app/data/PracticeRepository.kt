package mathspractice.app.data

import androidx.room.withTransaction
import java.time.Clock
import java.time.LocalDate
import mathspractice.core.AnswerRecord
import mathspractice.core.DEFAULT_NAME
import mathspractice.core.LevelState
import mathspractice.core.MAX_LEVEL
import mathspractice.core.MIN_LEVEL
import mathspractice.core.PROGRESS_DAYS
import mathspractice.core.ProgressSummary
import mathspractice.core.SET_SIZES
import mathspractice.core.SetBuilder
import mathspractice.core.stars
import mathspractice.core.streak
import mathspractice.core.summarise

data class HomeInfo(
    val name: String,
    val level: Int,
    val setSize: Int,
    val streak: Int,
    val practisedToday: Boolean,
    /** How many problems are already answered in today's paused session, or null if there is none. */
    val pausedAt: Int?,
)

data class ActiveSession(val id: Long, val attempts: List<AttemptRow>)

data class SessionResult(val correct: Int, val total: Int, val stars: Int, val streak: Int)

data class ParentSettings(val setSize: Int, val level: Int, val name: String)

class PracticeRepository(
    private val database: PracticeDatabase,
    private val clock: Clock = Clock.systemDefaultZone(),
    private val setBuilder: SetBuilder = SetBuilder(),
) {
    private val dao = database.dao()

    private fun today(): LocalDate = LocalDate.now(clock)
    private suspend fun settingsRow() = dao.settings() ?: SettingsRow()
    private suspend fun practiceDays() = dao.practiceDays().map(LocalDate::ofEpochDay).toSet()

    suspend fun home(): HomeInfo = database.withTransaction {
        val today = today()
        dao.dropUnfinishedFromOtherDays(today.toEpochDay())
        val settings = settingsRow()
        val days = practiceDays()
        HomeInfo(
            name = settings.name,
            level = settings.level,
            setSize = settings.setSize,
            streak = streak(days, today),
            practisedToday = today in days,
            pausedAt = dao.unfinishedSession(today.toEpochDay())
                ?.let { session -> dao.attempts(session.id).count { it.typed != null } },
        )
    }

    /** Today's paused session if there is one, and a new set of problems otherwise. */
    suspend fun startOrResume(): ActiveSession = database.withTransaction {
        val today = today().toEpochDay()
        dao.dropUnfinishedFromOtherDays(today)
        val id = dao.unfinishedSession(today)?.id ?: createSession(today)
        ActiveSession(id, dao.attempts(id))
    }

    private suspend fun createSession(today: Long): Long {
        val settings = settingsRow()
        val problems = setBuilder.build(
            level = settings.level,
            size = settings.setSize,
            name = settings.name,
            missed = dao.recentlyMissed().toSet(),
            usedFingerprints = dao.fingerprints().toSet(),
        )
        val id = dao.insert(
            SessionRow(
                epochDay = today,
                startedAt = clock.millis(),
                level = settings.level,
                size = problems.size,
                fingerprint = SetBuilder.fingerprint(problems),
            ),
        )
        dao.insert(
            problems.mapIndexed { index, problem ->
                AttemptRow(
                    sessionId = id,
                    position = index,
                    type = problem.type,
                    question = problem.question,
                    answer = problem.answer,
                    working = problem.working,
                )
            },
        )
        return id
    }

    /**
     * Saves an answer. The last one also finishes the session and updates the level.
     * Returns the new level if the child has just moved up.
     */
    suspend fun answer(attempt: AttemptRow, typed: Int, timeMs: Long): Int? = database.withTransaction {
        if (dao.answer(attempt.id, typed, timeMs) == 0) return@withTransaction null
        val attempts = dao.attempts(attempt.sessionId)
        if (attempts.any { it.typed == null }) return@withTransaction null

        dao.finish(attempt.sessionId, clock.millis())
        val settings = settingsRow()
        val before = LevelState(settings.level, settings.goodSessions)
        val after = before.afterSession(
            sessionLevel = dao.session(attempt.sessionId).level,
            correct = attempts.count { it.typed == it.answer },
            total = attempts.size,
        )
        dao.save(settings.copy(level = after.level, goodSessions = after.goodSessions))
        after.level.takeIf { it > before.level }
    }

    suspend fun result(sessionId: Long): SessionResult = database.withTransaction {
        val attempts = dao.attempts(sessionId)
        val correct = attempts.count { it.typed == it.answer }
        SessionResult(correct, attempts.size, stars(correct, attempts.size), streak(practiceDays(), today()))
    }

    suspend fun streak(): Int = streak(practiceDays(), today())

    suspend fun progress(): ProgressSummary {
        val today = today()
        val from = today.minusDays(PROGRESS_DAYS - 1L).toEpochDay()
        val records = dao.finishedAnswers(from).map {
            AnswerRecord(LocalDate.ofEpochDay(it.epochDay), it.type, it.correct, it.timeMs)
        }
        return summarise(records, today)
    }

    suspend fun parentSettings(): ParentSettings = settingsRow().run { ParentSettings(setSize, level, name) }

    suspend fun save(changed: ParentSettings) = database.withTransaction {
        require(changed.setSize in SET_SIZES && changed.level in MIN_LEVEL..MAX_LEVEL)
        val old = settingsRow()
        val levelState = LevelState(old.level, old.goodSessions).withLevel(changed.level)
        dao.save(
            old.copy(
                setSize = changed.setSize,
                level = levelState.level,
                goodSessions = levelState.goodSessions,
                name = changed.name.trim().ifEmpty { DEFAULT_NAME },
            ),
        )
    }

    suspend fun hasPin(): Boolean = settingsRow().pinHash != null

    suspend fun choosePin(pin: String) = database.withTransaction {
        val salt = PinHasher.newSalt()
        dao.save(settingsRow().copy(pinHash = PinHasher.hash(pin, salt), pinSalt = salt))
    }

    suspend fun isPinCorrect(pin: String): Boolean {
        val settings = settingsRow()
        val salt = settings.pinSalt ?: return false
        return PinHasher.hash(pin, salt) == settings.pinHash
    }
}
