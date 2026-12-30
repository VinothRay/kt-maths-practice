package mathspractice.app.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.launch
import mathspractice.app.data.HomeInfo
import mathspractice.app.data.PracticeRepository
import mathspractice.app.data.SessionResult

private enum class Screen { HOME, PRACTICE, RESULTS, PARENT }

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun MathsPracticeUi(repository: PracticeRepository) = MathsTheme {
    var screen by rememberSaveable { mutableStateOf(Screen.HOME) }
    var practiceRun by rememberSaveable { mutableIntStateOf(0) }
    var finishedId by rememberSaveable { mutableLongStateOf(0L) }
    var newLevel by rememberSaveable { mutableStateOf<Int?>(null) }

    BackHandler(enabled = screen != Screen.HOME) { screen = Screen.HOME }

    Surface(Modifier.fillMaxSize().semantics { testTagsAsResourceId = true }, color = Paper) {
        Box(Modifier.safeDrawingPadding(), contentAlignment = Alignment.TopCenter) {
            Box(Modifier.widthIn(max = 600.dp).fillMaxSize()) {
                when (screen) {
                    Screen.HOME -> HomeRoute(
                        repository,
                        onStart = {
                            practiceRun++
                            screen = Screen.PRACTICE
                        },
                        onParent = { screen = Screen.PARENT },
                    )
                    Screen.PRACTICE -> PracticeRoute(
                        // A new key gives each visit its own view model, which picks up where the last one stopped.
                        viewModel(key = "practice-$practiceRun") { PracticeViewModel(repository) },
                        onPause = { screen = Screen.HOME },
                        onFinished = {
                            finishedId = it.id
                            newLevel = it.newLevel
                            screen = Screen.RESULTS
                        },
                    )
                    Screen.RESULTS -> ResultsRoute(repository, finishedId, newLevel) { screen = Screen.HOME }
                    Screen.PARENT -> ParentRoute(repository) { screen = Screen.HOME }
                }
            }
        }
    }
}

@Composable
private fun HomeRoute(repository: PracticeRepository, onStart: () -> Unit, onParent: () -> Unit) {
    var info by remember { mutableStateOf<HomeInfo?>(null) }
    val scope = rememberCoroutineScope()
    // Runs again whenever the app comes back to the front, because the day may have changed.
    LifecycleResumeEffect(repository) {
        val job = scope.launch { info = repository.home() }
        onPauseOrDispose { job.cancel() }
    }
    info?.let { HomeScreen(it, onStart, onParent) }
}

@Composable
private fun PracticeRoute(
    viewModel: PracticeViewModel,
    onPause: () -> Unit,
    onFinished: (FinishedSession) -> Unit,
) {
    LifecycleResumeEffect(viewModel) {
        viewModel.onScreenVisible()
        onPauseOrDispose { viewModel.onScreenHidden() }
    }
    val finished = viewModel.finished
    LaunchedEffect(finished) { finished?.let(onFinished) }
    viewModel.state?.let {
        PracticeScreen(it, viewModel::type, viewModel::delete, viewModel::submit, viewModel::next, onPause)
    }
}

@Composable
private fun ResultsRoute(repository: PracticeRepository, sessionId: Long, newLevel: Int?, onDone: () -> Unit) {
    var result by remember { mutableStateOf<SessionResult?>(null) }
    LaunchedEffect(sessionId) { result = repository.result(sessionId) }
    result?.let { ResultsScreen(it, newLevel, onDone) }
}
