package dev.redfox.katori.presentation.search

import dev.redfox.katori.domain.model.Food
import dev.redfox.katori.domain.model.FoodCategory
import java.util.Locale

/** Search is a pure function so aliases, local names, and categories are easy to test. */
object FoodSearch {
    fun filter(foods: List<Food>, query: String, category: FoodCategory?): List<Food> {
        val normalized = query.trim().lowercase(Locale.ROOT)
        val filtered = foods.filter { food ->
            (category == null || food.category == category) &&
                (normalized.isEmpty() || food.matches(normalized))
        }
        if (normalized.isEmpty()) return filtered
        return filtered.sortedWith(
            compareBy<Food> {
                when {
                    it.name.lowercase(Locale.ROOT).startsWith(normalized) -> 0
                    it.localName?.lowercase(Locale.ROOT)?.startsWith(normalized) == true -> 1
                    else -> 2
                }
            }.thenBy { it.name.lowercase(Locale.ROOT) }
        )
    }

    private fun Food.matches(query: String): Boolean {
        val haystack = listOf(name, localName.orEmpty(), searchTerms, source)
            .joinToString(" ")
            .lowercase(Locale.ROOT)
        return haystack.contains(query)
    }
}
