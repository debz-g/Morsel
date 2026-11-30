package dev.redfox.katori.presentation.calendar

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.redfox.katori.domain.model.DayStatus
import dev.redfox.katori.domain.model.DayTotal
import dev.redfox.katori.domain.model.LogEntry
import dev.redfox.katori.domain.model.UserProfile
import dev.redfox.katori.domain.model.dayStatus
import dev.redfox.katori.domain.repository.LogRepository
import dev.redfox.katori.domain.repository.ProfileRepository
import java.time.LocalDate
import java.time.YearMonth
import javax.inject.Inject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn

data class CalendarDay(
    val date: LocalDate,
    val status: DayStatus,
    val kcal: Double?,
    val inMonth: Boolean,
    val isToday: Boolean,
    val isSelected: Boolean,
)

data class MonthStats(
    val onTarget: Int = 0,
    val over: Int = 0,
    val missed: Int = 0,
)

data class CalendarUiState(
    val month: YearMonth = YearMonth.now(),
    val selectedDate: LocalDate = LocalDate.now(),
    val days: List<CalendarDay> = emptyList(),
    val stats: MonthStats = MonthStats(),
    val selectedDayStatus: DayStatus = DayStatus.TODAY_OPEN,
    val selectedLogs: List<LogEntry> = emptyList(),
    val selectedKcal: Double = 0.0,
    val profile: UserProfile = UserProfile(),
    val isLoading: Boolean = true,
)

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class CalendarViewModel @Inject constructor(
    logRepository: LogRepository,
    profileRepository: ProfileRepository,
) : ViewModel() {

    private val month = MutableStateFlow(YearMonth.now())
    private val selectedDate = MutableStateFlow(LocalDate.now())

    val uiState: StateFlow<CalendarUiState> = combine(
        month,
        selectedDate,
        logRepository.observeDayTotals(),
        profileRepository.profile,
        selectedDate.flatMapLatest { logRepository.observeForDate(it) },
    ) { currentMonth, selected, totals, profile, logs ->
        buildState(currentMonth, selected, totals, profile, logs)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), CalendarUiState())

    fun previousMonth() {
        val previous = month.value.minusMonths(1)
        month.value = previous
        if (YearMonth.from(selectedDate.value) != previous) selectedDate.value = previous.atDay(1)
    }

    fun nextMonth() {
        val next = month.value.plusMonths(1)
        month.value = next
        if (YearMonth.from(selectedDate.value) != next) selectedDate.value = next.atDay(1)
    }

    fun selectDate(date: LocalDate) {
        selectedDate.value = date
        month.value = YearMonth.from(date)
    }

    fun goToToday() {
        val today = LocalDate.now()
        selectedDate.value = today
        month.value = YearMonth.from(today)
    }
}

private fun buildState(
    month: YearMonth,
    selected: LocalDate,
    totals: List<DayTotal>,
    profile: UserProfile,
    logs: List<LogEntry>,
): CalendarUiState {
    val today = LocalDate.now()
    val byDate = totals.associateBy { it.date }
    val first = month.atDay(1)
    val gridStart = first.minusDays((first.dayOfWeek.value - 1).toLong())
    val days = (0 until 42).map { offset ->
        val date = gridStart.plusDays(offset.toLong())
        val total = byDate[date]?.kcal
        CalendarDay(
            date = date,
            status = dayStatus(date, today, profile.startEpochDay, total, profile.targetKcal),
            kcal = total,
            inMonth = YearMonth.from(date) == month,
            isToday = date == today,
            isSelected = date == selected,
        )
    }
    val monthDays = days.filter { it.inMonth }
    val stats = MonthStats(
        onTarget = monthDays.count { it.status == DayStatus.ON_TARGET },
        over = monthDays.count { it.status == DayStatus.OVER },
        missed = monthDays.count { it.status == DayStatus.MISSED },
    )
    val selectedTotal = byDate[selected]
    return CalendarUiState(
        month = month,
        selectedDate = selected,
        days = days,
        stats = stats,
        selectedDayStatus = dayStatus(selected, today, profile.startEpochDay, selectedTotal?.kcal, profile.targetKcal),
        selectedLogs = logs,
        selectedKcal = selectedTotal?.kcal ?: 0.0,
        profile = profile,
        isLoading = false,
    )
}
