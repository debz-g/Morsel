package dev.redfox.katori.domain.model

import java.time.LocalDate

data class DailyTarget(
    val date: LocalDate,
    val kcal: Int,
)

/** The last target set on or before [date], falling back to the current target. */
fun targetOn(date: LocalDate, history: List<DailyTarget>, fallback: Int): Int =
    history.lastOrNull { !it.date.isAfter(date) }?.kcal ?: fallback
