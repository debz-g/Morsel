package dev.redfox.morsel

import dev.redfox.morsel.data.seed.FoodAsset
import dev.redfox.morsel.domain.model.Food
import dev.redfox.morsel.presentation.search.FoodSearchIndex
import dev.redfox.morsel.presentation.search.SearchItem
import dev.redfox.morsel.presentation.search.SearchScope
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class FoodSearchLibraryTest {
    private val foods: List<Food> by lazy {
        File("src/main/assets/food_import.tsv").readLines()
            .mapIndexedNotNull { index, line ->
                FoodAsset.parse(line)?.let { row ->
                    Food(
                        id = index.toLong(),
                        name = row.name,
                        localName = row.localName,
                        category = row.category,
                        servingLabel = row.servingLabel,
                        kcal = row.kcal,
                        source = row.source,
                        isEstimate = row.isEstimate,
                        barcode = row.barcode,
                        searchTerms = row.searchTerms,
                    )
                }
            }
    }

    @Test
    fun realFiveStarVariantsGroupIntoOneCard() {
        val results = FoodSearchIndex.build(foods).search("5 star", SearchScope.ALL)
        val best = results.best
        assertTrue("expected a grouped best match, got $best", best is SearchItem.Group)
        best as SearchItem.Group
        assertTrue("only ${best.count} variants", best.count >= 5)
        assertTrue(best.title.contains("5 Star", ignoreCase = true))
    }

    @Test
    fun dosaSearchSurfacesADosaDishBeforeBatter() {
        val results = FoodSearchIndex.build(foods).search("dosa", SearchScope.ALL)
        val best = results.best as? SearchItem.Single
        assertTrue(best?.food?.name?.contains("dosa", ignoreCase = true) == true)
        assertTrue(best?.food?.name?.contains("batter", ignoreCase = true) == false)
    }
}
