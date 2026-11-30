package dev.redfox.morsel.data.local

data class DayTotalRow(
    val dateEpochDay: Long,
    val kcal: Double,
    val entries: Int,
)
