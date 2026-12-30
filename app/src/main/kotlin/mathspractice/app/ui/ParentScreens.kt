package mathspractice.app.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.FilterChip
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import mathspractice.app.data.ParentSettings
import mathspractice.app.data.PracticeRepository
import mathspractice.core.DEFAULT_NAME
import mathspractice.core.DayAccuracy
import mathspractice.core.ProgressSummary
import mathspractice.core.SET_SIZES

private const val PIN_LENGTH = 4
private const val MAX_NAME_LENGTH = 20

/** The PIN is asked for on every visit: nothing here is remembered once the screen closes. */
@Composable
fun ParentRoute(repository: PracticeRepository, onClose: () -> Unit) {
    var hasPin by remember { mutableStateOf<Boolean?>(null) }
    var unlocked by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    LaunchedEffect(repository) { hasPin = repository.hasPin() }

    if (unlocked) {
        ParentArea(repository, onClose)
        return
    }
    when (hasPin) {
        null -> Unit
        false -> ChoosePin(onClose) { pin ->
            scope.launch {
                withContext(Dispatchers.Default) { repository.choosePin(pin) }
                unlocked = true
            }
        }
        true -> {
            var wrong by remember { mutableStateOf(false) }
            PinEntry(
                title = "Enter the parent PIN",
                message = if (wrong) "That PIN isn't right. Try again." else "This area is for parents.",
                onClose = onClose,
            ) { pin ->
                scope.launch {
                    val correct = withContext(Dispatchers.Default) { repository.isPinCorrect(pin) }
                    if (correct) unlocked = true else wrong = true
                }
            }
        }
    }
}

@Composable
private fun ChoosePin(onClose: () -> Unit, onChosen: (String) -> Unit) {
    var first by remember { mutableStateOf<String?>(null) }
    var different by remember { mutableStateOf(false) }
    val chosen = first
    if (chosen == null) {
        PinEntry(
            title = "Choose a parent PIN",
            message = if (different) {
                "The two PINs were different. Choose again."
            } else {
                "Keep it safe. If you forget it, the only way back in is to clear the app's data, " +
                    "which also erases all progress."
            },
            onClose = onClose,
        ) { first = it }
    } else {
        PinEntry("Enter the PIN again", "This checks that it was typed correctly.", onClose) {
            if (it == chosen) {
                onChosen(it)
            } else {
                different = true
                first = null
            }
        }
    }
}

@Composable
private fun PinEntry(title: String, message: String, onClose: () -> Unit, onPin: (String) -> Unit) {
    var pin by remember { mutableStateOf("") }
    Column(Modifier.fillMaxSize().padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        CloseButton(onClose, Modifier.align(Alignment.Start))
        Column(
            Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                title, Modifier.testTag("pin-title"),
                fontSize = 26.sp, lineHeight = 34.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center,
            )
            Text(
                message, Modifier.padding(8.dp).testTag("pin-message"),
                fontSize = 17.sp, lineHeight = 24.sp, color = InkSoft, textAlign = TextAlign.Center,
            )
            Row(
                Modifier.padding(20.dp).semantics { contentDescription = "${pin.length} of $PIN_LENGTH digits typed" },
                horizontalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                repeat(PIN_LENGTH) { Surface(Modifier.size(20.dp), CircleShape, if (it < pin.length) Leaf else Line) {} }
            }
        }
        NumberPad(
            onDigit = {
                pin += it
                if (pin.length == PIN_LENGTH) {
                    val complete = pin
                    pin = ""
                    onPin(complete)
                }
            },
            onDelete = { pin = pin.dropLast(1) },
            onOk = null,
            okEnabled = false,
        )
    }
}

@Composable
private fun CloseButton(onClose: () -> Unit, modifier: Modifier = Modifier) {
    TextButton(onClose, modifier.heightIn(min = 48.dp).testTag("close")) { Text("Close", fontSize = 18.sp) }
}

@Composable
private fun ParentArea(repository: PracticeRepository, onClose: () -> Unit) {
    var showSettings by remember { mutableStateOf(false) }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp)) {
        CloseButton(onClose)
        Row(Modifier.padding(horizontal = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(!showSettings, { showSettings = false }, { Text("Progress", fontSize = 18.sp) }, Modifier.testTag("tab-progress"))
            FilterChip(showSettings, { showSettings = true }, { Text("Settings", fontSize = 18.sp) }, Modifier.testTag("tab-settings"))
        }
        Column(Modifier.padding(8.dp)) {
            if (showSettings) SettingsRoute(repository) else ProgressRoute(repository)
        }
    }
}

@Composable
private fun ProgressRoute(repository: PracticeRepository) {
    var data by remember { mutableStateOf<Pair<ProgressSummary, Int>?>(null) }
    LaunchedEffect(repository) { data = repository.progress() to repository.streak() }
    data?.let { (summary, streak) -> ProgressContent(summary, streak) }
}

@Composable
fun ProgressContent(summary: ProgressSummary, streak: Int) {
    Heading("Accuracy, last 30 days")
    if (summary.days.all { it.percent == null }) {
        Text("The chart fills in after the first finished practice.", fontSize = 17.sp, color = InkSoft)
    } else {
        AccuracyChart(summary.days)
        Text("The dashed line is 90%. Three sessions in a row at or above it move the child up a level.",
            Modifier.padding(top = 8.dp), fontSize = 15.sp, color = InkSoft)
    }
    Heading("At a glance")
    Fact("Current streak", daysText(streak), "progress-streak")
    Fact("Average time per problem", summary.averageSeconds?.let { "$it sec" } ?: "None yet", "progress-time")
    Heading("Needs most practice")
    if (summary.weakest.isEmpty()) {
        Text("No weak spots found yet. A problem type is judged after 5 answers.", fontSize = 17.sp, color = InkSoft)
    }
    for (weak in summary.weakest) Fact(weak.type.label, "${weak.percent}%", "weak-${weak.type.name}")
}

@Composable
private fun Heading(text: String) = Text(
    text, Modifier.padding(top = 24.dp, bottom = 8.dp),
    fontSize = 22.sp, lineHeight = 28.sp, fontWeight = FontWeight.Bold,
)

@Composable
private fun Fact(label: String, value: String, tag: String) {
    Row(
        Modifier.fillMaxWidth().padding(vertical = 8.dp).testTag(tag).semantics(mergeDescendants = true) {},
        horizontalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text(label, Modifier.weight(1f), fontSize = 17.sp)
        Text(value, fontSize = 17.sp, fontWeight = FontWeight.Bold)
    }
}

private val dayMonth = DateTimeFormatter.ofPattern("d MMM", Locale.ENGLISH)

@Composable
private fun AccuracyChart(days: List<DayAccuracy>) {
    val practised = days.filter { it.percent != null }
    val description = "Accuracy by day: " + practised.joinToString { "${it.date.format(dayMonth)} ${it.percent}%" }
    Row(Modifier.fillMaxWidth()) {
        Box(Modifier.weight(1f).height(160.dp).testTag("chart").semantics { contentDescription = description }) {
            Canvas(Modifier.fillMaxSize()) {
                val slot = size.width / days.size
                val bar = slot * 0.7f
                for (percent in listOf(0, 50, 100)) {
                    val y = size.height * (100 - percent) / 100
                    drawLine(Line, Offset(0f, y), Offset(size.width, y), 1.dp.toPx())
                }
                days.forEachIndexed { index, day ->
                    val percent = day.percent ?: return@forEachIndexed
                    // A 0% day still shows a sliver, so it does not look like a day off.
                    val height = maxOf(size.height * percent / 100, 3.dp.toPx())
                    drawRoundRect(
                        Leaf,
                        Offset(index * slot + (slot - bar) / 2, size.height - height),
                        Size(bar, height),
                        CornerRadius(2.dp.toPx()),
                    )
                }
                val goal = size.height * 0.1f
                drawLine(
                    Wrong, Offset(0f, goal), Offset(size.width, goal), 1.5.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(6.dp.toPx(), 4.dp.toPx())),
                )
            }
        }
        Column(Modifier.height(160.dp).padding(start = 6.dp), verticalArrangement = Arrangement.SpaceBetween) {
            for (label in listOf("100%", "50%", "0%")) Text(label, fontSize = 12.sp, lineHeight = 14.sp, color = InkSoft)
        }
    }
    Row(Modifier.fillMaxWidth().padding(top = 4.dp, end = 36.dp), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(days.first().date.format(dayMonth), fontSize = 13.sp, color = InkSoft)
        Text("Today", fontSize = 13.sp, color = InkSoft)
    }
}

@Composable
private fun SettingsRoute(repository: PracticeRepository) {
    var saved by remember { mutableStateOf<ParentSettings?>(null) }
    var justSaved by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    LaunchedEffect(repository) { saved = repository.parentSettings() }
    saved?.let { current ->
        SettingsContent(current, justSaved, onEdit = { justSaved = false }) { changed ->
            scope.launch {
                repository.save(changed)
                justSaved = true
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SettingsContent(
    initial: ParentSettings,
    justSaved: Boolean,
    onEdit: () -> Unit,
    onSave: (ParentSettings) -> Unit,
) {
    var size by remember { mutableStateOf(initial.setSize) }
    var level by remember { mutableStateOf(initial.level) }
    var name by remember { mutableStateOf(if (initial.name == DEFAULT_NAME) "" else initial.name) }

    Heading("Problems a day")
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        for (option in SET_SIZES) {
            FilterChip(
                size == option, { size = option; onEdit() }, { Text("$option", fontSize = 18.sp) },
                Modifier.heightIn(min = 48.dp).testTag("size-$option"),
            )
        }
    }
    Heading("Level")
    for ((option, title) in levelNames) {
        FilterChip(
            level == option, { level = option; onEdit() }, { Text("$option: $title", fontSize = 18.sp) },
            Modifier.heightIn(min = 48.dp).testTag("level-$option"),
        )
    }
    Text(
        "The app moves the child up by itself. Changing the level here restarts the count towards the next one.",
        Modifier.padding(top = 4.dp), fontSize = 15.sp, color = InkSoft,
    )
    Heading("Name in word problems")
    OutlinedTextField(
        name,
        { name = it.take(MAX_NAME_LENGTH); onEdit() },
        Modifier.fillMaxWidth().testTag("name"),
        placeholder = { Text(DEFAULT_NAME) },
        supportingText = { Text("Stored only on this phone.") },
        singleLine = true,
        shape = RoundedCornerShape(16.dp),
    )
    Spacer(Modifier.height(16.dp))
    BigButton("Save", { onSave(ParentSettings(size, level, name)) }, Modifier.testTag("save"))
    if (justSaved) {
        Text(
            "Saved. The changes start with the next new practice.",
            Modifier.padding(top = 12.dp).testTag("saved"), fontSize = 17.sp, color = Right,
        )
    }
}
