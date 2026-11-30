package dev.redfox.morsel

import dev.redfox.morsel.domain.model.Food
import dev.redfox.morsel.domain.model.FoodCategory
import dev.redfox.morsel.presentation.search.FoodSearchIndex
import dev.redfox.morsel.presentation.search.SearchItem
import dev.redfox.morsel.presentation.search.SearchScope
import dev.redfox.morsel.presentation.search.SearchSectionKind
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class FoodSearchTest {
    private val foods = listOf(
        food(1, "Masala dosa", "Masala dose", FoodCategory.BENGALURU, "1 dosa", 350, "Bengaluru estimate"),
        food(2, "Plain dosa", "Dose", FoodCategory.BENGALURU, "1 dosa", 210, "Bengaluru estimate"),
        food(3, "Masoor dal", "Masoor dal", FoodCategory.BASICS, "1 katori", 170, "IFCT cooked"),
        food(4, "Masoor dal", "Organic Tattva", FoodCategory.PACKAGED, "100 g", 810, "Open Food Facts"),
        food(5, "5 Star", "Cadbury", FoodCategory.PACKAGED, "1 portion (38 g)", 169, "Open Food Facts"),
        food(6, "5 Star Oreo", "Cadbury", FoodCategory.PACKAGED, "40 g", 208, "Open Food Facts"),
        food(7, "5 Star Softer Bar", "Cadbury", FoodCategory.PACKAGED, "35 g", 156, "Open Food Facts"),
        food(8, "Maggi Masala noodles", "Maggi", FoodCategory.PACKAGED, "1 pack", 269, "Packaged label"),
        food(9, "Coca-Cola", "Coke", FoodCategory.PACKAGED, "330 ml", 145, "Packaged label"),
        food(10, "Rice, raw, milled", null, FoodCategory.INGREDIENTS, "100 g", 356, "IFCT 2017"),
        food(11, "Steamed rice", "Bhaat", FoodCategory.BASICS, "1 katori", 195, "IFCT cooked"),
    )

    @Test
    fun exactDishRanksAboveRawIngredient() {
        val results = FoodSearchIndex.build(foods).search("rice", SearchScope.ALL)
        assertEquals("Steamed rice", (results.best as SearchItem.Single).food.name)
    }

    @Test
    fun curatedDalRanksAbovePackagedDal() {
        val results = FoodSearchIndex.build(foods).search("masoor dal", SearchScope.ALL)
        assertEquals("Masoor dal", (results.best as SearchItem.Single).food.name)
        assertEquals(FoodCategory.BASICS, (results.best as SearchItem.Single).food.category)
    }

    @Test
    fun packagedVariantsBecomeOneGroup() {
        val results = FoodSearchIndex.build(foods).search("5 star", SearchScope.ALL)
        val best = results.best
        assertTrue(best is SearchItem.Group)
        assertEquals(3, (best as SearchItem.Group).count)
        assertTrue(results.sections.none { it.kind == SearchSectionKind.PACKAGED && it.items.any { item -> item.key == best.key } })
    }

    @Test
    fun fiveStarAliasFindsTheSameGroup() {
        val results = FoodSearchIndex.build(foods).search("5star", SearchScope.ALL)
        assertTrue(results.best is SearchItem.Group)
        assertEquals(3, (results.best as SearchItem.Group).count)
    }

    @Test
    fun cokeAliasFindsCocaCola() {
        val results = FoodSearchIndex.build(foods).search("coke", SearchScope.ALL)
        assertEquals("Coca-Cola", (results.best as SearchItem.Single).food.name)
    }

    @Test
    fun scopeFiltersOutOtherShelves() {
        val results = FoodSearchIndex.build(foods).search("dal", SearchScope.DISHES)
        assertTrue(results.sections.all { it.kind == SearchSectionKind.DISHES })
        assertTrue(results.sections.flatMap { it.items }.all { (it as SearchItem.Single).food.category != FoodCategory.PACKAGED })
    }

    @Test
    fun myFoodsScopeOnlyReturnsCustomFoods() {
        val custom = food(12, "Ma's aloo posto", null, FoodCategory.CUSTOM, "1 katori", 220, "Your entry", custom = true)
        val results = FoodSearchIndex.build(foods + custom).search("posto", SearchScope.MY_FOODS)
        val item = results.sections.single { it.kind == SearchSectionKind.MY_FOODS }.items.single()
        assertEquals(FoodCategory.CUSTOM, (item as SearchItem.Single).food.category)
    }

    @Test
    fun noResultsIsEmpty() {
        val results = FoodSearchIndex.build(foods).search("zzzz", SearchScope.ALL)
        assertTrue(results.isEmpty)
    }

    private fun food(
        id: Long,
        name: String,
        localName: String?,
        category: FoodCategory,
        serving: String,
        kcal: Int,
        source: String,
        custom: Boolean = false,
    ) = Food(
        id = id,
        name = name,
        localName = localName,
        category = category,
        servingLabel = serving,
        kcal = kcal,
        source = source,
        isEstimate = source.contains("estimate", ignoreCase = true),
        isCustom = custom,
        searchTerms = listOf(name, localName.orEmpty(), source).joinToString(" ").lowercase(),
    )
}
