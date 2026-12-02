package dev.redfox.morsel.presentation.exercise

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.redfox.morsel.domain.model.StepKind
import dev.redfox.morsel.domain.model.WorkoutDay
import dev.redfox.morsel.domain.model.WorkoutPlan
import dev.redfox.morsel.domain.model.WorkoutStep
import dev.redfox.morsel.domain.model.planWorkout
import dev.redfox.morsel.domain.repository.WorkoutRepository
import java.time.LocalDate
import javax.inject.Inject
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** A running session. [stepIndex] indexes [WorkoutPlan.steps]; [remaining] is whole seconds left. */
data class SessionState(
    val stepIndex: Int = 0,
    val remaining: Int = 0,
    val paused: Boolean = false,
    val finished: Boolean = false,
    val roundsLogged: Int = 0,
)

private fun emptyWeek(): List<WorkoutDay> =
    (6 downTo 0).map { WorkoutDay(LocalDate.now().minusDays(it.toLong()), 0, 0) }

data class ExerciseUiState(
    val plan: WorkoutPlan = planWorkout(),
    val today: WorkoutDay = WorkoutDay(LocalDate.now(), 0, 0),
    /** Seven days ending today, oldest first. */
    val week: List<WorkoutDay> = emptyWeek(),
    val session: SessionState? = null,
    val isLoading: Boolean = true,
) {
    val weekRounds: Int get() = week.sumOf { it.rounds }
    val weekWalkDays: Int get() = week.count { it.walkDone }
    val weekActiveDays: Int get() = week.count { it.circuitDone || it.walkMinutes > 0 }
    val step: WorkoutStep? get() = session?.let { plan.steps.getOrNull(it.stepIndex) }
    /** Seconds already spent on the current step. */
    val elapsedInStep: Int get() = step?.let { s -> session?.let { s.seconds - it.remaining } } ?: 0
}

@HiltViewModel
class ExerciseViewModel @Inject constructor(
    private val repository: WorkoutRepository,
) : ViewModel() {

    private val plan = planWorkout()
    private val date = MutableStateFlow(LocalDate.now())
    private val session = MutableStateFlow<SessionState?>(null)
    private var ticker: Job? = null
    private var endNanos = 0L

    val uiState: StateFlow<ExerciseUiState> = combine(
        date,
        repository.observeDays(),
        session,
    ) { today, days, session ->
        val byDate = days.associateBy { it.date }
        val week = (6 downTo 0).map { back ->
            val d = today.minusDays(back.toLong())
            byDate[d] ?: WorkoutDay(d, 0, 0)
        }
        ExerciseUiState(plan = plan, today = week.last(), week = week, session = session, isLoading = false)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ExerciseUiState(plan = plan))

    fun refreshDate() {
        date.value = LocalDate.now()
    }

    fun adjustRounds(delta: Int) {
        viewModelScope.launch { repository.addRounds(LocalDate.now(), delta) }
    }

    fun adjustWalk(delta: Int) {
        viewModelScope.launch { repository.addWalkMinutes(LocalDate.now(), delta) }
    }

    fun start() {
        if (plan.steps.isEmpty() || session.value != null) return
        refreshDate()
        enter(0, SessionState(stepIndex = 0, remaining = plan.steps[0].seconds))
        runTicker()
    }

    fun pause() {
        val s = session.value ?: return
        if (!s.paused && !s.finished) togglePause()
    }

    fun togglePause() {
        val s = session.value ?: return
        if (s.finished) return
        if (s.paused) {
            endNanos = System.nanoTime() + s.remaining * NANOS
            session.value = s.copy(paused = false)
        } else {
            session.value = s.copy(paused = true)
        }
    }

    fun skip() {
        val s = session.value ?: return
        if (s.finished) return
        // Leaving the last move of a round early still counts the round if any of it was done.
        val step = plan.steps[s.stepIndex]
        advance(logRound = s.remaining < step.seconds)
    }

    /** Leaves the session. Rounds that were completed are already saved. */
    fun end() {
        ticker?.cancel()
        session.value = null
    }

    private fun runTicker() {
        ticker?.cancel()
        ticker = viewModelScope.launch {
            while (true) {
                delay(TICK_MS)
                val s = session.value ?: break
                if (s.paused || s.finished) continue
                val left = ((endNanos - System.nanoTime() + NANOS - 1) / NANOS).toInt()
                if (left <= 0) advance(logRound = true) else if (left != s.remaining) {
                    session.update { it?.copy(remaining = left) }
                }
            }
        }
    }

    private fun advance(logRound: Boolean) {
        val s = session.value ?: return
        val done = plan.steps[s.stepIndex]
        var logged = s.roundsLogged
        if (logRound && done.kind == StepKind.WORK && done.exercise == plan.exercises.lastIndex) {
            logged++
            viewModelScope.launch { repository.addRounds(LocalDate.now(), 1) }
        }
        val next = s.stepIndex + 1
        if (next >= plan.steps.size) {
            ticker?.cancel()
            session.value = s.copy(remaining = 0, finished = true, roundsLogged = logged)
        } else {
            enter(next, s.copy(roundsLogged = logged))
        }
    }

    private fun enter(index: Int, base: SessionState) {
        val seconds = plan.steps[index].seconds
        endNanos = System.nanoTime() + seconds * NANOS
        session.value = base.copy(stepIndex = index, remaining = seconds, paused = false)
    }

    private companion object {
        const val NANOS = 1_000_000_000L
        const val TICK_MS = 200L
    }
}
