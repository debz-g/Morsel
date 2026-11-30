package dev.redfox.katori.domain.model

import java.time.LocalDate

data class DayTotal(
    val date: LocalDate,
    val kcal: Double,
    val entries: Int,
)
