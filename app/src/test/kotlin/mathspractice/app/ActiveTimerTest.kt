package mathspractice.app

import mathspractice.app.ui.ActiveTimer
import org.junit.Assert.assertEquals
import org.junit.Test

class ActiveTimerTest {
    @Test
    fun `time stops while the app is in the background`() {
        var now = 1_000L
        val timer = ActiveTimer { now }
        timer.resume()
        now += 3_000
        timer.pause()
        now += 60_000
        assertEquals(3_000, timer.elapsed())
        timer.resume()
        now += 2_000
        assertEquals(5_000, timer.elapsed())
        timer.restart()
        now += 500
        assertEquals(500, timer.elapsed())
    }

    @Test
    fun `restarting in the background does not start the clock`() {
        var now = 0L
        val timer = ActiveTimer { now }
        timer.restart()
        now += 5_000
        assertEquals(0, timer.elapsed())
    }
}
