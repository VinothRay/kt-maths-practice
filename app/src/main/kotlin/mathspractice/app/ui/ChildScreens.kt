package mathspractice.app.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import mathspractice.app.data.HomeInfo
import mathspractice.app.data.SessionResult
import mathspractice.core.DEFAULT_NAME
import mathspractice.core.ProblemType

internal val levelNames = mapOf(1 to "Fractions", 2 to "Percents and money", 3 to "Harder percents")

@Composable
fun HomeScreen(info: HomeInfo, onStart: () -> Unit, onParent: () -> Unit) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp)) {
        Text(
            if (info.name == DEFAULT_NAME) "Hello!" else "Hello, ${info.name}!",
            fontSize = 34.sp, lineHeight = 40.sp, fontWeight = FontWeight.Bold,
        )
        Text("Level ${info.level}: ${levelNames[info.level]}", fontSize = 18.sp, color = InkSoft)
        Spacer(Modifier.height(24.dp))
        StreakCard(info)
        Spacer(Modifier.height(32.dp))
        val label = when {
            info.pausedAt != null -> "Resume practice"
            info.practisedToday -> "Practise again"
            else -> "Start today's practice"
        }
        BigButton(label, onStart, Modifier.testTag("start"))
        Text(
            when {
                info.pausedAt != null -> "You stopped after ${info.pausedAt} problems."
                info.practisedToday -> "Today's practice is done. Well done!"
                else -> "${info.setSize} new problems are ready."
            },
            Modifier.fillMaxWidth().padding(top = 12.dp),
            fontSize = 18.sp, color = InkSoft, textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(40.dp))
        TextButton(onParent, Modifier.align(centred).heightIn(min = 48.dp).testTag("parent")) {
            Text("For parents", fontSize = 18.sp)
        }
    }
}

@Composable
private fun StreakCard(info: HomeInfo) {
    Surface(Modifier.fillMaxWidth(), shape = RoundedCornerShape(24.dp), color = SunPale) {
        Row(Modifier.padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
            Star(filled = info.streak > 0, Modifier.size(56.dp))
            Spacer(Modifier.width(16.dp))
            Column(Modifier.testTag("streak")) {
                Text(
                    if (info.streak == 0) "Start a streak" else "${daysText(info.streak)} in a row",
                    fontSize = 24.sp, fontWeight = FontWeight.Bold,
                )
                Text(
                    if (info.streak == 0) "Practise today to earn your first day." else "Practise every day to keep it going.",
                    fontSize = 16.sp, color = InkSoft,
                )
            }
        }
    }
}

@Composable
fun PracticeScreen(
    state: PracticeState,
    onDigit: (Int) -> Unit,
    onDelete: () -> Unit,
    onOk: () -> Unit,
    onNext: () -> Unit,
    onPause: () -> Unit,
) {
    Column(Modifier.fillMaxSize().padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            TextButton(onPause, Modifier.heightIn(min = 48.dp).testTag("pause")) { Text("Pause", fontSize = 18.sp) }
            Spacer(Modifier.weight(1f))
            Text("${state.number} of ${state.total}", Modifier.testTag("position"), fontSize = 18.sp, color = InkSoft)
        }
        LinearProgressIndicator(
            progress = { state.number.toFloat() / state.total },
            modifier = Modifier.fillMaxWidth().height(10.dp).clearAndSetSemantics {},
            color = Sun, trackColor = Line, drawStopIndicator = {},
        )
        Column(
            Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()).padding(vertical = 16.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            val isWordProblem = state.problem.type.isMoney || state.problem.type == ProblemType.PERCENT_WORD
            Text(
                state.problem.question,
                Modifier.testTag("question"),
                fontSize = if (isWordProblem) 24.sp else 40.sp,
                lineHeight = if (isWordProblem) 34.sp else 48.sp,
                fontWeight = if (isWordProblem) FontWeight.Medium else FontWeight.Bold,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(20.dp))
            TypedAnswer(state)
        }
        if (state.answered) {
            Feedback(state, onNext)
        } else {
            NumberPad(onDigit, onDelete, onOk, okEnabled = state.typed.isNotEmpty())
        }
    }
}

@Composable
private fun TypedAnswer(state: PracticeState) {
    val unit = when {
        state.problem.type.isMoney -> " rs"
        state.problem.question.endsWith("= ?%") -> "%"
        else -> ""
    }
    val background = when {
        !state.answered -> androidx.compose.ui.graphics.Color.White
        state.isCorrect -> RightPale
        else -> WrongPale
    }
    Surface(shape = RoundedCornerShape(18.dp), color = background, border = androidx.compose.foundation.BorderStroke(2.dp, Line)) {
        Text(
            if (state.typed.isEmpty()) "?" else state.typed + unit,
            Modifier.width(180.dp).padding(vertical = 10.dp).testTag("typed"),
            fontSize = 36.sp, lineHeight = 44.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center,
            color = if (state.typed.isEmpty()) InkSoft else Ink,
        )
    }
}

@Composable
private fun Feedback(state: PracticeState, onNext: () -> Unit) {
    val correct = state.isCorrect
    Surface(
        Modifier.fillMaxWidth().semantics { liveRegion = LiveRegionMode.Polite },
        shape = RoundedCornerShape(24.dp),
        color = if (correct) RightPale else WrongPale,
    ) {
        Column(Modifier.padding(20.dp)) {
            Text(
                if (correct) "That's right!" else "Not quite",
                Modifier.testTag("verdict"),
                fontSize = 26.sp, fontWeight = FontWeight.Bold, color = if (correct) Right else Wrong,
            )
            if (!correct) {
                Text(
                    "The answer is ${state.problem.answer}.",
                    Modifier.padding(top = 4.dp).testTag("correct-answer"),
                    fontSize = 22.sp, lineHeight = 30.sp,
                )
                state.problem.working?.let { WorkingSteps(it) }
            }
            Spacer(Modifier.height(16.dp))
            BigButton("Next", onNext, Modifier.testTag("next"))
        }
    }
}

@Composable
private fun WorkingSteps(working: String) {
    Column(Modifier.padding(top = 10.dp).testTag("working")) {
        working.split(", then ").forEachIndexed { index, step ->
            Text("Step ${index + 1}:  $step", fontSize = 20.sp, lineHeight = 30.sp)
        }
    }
}

@Composable
fun ResultsScreen(result: SessionResult, newLevel: Int?, onDone: () -> Unit) {
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Spacer(Modifier.height(24.dp))
        Text("Practice done!", fontSize = 32.sp, lineHeight = 40.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(24.dp))
        Row(
            Modifier.testTag("stars").semantics(mergeDescendants = true) { contentDescription = "${result.stars} of 3 stars" },
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            for (star in 1..3) Star(filled = star <= result.stars, Modifier.size(80.dp))
        }
        Spacer(Modifier.height(24.dp))
        Text(
            "${result.correct} out of ${result.total}",
            Modifier.testTag("score"),
            fontSize = 40.sp, lineHeight = 48.sp, fontWeight = FontWeight.Bold,
        )
        Text("${daysText(result.streak)} in a row", Modifier.padding(top = 8.dp), fontSize = 20.sp, color = InkSoft)
        if (newLevel != null) {
            Spacer(Modifier.height(24.dp))
            Surface(Modifier.fillMaxWidth().testTag("level-up"), shape = RoundedCornerShape(24.dp), color = SunPale) {
                Text(
                    "You reached Level $newLevel: ${levelNames[newLevel]}!",
                    Modifier.padding(20.dp),
                    fontSize = 22.sp, lineHeight = 30.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center,
                )
            }
        }
        Spacer(Modifier.height(40.dp))
        BigButton("Done", onDone, Modifier.testTag("done"))
    }
}
