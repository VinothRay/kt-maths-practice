package mathspractice.app.ui

import android.os.SystemClock
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import mathspractice.app.data.AttemptRow
import mathspractice.app.data.PracticeRepository

const val MAX_DIGITS = 4

data class PracticeState(
    val problem: AttemptRow,
    val number: Int,
    val total: Int,
    val typed: String = "",
    /** True once the answer is saved and the child sees whether it was right. */
    val answered: Boolean = false,
) {
    val isCorrect get() = typed.toIntOrNull() == problem.answer
}

data class FinishedSession(val id: Long, val newLevel: Int?)

class PracticeViewModel(
    private val repository: PracticeRepository,
    now: () -> Long = SystemClock::elapsedRealtime,
) : ViewModel() {
    var state by mutableStateOf<PracticeState?>(null)
        private set
    var finished by mutableStateOf<FinishedSession?>(null)
        private set

    private val timer = ActiveTimer(now)
    private var attempts = emptyList<AttemptRow>()
    private var newLevel: Int? = null
    private var saving = false

    init {
        viewModelScope.launch {
            attempts = repository.startOrResume().attempts
            show(attempts.indexOfFirst { it.typed == null })
        }
    }

    private fun show(index: Int) {
        state = PracticeState(attempts[index], number = index + 1, total = attempts.size)
        timer.restart()
    }

    fun onScreenVisible() = timer.resume()

    fun onScreenHidden() = timer.pause()

    fun type(digit: Int) = edit { typed ->
        when {
            typed == "0" -> digit.toString()
            typed.length < MAX_DIGITS -> typed + digit
            else -> typed
        }
    }

    fun delete() = edit { it.dropLast(1) }

    private fun edit(change: (String) -> String) {
        val current = state ?: return
        if (!current.answered && !saving) state = current.copy(typed = change(current.typed))
    }

    /** Saves the answer first, then shows whether it was right. */
    fun submit() {
        val current = state ?: return
        val typed = current.typed.toIntOrNull() ?: return
        if (current.answered || saving) return
        saving = true
        val timeMs = timer.elapsed()
        viewModelScope.launch {
            newLevel = repository.answer(current.problem, typed, timeMs)
            state = current.copy(answered = true)
            saving = false
        }
    }

    fun next() {
        val current = state ?: return
        if (!current.answered) return
        if (current.number < current.total) {
            show(current.number)
        } else {
            finished = FinishedSession(current.problem.sessionId, newLevel)
        }
    }
}

/** Counts time only while the practice screen is in front of the child. */
internal class ActiveTimer(private val now: () -> Long) {
    private var counted = 0L
    private var visibleSince: Long? = null

    fun resume() {
        if (visibleSince == null) visibleSince = now()
    }

    fun pause() {
        counted = elapsed()
        visibleSince = null
    }

    /** Starts again from zero, without changing whether the screen is visible. */
    fun restart() {
        counted = 0
        if (visibleSince != null) visibleSince = now()
    }

    fun elapsed(): Long = counted + (visibleSince?.let { now() - it } ?: 0)
}
