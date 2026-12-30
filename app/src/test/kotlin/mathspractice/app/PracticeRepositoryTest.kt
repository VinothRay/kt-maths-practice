package mathspractice.app

import android.Manifest
import android.content.pm.PackageManager
import java.time.Duration
import kotlinx.coroutines.runBlocking
import mathspractice.app.data.ParentSettings
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment

@RunWith(RobolectricTestRunner::class)
class PracticeRepositoryTest {
    private val clock = FakeClock()

    @Test
    fun `results survive closing and reopening the app`() = runBlocking<Unit> {
        openDatabase("reopen.db").run { repository(this, clock).finishSession(wrong = 3); close() }
        val reopened = openDatabase("reopen.db")
        val repository = repository(reopened, clock)
        assertTrue(repository.home().practisedToday)
        assertEquals(1, repository.home().streak)
        assertEquals(85, repository.progress().days.last().percent)
        assertEquals(5, repository.progress().averageSeconds)
        reopened.close()
    }

    @Test
    fun `a paused session resumes the same day and is dropped the next day`() = runBlocking<Unit> {
        val repository = repository(openDatabase(), clock)
        val session = repository.startOrResume()
        for (attempt in session.attempts.take(7)) repository.answer(attempt, attempt.answer, 1_000)

        clock.advance(Duration.ofHours(5))
        assertEquals(7, repository.home().pausedAt)
        val resumed = repository.startOrResume()
        assertEquals(session.id, resumed.id)
        assertEquals(session.attempts.map { it.question }, resumed.attempts.map { it.question })
        assertEquals(7, resumed.attempts.indexOfFirst { it.typed == null })

        clock.advance(Duration.ofDays(1))
        assertNull(repository.home().pausedAt)
        assertEquals(0, repository.home().streak)
        assertTrue(repository.progress().days.all { it.percent == null })
        val fresh = repository.startOrResume()
        assertNotEquals(session.id, fresh.id)
        assertTrue(fresh.attempts.all { it.typed == null })
    }

    @Test
    fun `a session that ends after midnight belongs to the day it started`() = runBlocking<Unit> {
        clock.advance(Duration.ofMinutes(13 * 60 + 55))
        val repository = repository(openDatabase(), clock)
        val attempts = repository.startOrResume().attempts
        clock.advance(Duration.ofMinutes(10))
        for (attempt in attempts) repository.answer(attempt, attempt.answer, 1_000)
        assertFalse(repository.home().practisedToday)
        assertEquals(1, repository.home().streak)
    }

    @Test
    fun `level goes up after three good sessions, even on one day`() = runBlocking<Unit> {
        val repository = repository(openDatabase(), clock)
        assertNull(repository.finishSession(wrong = 2))
        assertNull(repository.finishSession(wrong = 2))
        assertEquals(1, repository.home().level)
        assertEquals(2, repository.finishSession(wrong = 2))
        assertEquals(2, repository.home().level)
        assertTrue(repository.startOrResume().attempts.any { it.type.level == 2 })
    }

    @Test
    fun `a second tap on OK does not change a saved answer`() = runBlocking<Unit> {
        val repository = repository(openDatabase(), clock)
        val attempt = repository.startOrResume().attempts.first()
        repository.answer(attempt, attempt.answer, 1_000)
        repository.answer(attempt, attempt.answer + 1, 9_000)
        assertEquals(attempt.answer, repository.startOrResume().attempts.first().typed)
    }

    @Test
    fun `new settings start with the next session`() = runBlocking<Unit> {
        val repository = repository(openDatabase(), clock)
        repository.startOrResume()
        repository.save(ParentSettings(setSize = 30, level = 2, name = "  Ravi "))
        assertEquals(20, repository.startOrResume().attempts.size)
        repository.finishSession()
        val next = repository.startOrResume().attempts
        assertEquals(30, next.size)
        assertEquals(8, next.count { it.type.isMoney })
        assertTrue(next.any { "Ravi" in it.question })
        assertTrue(next.none { "Mia" in it.question })
    }

    @Test
    fun `an empty name goes back to Mia`() = runBlocking<Unit> {
        val repository = repository(openDatabase(), clock)
        repository.save(ParentSettings(20, 1, "  "))
        assertEquals("Mia", repository.parentSettings().name)
    }

    @Test
    fun `only the chosen PIN is accepted, and settings keep it`() = runBlocking<Unit> {
        val repository = repository(openDatabase(), clock)
        assertFalse(repository.hasPin())
        repository.choosePin("4821")
        repository.save(ParentSettings(40, 1, "Mia"))
        assertTrue(repository.isPinCorrect("4821"))
        assertFalse(repository.isPinCorrect("1234"))
    }

    @Test
    fun `the app does not ask for internet access`() {
        val app = RuntimeEnvironment.getApplication()
        val requested = app.packageManager
            .getPackageInfo(app.packageName, PackageManager.GET_PERMISSIONS).requestedPermissions.orEmpty()
        assertFalse(Manifest.permission.INTERNET in requested)
    }
}
