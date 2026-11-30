package dev.redfox.morsel.domain.model

import java.time.LocalDate

/** What a calendar day means. Today with no food is open, not a failure. */
enum class DayStatus {
    ON_TARGET,
    OVER,
    MISSED,
    TODAY_OPEN,
    FUTURE,
    BEFORE_START,
    ;

    val isLogged: Boolean get() = this == ON_TARGET || this == OVER
}

fun dayStatus(
    date: LocalDate,
    today: LocalDate,
    startEpochDay: Long?,
    kcal: Double?,
    targetKcal: Int,
): DayStatus = when {
    date.isAfter(today) -> DayStatus.FUTURE
    startEpochDay == null || date.toEpochDay() < startEpochDay -> DayStatus.BEFORE_START
    kcal != null -> if (kcal <= targetKcal) DayStatus.ON_TARGET else DayStatus.OVER
    date == today -> DayStatus.TODAY_OPEN
    else -> DayStatus.MISSED
}
