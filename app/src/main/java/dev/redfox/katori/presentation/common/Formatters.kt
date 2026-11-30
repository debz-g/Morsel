package dev.redfox.katori.presentation.common

import dev.redfox.katori.domain.model.MealType
import java.text.NumberFormat
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Locale

private val india = Locale("en", "IN")
private val longDate = DateTimeFormatter.ofPattern("EEEE, d MMMM", india)
private val shortDate = DateTimeFormatter.ofPattern("d MMM", india)
private val monthYear = DateTimeFormatter.ofPattern("MMMM yyyy", india)
private val dayNumber = DateTimeFormatter.ofPattern("d", india)

fun formatKcal(value: Int): String = NumberFormat.getIntegerInstance(india).format(value)

fun formatWeight(value: Double): String =
    if (value % 1.0 == 0.0) value.toInt().toString() else "%.1f".format(value)

fun LocalDate.longLabel(): String = format(longDate)
fun LocalDate.shortLabel(): String = format(shortDate)
fun LocalDate.dayNumberLabel(): String = format(dayNumber)
fun YearMonth.monthLabel(): String = format(monthYear)

fun mealLabel(meal: MealType): String = meal.label

fun dayStatusLabel(status: dev.redfox.katori.domain.model.DayStatus): String = when (status) {
    dev.redfox.katori.domain.model.DayStatus.ON_TARGET -> "On target"
    dev.redfox.katori.domain.model.DayStatus.OVER -> "Over target"
    dev.redfox.katori.domain.model.DayStatus.MISSED -> "Missed"
    dev.redfox.katori.domain.model.DayStatus.TODAY_OPEN -> "Today"
    dev.redfox.katori.domain.model.DayStatus.FUTURE -> "Upcoming"
    dev.redfox.katori.domain.model.DayStatus.BEFORE_START -> "Before Katori"
}
