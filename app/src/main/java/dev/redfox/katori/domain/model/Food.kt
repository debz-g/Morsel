package dev.redfox.katori.domain.model

import kotlin.math.roundToInt

data class Food(
    val id: Long,
    val name: String,
    val localName: String? = null,
    val category: FoodCategory,
    val servingLabel: String,
    val kcal: Int,
    val source: String,
    val isEstimate: Boolean,
    val barcode: String? = null,
    val isCustom: Boolean = false,
    val searchTerms: String = "",
) {
    fun kcalFor(servings: Double): Int = (kcal * servings).roundToInt()
}
