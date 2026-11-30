package dev.redfox.katori.domain.model

import java.time.LocalDate
import kotlin.math.roundToInt

data class LogEntry(
    val id: Long,
    val foodId: Long,
    val foodName: String,
    val localName: String?,
    val servingLabel: String,
    val meal: MealType,
    val servings: Double,
    val caloriesPerServing: Int,
    val date: LocalDate,
    val loggedAt: Long,
) {
    val totalKcal: Int get() = (caloriesPerServing * servings).roundToInt()
    val portionLabel: String
        get() = if (servings == 1.0) servingLabel else "${formatServings(servings)} × $servingLabel"
}

fun formatServings(servings: Double): String =
    if (servings % 1.0 == 0.0) servings.toInt().toString() else "%.1f".format(servings)
