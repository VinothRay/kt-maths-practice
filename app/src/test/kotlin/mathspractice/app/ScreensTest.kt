package mathspractice.app

import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.unit.dp
import java.time.Duration
import kotlinx.coroutines.runBlocking
import mathspractice.app.data.AttemptRow
import mathspractice.app.data.ParentSettings
import mathspractice.app.ui.MathsPracticeUi
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h740dp-xhdpi")
class ScreensTest {
    @get:Rule
    val compose = createComposeRule()

    private val clock = FakeClock()
    private val database = openDatabase()
    private val repository = repository(database, clock)

    @After
    fun close() = database.close()

    private fun tag(tag: String): SemanticsNodeInteraction {
        compose.waitUntil(5_000) { compose.onAllNodesWithTag(tag).fetchSemanticsNodes().isNotEmpty() }
        return compose.onNodeWithTag(tag)
    }

    private fun waitForText(tag: String, text: String) = compose.waitUntil(5_000) {
        compose.onAllNodes(hasTestTag(tag)).fetchSemanticsNodes().isNotEmpty() &&
            runCatching { compose.onNodeWithTag(tag).assertTextContains(text, substring = true) }.isSuccess
    }

    private fun launch() = compose.setContent { MathsPracticeUi(repository) }

    private fun enter(digits: String) = digits.forEach { tag("key-$it").performClick() }

    private fun attempts(): List<AttemptRow> = runBlocking { repository.startOrResume().attempts }

    private fun answer(attempt: AttemptRow, number: Int) {
        waitForText("position", "${attempt.position + 1} of")
        enter("$number")
        tag("key-ok").performClick()
        tag("verdict")
    }

    @Test
    fun `a full session goes from home to results and back`() {
        launch()
        tag("start").assertTextContains("Start today's practice").performClick()
        tag("question")
        for (attempt in attempts()) {
            val wrong = attempt.position < 3
            answer(attempt, if (wrong) attempt.answer + 1 else attempt.answer)
            tag("verdict").assertTextEquals(if (wrong) "Not quite" else "That's right!")
            if (wrong) tag("correct-answer").assertTextEquals("The answer is ${attempt.answer}.")
            tag("next").performClick()
        }
        tag("score").assertTextEquals("17 out of 20")
        compose.onNodeWithText("1 day in a row").assertExists()
        tag("done").performScrollTo().performClick()
        tag("start").assertTextContains("Practise again")
    }

    @Test
    fun `a wrong money answer shows both steps`() {
        runBlocking { repository.save(ParentSettings(20, 2, "Mia")) }
        val session = attempts()
        val money = session.first { it.type.isMoney }
        // Answer everything before the first money problem, so that it is the one on screen.
        runBlocking {
            for (attempt in session.take(money.position)) repository.answer(attempt, attempt.answer, 1_000)
        }
        launch()
        tag("start").assertTextContains("Resume practice").performClick()
        tag("question").assertTextEquals(money.question)
        answer(money, money.answer + 1)
        val (first, second) = money.working!!.split(", then ")
        compose.onNodeWithText("Step 1:  $first").assertExists()
        compose.onNodeWithText("Step 2:  $second").assertExists()
    }

    @Test
    fun `keys are large and OK waits for a digit`() {
        launch()
        tag("start").performClick()
        for (digit in 0..9) tag("key-$digit").assertHeightIsAtLeast(64.dp)
        tag("key-ok").assertHeightIsAtLeast(64.dp).assertIsNotEnabled()
        enter("05")
        tag("typed").assertTextEquals("5")
        tag("key-delete").performClick()
        tag("key-ok").assertIsNotEnabled()
    }

    @Test
    fun `pausing keeps the place`() {
        launch()
        tag("start").performClick()
        tag("question")
        val first = attempts().first()
        answer(first, first.answer)
        tag("next").performClick()
        waitForText("position", "2 of 20")
        tag("pause").performClick()
        tag("start").assertTextContains("Resume practice").performClick()
        waitForText("position", "2 of 20")
    }

    @Test
    fun `reaching a new level is announced`() {
        runBlocking { repeat(2) { repository.finishSession() } }
        val session = attempts()
        runBlocking { for (a in session.dropLast(1)) repository.answer(a, a.answer, 1_000) }
        launch()
        tag("start").performClick()
        answer(session.last(), session.last().answer)
        tag("next").performClick()
        compose.waitUntil(5_000) { compose.onAllNodesWithTag("score").fetchSemanticsNodes().isNotEmpty() }
        compose.onNodeWithText("You reached Level 2: Percents and money!").assertExists()
    }

    @Test
    fun `the parent area needs the PIN and saves settings`() {
        launch()
        tag("parent").performScrollTo().performClick()
        waitForText("pin-title", "Choose")
        enter("4821")
        waitForText("pin-title", "again")
        enter("4822")
        waitForText("pin-message", "different")
        enter("4821")
        waitForText("pin-title", "again")
        enter("4821")
        tag("tab-settings")
        tag("close").performClick()

        tag("parent").performScrollTo().performClick()
        waitForText("pin-title", "Enter the parent PIN")
        enter("1111")
        waitForText("pin-message", "isn't right")
        compose.onNodeWithTag("tab-settings").assertDoesNotExist()
        enter("4821")
        tag("tab-settings").performClick()
        tag("size-30").performScrollTo().performClick()
        tag("level-2").performScrollTo().performClick()
        tag("name").performScrollTo().performTextInput("Ravi")
        tag("save").performScrollTo().performClick()
        tag("saved")
        tag("close").performScrollTo().performClick()

        tag("start").performClick()
        waitForText("position", "1 of 30")
        val session = attempts()
        check(session.size == 30 && session.any { "Ravi" in it.question })
    }

    @Test
    fun `progress shows accuracy, streak, time and weak types`() {
        runBlocking {
            repeat(30) { day ->
                repository.finishSession(wrong = if (day % 2 == 0) 4 else 2, timeMs = 6_000)
                if (day < 29) clock.advance(Duration.ofDays(1))
            }
            repository.choosePin("1234")
        }
        launch()
        tag("parent").performScrollTo().performClick()
        waitForText("pin-title", "Enter the parent PIN")
        enter("1234")
        val chart = tag("chart").fetchSemanticsNode().config[SemanticsProperties.ContentDescription].single()
        assertTrue(chart, "15 Jan 80%" in chart && chart.endsWith("13 Feb 90%"))
        assertEquals(30, chart.split("%").size - 1)
        tag("progress-streak").assertTextContains("30 days")
        tag("progress-time").assertTextContains("6 sec")
        assertTrue(compose.onAllNodes(hasText("Needs most practice")).fetchSemanticsNodes().isNotEmpty())
        val weakest = runBlocking { repository.progress().weakest }
        assertEquals(3, weakest.size)
        for (weak in weakest) tag("weak-${weak.type.name}").assertTextContains("${weak.percent}%")
    }
}
