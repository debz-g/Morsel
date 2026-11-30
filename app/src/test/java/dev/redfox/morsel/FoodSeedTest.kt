package dev.redfox.morsel

import dev.redfox.morsel.data.seed.FoodSeed
import dev.redfox.morsel.domain.model.FoodCategory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class FoodSeedTest {
    @Test
    fun everyFoodHasANamePortionSourceAndSaneCalories() {
        assertTrue(FoodSeed.foods.size >= 150)
        FoodSeed.foods.forEach { food ->
            assertTrue("name: $food", food.name.isNotBlank())
            assertTrue("serving: $food", food.servingLabel.isNotBlank())
            assertTrue("source: $food", food.source.isNotBlank())
            assertTrue("calories: $food", food.kcal >= 0)
            assertTrue("search terms: $food", food.searchTerms.contains(food.name.lowercase()))
        }
    }

    @Test
    fun namesAndBarcodesAreUnique() {
        val names = FoodSeed.foods.map { it.name }
        assertEquals(names.size, names.toSet().size)
        val barcodes = FoodSeed.foods.mapNotNull { it.barcode }
        assertEquals(barcodes.size, barcodes.toSet().size)
    }

    @Test
    fun hasTheChocolateThatStartedTheComplaint() {
        assertTrue(FoodSeed.foods.any { it.name == "Cadbury 5 Star" && it.kcal > 0 })
    }

    @Test
    fun coversTheThreePlacesThisAppIsFor() {
        val categories = FoodSeed.foods.map { it.category }.toSet()
        assertTrue(categories.contains(FoodCategory.BENGALI))
        assertTrue(categories.contains(FoodCategory.BENGALURU))
        assertTrue(categories.contains(FoodCategory.PUB))
        assertTrue(categories.contains(FoodCategory.STREET))
        assertTrue(categories.contains(FoodCategory.PACKAGED))
    }

    @Test
    fun everyPubFoodIsMarkedAsAnEstimate() {
        FoodSeed.foods.filter { it.category == FoodCategory.PUB }.forEach {
            assertTrue("${it.name} should be an estimate", it.isEstimate)
        }
    }
}
