package mathspractice.app

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import java.time.Clock
import java.time.Duration
import java.time.Instant
import java.time.ZoneId
import java.time.ZoneOffset
import kotlin.random.Random
import mathspractice.app.data.PracticeDatabase
import mathspractice.app.data.PracticeRepository
import mathspractice.core.SetBuilder

class FakeClock(private var now: Instant = Instant.parse("2027-01-15T10:00:00Z")) : Clock() {
    override fun getZone(): ZoneId = ZoneOffset.UTC
    override fun withZone(zone: ZoneId?): Clock = this
    override fun instant(): Instant = now
    fun advance(by: Duration) { now += by }
}

fun openDatabase(name: String? = null): PracticeDatabase {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val builder = if (name == null) {
        Room.inMemoryDatabaseBuilder(context, PracticeDatabase::class.java)
    } else {
        Room.databaseBuilder(context, PracticeDatabase::class.java, name)
    }
    return builder.allowMainThreadQueries().build()
}

fun repository(database: PracticeDatabase, clock: Clock = FakeClock()) =
    PracticeRepository(database, clock, SetBuilder(Random(1)))

/** Answers what is left of today's session, with the first [wrong] of those answers wrong. */
suspend fun PracticeRepository.finishSession(wrong: Int = 0, timeMs: Long = 5_000): Int? {
    var newLevel: Int? = null
    startOrResume().attempts.filter { it.typed == null }.forEachIndexed { index, attempt ->
        newLevel = answer(attempt, if (index < wrong) attempt.answer + 1 else attempt.answer, timeMs)
    }
    return newLevel
}
