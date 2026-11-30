package dev.redfox.katori

import dev.redfox.katori.data.seed.FoodSeed
import dev.redfox.katori.domain.model.Food
import dev.redfox.katori.domain.model.FoodCategory
import dev.redfox.katori.presentation.search.FoodSearch
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class FoodSearchTest {
    private val foods = FoodSeed.foods.mapIndexed { index, seed ->
        Food(
            id = index.toLong() + 1,
            name = seed.name,
            localName = seed.localName,
            category = seed.category,
            servingLabel = seed.servingLabel,
            kcal = seed.kcal,
            source = seed.source,
            isEstimate = seed.isEstimate,
            barcode = seed.barcode,
            searchTerms = seed.searchTerms,
        )
    }

    @Test
    fun findsFoodByBengaliAlias() {
        val results = FoodSearch.filter(foods, "bhaat", null)
        assertTrue(results.any { it.name == "Steamed rice" })
    }

    @Test
    fun findsFoodByKannadaAlias() {
        val results = FoodSearch.filter(foods, "kaapi", null)
        assertTrue(results.any { it.name == "Filter coffee" })
    }

    @Test
    fun categoryFilterNarrowsTheLibrary() {
        val results = FoodSearch.filter(foods, "", FoodCategory.PUB)
        assertTrue(results.isNotEmpty())
        assertTrue(results.all { it.category == FoodCategory.PUB })
    }

    @Test
    fun queryAndCategoryWorkTogether() {
        val results = FoodSearch.filter(foods, "chicken", FoodCategory.PUB)
        assertTrue(results.isNotEmpty())
        assertTrue(results.all { it.category == FoodCategory.PUB })
        assertTrue(results.any { it.name.contains("Chicken", ignoreCase = true) })
    }

    @Test
    fun emptyQueryKeepsTheLibraryOrder() {
        val results = FoodSearch.filter(foods, "  ", null)
        assertEquals(foods, results)
    }
}
