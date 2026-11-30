package dev.redfox.morsel.presentation.today

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.redfox.morsel.domain.model.LogEntry
import dev.redfox.morsel.domain.model.MealType
import dev.redfox.morsel.domain.model.UserProfile
import dev.redfox.morsel.domain.repository.LogRepository
import dev.redfox.morsel.domain.repository.ProfileRepository
import java.time.LocalDate
import javax.inject.Inject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class MealSection(
    val meal: MealType,
    val entries: List<LogEntry>,
) {
    val totalKcal: Int get() = entries.sumOf { it.totalKcal }
}

data class TodayUiState(
    val date: LocalDate = LocalDate.now(),
    val profile: UserProfile = UserProfile(),
    val logs: List<LogEntry> = emptyList(),
    val isLoading: Boolean = true,
) {
    val targetKcal: Int get() = profile.targetKcal
    val consumedKcal: Int get() = logs.sumOf { it.totalKcal }
    val remainingKcal: Int get() = (targetKcal - consumedKcal).coerceAtLeast(0)
    val overKcal: Int get() = (consumedKcal - targetKcal).coerceAtLeast(0)
    val hasLogs: Boolean get() = logs.isNotEmpty()
    val progress: Float get() = if (targetKcal <= 0) 0f else (consumedKcal.toFloat() / targetKcal).coerceIn(0f, 1f)
    val sections: List<MealSection>
        get() = MealType.visible.map { meal ->
            MealSection(meal = meal, entries = logs.filter { it.meal == meal })
        }
}

sealed interface TodayEffect {
    data class ShowToast(val message: String) : TodayEffect
}

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class TodayViewModel @Inject constructor(
    private val logRepository: LogRepository,
    profileRepository: ProfileRepository,
) : ViewModel() {

    private val date = MutableStateFlow(LocalDate.now())
    private val effects = Channel<TodayEffect>(Channel.BUFFERED)
    val effect = effects.receiveAsFlow()

    val uiState: StateFlow<TodayUiState> = combine(
        date.flatMapLatest { logRepository.observeForDate(it) },
        profileRepository.profile,
        date,
    ) { logs, profile, day ->
        TodayUiState(date = day, profile = profile, logs = logs, isLoading = false)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), TodayUiState())

    fun refreshDate() {
        val today = LocalDate.now()
        if (today != date.value) date.value = today
    }

    fun updateLog(log: LogEntry, servings: Double, meal: MealType) {
        if (servings <= 0) return
        viewModelScope.launch {
            logRepository.update(log.id, servings, meal)
            effects.send(TodayEffect.ShowToast("Updated ${log.foodName}"))
        }
    }

    fun deleteLog(log: LogEntry) {
        viewModelScope.launch {
            logRepository.delete(log.id)
            effects.send(TodayEffect.ShowToast("Removed ${log.foodName}"))
        }
    }
}
