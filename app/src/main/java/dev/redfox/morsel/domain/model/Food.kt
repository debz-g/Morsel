package dev.redfox.morsel.domain.model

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
    /** A short honesty label for the UI. */
    val sourceTag: String
        get() = when {
            source.startsWith("IFCT") -> "Lab"
            source.startsWith("INDB") -> "Recipe"
            source == "Open Food Facts" -> "Label"
            source == "Your entry" -> "Yours"
            isEstimate -> "Estimate"
            else -> "Label"
        }

    fun kcalFor(servings: Double): Int = (kcal * servings).roundToInt()
}
